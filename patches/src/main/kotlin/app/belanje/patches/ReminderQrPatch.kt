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
    name = "Nity Mods",
    description = "Integrated Nity Mods menus, saved DuitNow QR controls and local premium feature flags.",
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

