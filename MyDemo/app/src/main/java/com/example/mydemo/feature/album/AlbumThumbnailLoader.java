package com.example.mydemo.feature.album;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.LruCache;
import android.util.Size;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads media thumbnails on a background thread with in-memory caching.
 */
public class AlbumThumbnailLoader {
    private static final int CACHE_SIZE = 24;

    private final ContentResolver resolver;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> cache = new LruCache<>(CACHE_SIZE);

    public interface Callback {
        @MainThread
        void onThumbnailReady(@NonNull String key, @Nullable Bitmap bitmap);
    }

    public AlbumThumbnailLoader(@NonNull Context context) {
        this.resolver = context.getContentResolver();
    }

    public void loadThumbnail(@NonNull AlbumMedia media, @NonNull Callback callback) {
        final String key = media.getUri().toString();
        Bitmap cached = cache.get(key);
        if (cached != null) {
            callback.onThumbnailReady(key, cached);
            return;
        }
        executor.execute(() -> {
            Bitmap bitmap = createThumbnail(media);
            if (bitmap != null) {
                cache.put(key, bitmap);
            }
            mainHandler.post(() -> callback.onThumbnailReady(key, bitmap));
        });
    }

    @Nullable
    private Bitmap createThumbnail(@NonNull AlbumMedia media) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Size size = new Size(320, 320);
                return resolver.loadThumbnail(media.getUri(), size, null);
            }
            long id = Long.parseLong(media.getUri().getLastPathSegment());
            if (media.isVideo()) {
                return MediaStore.Video.Thumbnails.getThumbnail(
                        resolver,
                        id,
                        MediaStore.Video.Thumbnails.MINI_KIND,
                        (BitmapFactory.Options) null
                );
            } else {
                return MediaStore.Images.Thumbnails.getThumbnail(
                        resolver,
                        id,
                        MediaStore.Images.Thumbnails.MINI_KIND,
                        (BitmapFactory.Options) null
                );
            }
        } catch (IOException | NumberFormatException ignored) {
            return null;
        }
    }

    public void shutdown() {
        executor.shutdownNow();
        cache.evictAll();
    }

    public void clearCache() {
        cache.evictAll();
    }
}
