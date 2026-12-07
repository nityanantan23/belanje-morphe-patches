package app.belanje.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Properties

private const val HOOK = "Lapp/belanje/qr/ReminderQr;"

@Suppress("unused")
val reminderQrPatch = patch(
    name = "DuitNow QR payment reminders",
    description = "Upload, change or remove a local DuitNow QR image and optionally attach it when sharing a payment reminder.",
    default = true
) {
    compatibleWith(Compatibility(
        packageName = "com.aizztech.belanje",
        name = "Belanje",
        targets = listOf(AppTarget(version = "5.7.0", versionCode = 151))
    ))
    extendWith("extensions/extension.mpe")
    execute {
        val file = resourceFile("assets/index.android.bundle")
        val edited = BundleEditor.patch(file.readBytes())
        val share = mutableClassDefBy("Lcom/facebook/react/modules/share/ShareModule;")
            .methods.single { it.name == "share" && it.parameterTypes.toList() == listOf(
                "Lcom/facebook/react/bridge/ReadableMap;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"
            ) }
        require(share.implementation!!.registerCount >= 5) { "Unsupported native ShareModule" }
        share.addInstructions(0, """
            invoke-static {p0, p1, p3}, $HOOK->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :belanje_qr_original
            return-void
            :belanje_qr_original
            nop
        """)
        val activity = mutableClassDefBy("Lcom/aizztech/belanje/MainActivity;")
        require(activity.methods.none { it.name == "onActivityResult" }) {
            "Unsupported MainActivity result handler"
        }
        val method = MutableMethod(ImmutableMethod(
            activity.type, "onActivityResult",
            listOf("I", "I", "Landroid/content/Intent;").map { ImmutableMethodParameter(it, null, null) },
            "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())
        ))
        method.addInstructions(0, """
            invoke-static {p0, p1, p2, p3}, $HOOK->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)Z
            move-result v0
            if-eqz v0, :belanje_qr_result_original
            return-void
            :belanje_qr_result_original
            invoke-super {p0, p1, p2, p3}, ${activity.superclass}->onActivityResult(IILandroid/content/Intent;)V
            return-void
        """)
        activity.methods.add(method)
        // Expo OTA bundles would bypass the patched embedded Hermes bundle.
        document("AndroidManifest.xml").use { manifest ->
            val metadata = manifest.getElementsByTagName("meta-data")
            var found = false
            for (index in 0 until metadata.length) {
                val node = metadata.item(index) as org.w3c.dom.Element
                if (node.getAttribute("android:name") == "expo.modules.updates.ENABLED") {
                    node.setAttribute("android:value", "false")
                    found = true
                }
            }
            require(found) { "Expected Expo updates configuration was not found" }
        }
        file.writeBytes(edited)
    }
}

private object BundleEditor {
    private fun hash(kind: String, bytes: ByteArray) = MessageDigest.getInstance(kind).digest(bytes)
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun unhex(text: String) = text.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    fun patch(data: ByteArray): ByteArray {
        val spec = Properties().apply {
            BundleEditor::class.java.getResourceAsStream("/belanje/patch-spec.properties")!!.use { load(it) }
        }
        fun value(key: String) = spec.getProperty(key)!!
        fun integer(key: String) = value(key).toInt()
        require(hex(hash("SHA-256", data)) == value("bundleSha256")) {
            "Unsupported Belanje bundle. This patch supports only the supplied original 5.7.0 (151) build."
        }
        val original = unhex(value("originalHex"))
        val insertion = unhex(value("insertHex"))
        val oldOffset = integer("codeOffset")
        val split = integer("insertOffset")
        require(data.copyOfRange(oldOffset, oldOffset + original.size).contentEquals(original))
        val code = original.copyOfRange(0, split) + insertion + original.copyOfRange(split, original.size)
        fun relocated(pos: Int) = pos + if (pos >= split) insertion.size else 0
        value("branches").split(',').forEach { item ->
            val b = item.split(':').map(String::toInt)
            val pos = relocated(b[0])
            val delta = relocated(b[2]) - pos
            val width = b[1]
            if (width == 1) require(delta in -128..127)
            repeat(width) { code[pos + 1 + it] = (delta shr (8 * it)).toByte() }
        }
        fun align4(n: Int) = (n + 3) and -4
        val newOffset = align4(data.size - 20)
        val infoOffset = align4(newOffset + code.size)
        val handlers = value("exceptionHandlers").split(',').map { it.split(':').map(String::toInt) }
        val result = data.copyOf(infoOffset + 4 + handlers.size * 12 + 20)
        result.fill(0, data.size - 20)
        code.copyInto(result, newOffset)
        val bytes = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
        bytes.putInt(infoOffset, handlers.size)
        handlers.forEachIndexed { index, item ->
            item.forEachIndexed { field, position ->
                bytes.putInt(infoOffset + 4 + index * 12 + field * 4, relocated(position))
            }
        }
        val header = integer("headerOffset")
        val first = bytes.getInt(header)
        val second = bytes.getInt(header + 4)
        val third = bytes.getInt(header + 8)
        require((first and 0x1ffffff) == oldOffset && (second and 0x7fff) == original.size)
        require(newOffset < (1 shl 25) && infoOffset < (1 shl 25))
        bytes.putInt(header, (first and 0x1ffffff.inv()) or newOffset)
        bytes.putInt(header + 4, (second and 0x7fff.inv()) or code.size)
        bytes.putInt(header + 8, (third and 0x1ffffff.inv()) or infoOffset)
        bytes.putInt(32, result.size)
        hash("SHA-1", result.copyOfRange(0, result.size - 20)).copyInto(result, result.size - 20)
        return result
    }
}
