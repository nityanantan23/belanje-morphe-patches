package app.belanje.qr;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.UUID;

/** Native UI used only by the tagged payment-reminder share call. No network access. */
public final class ReminderQr {
    public static final String MARKER = "DuitNow QR";
    private static final int PICK_QR = 61327;
    private static final int MAX_BYTES = 12 * 1024 * 1024;
    private static final String PREFS = "belanje_reminder_qr_patch";
    private ReminderQr() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static File qrFile(Context c) {
        return new File(c.getNoBackupFilesDir(), "belanje-reminder-qr.png");
    }

    /** Returns false for every untagged share so the original method handles it. */
    public static boolean intercept(Object module, Object content, Object promise) {
        boolean tagged = false;
        try {
            if (content == null) return false;
            Class<?> map = Class.forName("com.facebook.react.bridge.ReadableMap");
            Method hasKey = map.getMethod("hasKey", String.class);
            Method getString = map.getMethod("getString", String.class);
            if (!Boolean.TRUE.equals(hasKey.invoke(content, "title"))
                    || !MARKER.equals(getString.invoke(content, "title"))) return false;
            tagged = true;
            String message = (String) getString.invoke(content, "message");
            Object context = module.getClass().getMethod("getReactApplicationContext").invoke(module);
            final Activity activity = (Activity) context.getClass().getMethod("getCurrentActivity").invoke(context);
            if (activity == null || activity.isFinishing()) {
                reject(promise, "Open Belanje before sharing a reminder.");
                return true;
            }
            final String text = message == null ? "" : message;
            activity.runOnUiThread(() -> show(activity, text));
            // Match React Native Share's result shape without a compile-time React dependency.
            Object result = Class.forName("com.facebook.react.bridge.Arguments")
                    .getMethod("createMap").invoke(null);
            Class.forName("com.facebook.react.bridge.WritableMap")
                    .getMethod("putString", String.class, String.class)
                    .invoke(result, "action", "sharedAction");
            Class.forName("com.facebook.react.bridge.Promise")
                    .getMethod("resolve", Object.class).invoke(promise, result);
            return true;
        } catch (Exception e) {
            if (!tagged) return false;
            // Do not silently send a text-only reminder after a tagged share fails.
            reject(promise, "Could not open the reminder QR options.");
            return true;
        }
    }

    private static void reject(Object promise, String text) {
        try {
            Class.forName("com.facebook.react.bridge.Promise")
                    .getMethod("reject", String.class, String.class)
                    .invoke(promise, "E_REMINDER_QR", text);
        } catch (Exception ignored) { }
    }

