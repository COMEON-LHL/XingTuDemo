package com.example.mydemo.feature.editor;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.mydemo.feature.editor.PhotoEditorView.ExportState;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Applies current OpenGL transform to the original bitmap and writes the final image to MediaStore.
 */
public class PhotoExportManager {

    public interface Callback {
        void onExportSuccess(@NonNull Uri uri);

        void onExportFailed(@NonNull Throwable throwable);
    }

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PhotoExportManager(@NonNull Context context) {
        this.context = context.getApplicationContext();
    }

    public void export(@NonNull ExportState state, @NonNull Callback callback) {
        executor.execute(() -> {
            try {
                Uri uri = saveTransformedBitmap(state);
                callback.onExportSuccess(uri);
            } catch (Throwable throwable) {
                callback.onExportFailed(throwable);
            }
        });
    }

    private Uri saveTransformedBitmap(@NonNull ExportState state) throws IOException {
        Bitmap bitmap = state.getBitmap();
        if (bitmap == null) {
            throw new IllegalStateException("Bitmap not ready");
        }
        float finalScale = state.getBaseScale() * state.getUserScale();
        float finalOffsetX = state.getBaseOffsetX() + state.getTranslationX();
        float finalOffsetY = state.getBaseOffsetY() + state.getTranslationY();
        Bitmap result = Bitmap.createBitmap(
                Math.max(1, state.getViewWidth()),
                Math.max(1, state.getViewHeight()),
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(result);
        Matrix drawMatrix = new Matrix();
        drawMatrix.postScale(finalScale, finalScale);
        drawMatrix.postTranslate(finalOffsetX, finalOffsetY);
        canvas.drawBitmap(bitmap, drawMatrix, null);
        float ratio = state.getCropAspectRatio();
        if (ratio > 0f) {
            int outWidth = result.getWidth();
            int outHeight = result.getHeight();
            float viewRatio = (float) outWidth / outHeight;
            int cropWidth = outWidth;
            int cropHeight = outHeight;
            if (viewRatio > ratio) {
                cropHeight = outHeight;
                cropWidth = Math.round(cropHeight * ratio);
            } else {
                cropWidth = outWidth;
                cropHeight = Math.round(cropWidth / ratio);
            }
            int left = Math.max(0, (outWidth - cropWidth) / 2);
            int top = Math.max(0, (outHeight - cropHeight) / 2);
            Bitmap cropped = Bitmap.createBitmap(result, left, top,
                    Math.max(1, cropWidth), Math.max(1, cropHeight));
            result.recycle();
            result = cropped;
        }
        Uri uri = insertIntoMediaStore(result);
        result.recycle();
        return uri;
    }

    private Uri insertIntoMediaStore(@NonNull Bitmap bitmap) throws IOException {
        String fileName = "editor_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/MyDemo");
        }
        Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            throw new IOException("Failed to obtain MediaStore URI");
        }
        try (OutputStream outputStream = context.getContentResolver().openOutputStream(uri)) {
            if (outputStream == null) {
                throw new IOException("OutputStream is null");
            }
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, outputStream);
        }
        return uri;
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
