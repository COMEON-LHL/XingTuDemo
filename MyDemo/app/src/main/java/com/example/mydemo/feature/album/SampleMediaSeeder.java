package com.example.mydemo.feature.album;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Writes bundled drawable resources into MediaStore so相册有演示素材可浏览。
 */
public final class SampleMediaSeeder {

    private static final String PREFS = "album_seed_prefs";
    private static final String KEY_SEEDED = "key_seeded";
    private static final String KEY_SEED_VERSION = "key_seed_version";
    private static final int SEED_VERSION = 2;

    private static final int SAMPLE_COUNT = 100;
    private static final int SAMPLE_WIDTH = 512;
    private static final int SAMPLE_HEIGHT = 512;

    private SampleMediaSeeder() {
    }

    public static void ensureSeeded(@NonNull Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean alreadySeeded = prefs.getBoolean(KEY_SEEDED, false);
        int version = prefs.getInt(KEY_SEED_VERSION, 0);
        if (alreadySeeded && version >= SEED_VERSION) {
            return;
        }
        boolean success = true;
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            Bitmap bitmap = createSampleBitmap(i);
            if (!writeBitmap(context, bitmap, i)) {
                success = false;
            }
        }
        if (success) {
            prefs.edit()
                    .putBoolean(KEY_SEEDED, true)
                    .putInt(KEY_SEED_VERSION, SEED_VERSION)
                    .apply();
        }
    }

    private static boolean writeBitmap(@NonNull Context context, @NonNull Bitmap bitmap, int index) {
        try {
            ContentValues values = new ContentValues();
            String name = String.format(Locale.US, "demo_sample_%02d.jpg", index);
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/MyDemoSamples");
            }
            Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                return false;
            }
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, os);
                }
            }
            return true;
        } catch (IOException ignore) {
            return false;
        } finally {
            bitmap.recycle();
        }
    }

    @NonNull
    private static Bitmap createSampleBitmap(int index) {
        Bitmap bitmap = Bitmap.createBitmap(SAMPLE_WIDTH, SAMPLE_HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float hue = (index * 11f) % 360f;
        int startColor = android.graphics.Color.HSVToColor(new float[]{hue, 0.4f, 1f});
        int endColor = android.graphics.Color.HSVToColor(new float[]{(hue + 60f) % 360f, 0.7f, 0.9f});
        Shader shader = new LinearGradient(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT, startColor, endColor, Shader.TileMode.CLAMP);
        paint.setShader(shader);
        canvas.drawRect(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT, paint);

        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(12f);
        paint.setColor(android.graphics.Color.WHITE);
        canvas.drawCircle(SAMPLE_WIDTH / 2f, SAMPLE_HEIGHT / 2f, (SAMPLE_WIDTH / 2f) - 30f, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(64f);
        paint.setColor(android.graphics.Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Demo " + (index + 1), SAMPLE_WIDTH / 2f, SAMPLE_HEIGHT / 2f + 20f, paint);
        return bitmap;
    }
}