    private static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    private static void show(Activity a, String message) {
        if (a.isFinishing() || a.isDestroyed()) return;
        File file = qrFile(a);
        boolean saved = file.isFile();
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(a, 20);
        body.setPadding(padding, padding / 2, padding, padding / 2);
        TextView description = new TextView(a);
        description.setText(saved ? "Your saved DuitNow QR will be attached as an image."
                : "Upload your bank or e-wallet DuitNow QR to include it with reminders.");
        body.addView(description);
        if (saved) {
            ImageView image = new ImageView(a);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2;
            image.setImageBitmap(BitmapFactory.decodeFile(file.getPath(), options));
            image.setAdjustViewBounds(true);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setContentDescription("Saved DuitNow QR preview");
            body.addView(image, new LinearLayout.LayoutParams(-1, dp(a, 200)));
        }
        CheckBox include = new CheckBox(a);
        include.setText("Include DuitNow QR");
        include.setEnabled(saved);
        include.setChecked(saved && prefs(a).getBoolean("include", true));
        body.addView(include);
        TextView preview = new TextView(a);
        preview.setText(message);
        preview.setTextIsSelectable(true);
        preview.setPadding(0, dp(a, 8), 0, dp(a, 12));
        body.addView(preview);
        TextView upload = action(a, saved ? "Change QR image" : "Upload QR image");
        body.addView(upload);
        TextView remove = null;
        if (saved) {
            remove = action(a, "Remove saved QR");
            body.addView(remove);
        }
        ScrollView scroll = new ScrollView(a);
        scroll.addView(body);
        AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle("Payment reminder")
                .setView(scroll)
                .setPositiveButton("Share reminder", null)
                .setNegativeButton("Cancel", null).create();
        upload.setOnClickListener(v -> {
            prefs(a).edit().putBoolean("include", include.isChecked() || !saved).apply();
            dialog.dismiss();
            pick(a, message);
        });
        if (remove != null) remove.setOnClickListener(v -> {
            new AlertDialog.Builder(a).setTitle("Remove saved QR?")
                    .setMessage("Future reminders can be shared as text only, or you can upload another QR.")
                    .setPositiveButton("Remove", (d, which) -> {
                        if (file.delete() || !file.exists()) {
                            File[] shared = new File(a.getCacheDir(), "belanje-reminder-qr").listFiles();
                            if (shared != null) for (File copy : shared) {
                                Uri uri = new Uri.Builder().scheme("content")
                                        .authority(a.getPackageName() + ".SharingFileProvider")
                                        .appendPath("cached_expo_files").appendPath("belanje-reminder-qr")
                                        .appendPath(copy.getName()).build();
                                a.revokeUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                copy.delete();
                            }
                            prefs(a).edit().remove("include").apply();
                            dialog.dismiss();
                            show(a, message);
                        } else toast(a, "Could not remove the saved QR.");
                    }).setNegativeButton("Cancel", null).show();
        });
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    try {
                        prefs(a).edit().putBoolean("include", include.isChecked()).apply();
                        share(a, message, include.isChecked());
                        dialog.dismiss();
                    } catch (Exception e) {
                        toast(a, "Could not share the reminder. Try another app.");
                    }
                }));
        dialog.show();
    }

    private static TextView action(Activity a, String text) {
        TextView view = new TextView(a);
        view.setText(text);
        view.setTextColor(0xff16705c);
        view.setTextSize(16);
        view.setPadding(0, dp(a, 14), 0, dp(a, 14));
        view.setMinHeight(dp(a, 48));
        view.setFocusable(true);
        return view;
    }

    private static void pick(Activity a, String message) {
        prefs(a).edit().putString("pending_message", message).commit();
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .setType("image/*").addCategory(Intent.CATEGORY_OPENABLE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            a.startActivityForResult(picker, PICK_QR);
        } catch (Exception e) {
            prefs(a).edit().remove("pending_message").apply();
            toast(a, "No image picker is available on this device.");
            show(a, message);
        }
    }

    /** Hooked at MainActivity.onActivityResult; other request codes go to its superclass. */
    public static boolean onActivityResult(Activity a, int request, int result, Intent data) {
        if (request != PICK_QR || !prefs(a).contains("pending_message")) return false;
        String message = prefs(a).getString("pending_message", "");
        prefs(a).edit().remove("pending_message").apply();
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) {
            show(a, message);
            return true;
        }
        final Uri uri = data.getData();
        toast(a, "Loading QR image…");
        new Thread(() -> {
            String error = null;
            try {
                importImage(a, uri);
                prefs(a).edit().putBoolean("include", true).apply();
            } catch (Exception e) {
                error = e.getMessage() == null ? "Could not read that image." : e.getMessage();
            }
            final String problem = error;
            a.runOnUiThread(() -> {
                if (problem != null) toast(a, problem);
                show(a, message);
            });
        }, "BelanjeQrImport").start();
        return true;
    }

    private static void importImage(Context c, Uri uri) throws Exception {
        byte[] bytes;
        try (InputStream in = c.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) throw new Exception("Could not open that image.");
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > MAX_BYTES) throw new Exception("Choose an image smaller than 12 MB.");
                out.write(buffer, 0, n);
            }
            bytes = out.toByteArray();
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (options.outWidth <= 0 || options.outHeight <= 0
                || (long) options.outWidth * options.outHeight > 64000000L)
            throw new Exception("Choose a valid PNG or JPEG QR image.");
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 2048)
            options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (bitmap == null) throw new Exception("Could not decode that image.");
        File target = qrFile(c);
        File temp = new File(target.getPath() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
                    throw new Exception("Could not save the QR image.");
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) throw new Exception("Could not save the QR image.");
        } finally {
            bitmap.recycle();
            temp.delete();
        }
    }

    private static void share(Activity a, String message, boolean include) throws Exception {
        Intent send = new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, message);
        if (include) {
            File source = qrFile(a);
            if (!source.isFile()) throw new Exception("Upload a QR image first.");
            File dir = new File(a.getCacheDir(), "belanje-reminder-qr");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new Exception("Could not prepare QR attachment.");
            File[] old = dir.listFiles();
            if (old != null) for (File f : old)
                if (System.currentTimeMillis() - f.lastModified() > 86400000L) f.delete();
            File copy = new File(dir, UUID.randomUUID().toString() + ".png");
            try (FileInputStream in = new FileInputStream(source);
                 FileOutputStream out = new FileOutputStream(copy)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            // This existing, non-exported Expo provider grants access only to the shared URI.
            Uri uri = new Uri.Builder().scheme("content")
                    .authority(a.getPackageName() + ".SharingFileProvider")
                    .appendPath("cached_expo_files").appendPath("belanje-reminder-qr")
                    .appendPath(copy.getName()).build();
            send.setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("DuitNow QR", uri));
        } else send.setType("text/plain");
        Intent chooser = Intent.createChooser(send, "Share payment reminder");
        if (include) chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivity(chooser);
    }

    private static void toast(Context c, String message) {
        Toast.makeText(c, message, Toast.LENGTH_LONG).show();
    }
}
