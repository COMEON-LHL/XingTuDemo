package com.example.mydemo.feature.album;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Thin repository that queries MediaStore asynchronously.
 */
public final class AlbumRepository {

    private AlbumRepository() {
    }

    @NonNull
    public static List<AlbumMedia> loadMedia(@NonNull Context context, @Nullable String filterType) {
        return loadMediaInternal(context, filterType, 0, Integer.MAX_VALUE, false);
    }

    @NonNull
    public static List<AlbumMedia> loadMediaPage(@NonNull Context context, @Nullable String filterType, int offset, int limit) {
        return loadMediaInternal(context, filterType, offset, limit, true);
    }

    @NonNull
    private static List<AlbumMedia> loadMediaInternal(@NonNull Context context,
                                                      @Nullable String filterType,
                                                      int offset,
                                                      int limit,
                                                      boolean paged) {
        List<AlbumMedia> results = new ArrayList<>();
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Files.getContentUri("external");
        String selection = MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                + " OR "
                + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO;
        String[] projection = new String[]{
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.MediaColumns.MIME_TYPE,
                MediaStore.Video.VideoColumns.DURATION
        };
        Cursor cursor = null;
        if (paged && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Bundle args = new Bundle();
            args.putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection);
            args.putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, MediaStore.MediaColumns.DATE_ADDED + " DESC");
            args.putInt(ContentResolver.QUERY_ARG_LIMIT, limit);
            args.putInt(ContentResolver.QUERY_ARG_OFFSET, offset);
            cursor = resolver.query(collection, projection, args, null);
        } else {
            cursor = resolver.query(collection, projection, selection, null, MediaStore.MediaColumns.DATE_ADDED + " DESC");
        }
        try (Cursor c = cursor) {
            if (c == null) {
                return results;
            }
            int skipped = 0;
            while (c.moveToNext()) {
                if (paged && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    if (skipped < offset) {
                        skipped++;
                        continue;
                    }
                    if (results.size() >= limit) {
                        break;
                    }
                }
                int mediaType = c.getInt(c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE));
                boolean isVideo = mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO;
                if (MediaFilter.VIDEO.equals(filterType) && !isVideo) {
                    continue;
                }
                if (MediaFilter.IMAGE.equals(filterType) && isVideo) {
                    continue;
                }
                long id = c.getLong(c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID));
                String mimeType = c.getString(c.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE));
                long duration = c.getLong(c.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.DURATION));
                Uri baseUri = isVideo
                        ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                Uri uri = ContentUris.withAppendedId(baseUri, id);
                if (TextUtils.isEmpty(mimeType)) {
                    mimeType = isVideo ? "video/mp4" : "image/jpeg";
                }
                results.add(new AlbumMedia(uri, mimeType, isVideo, duration));
            }
        }
        return results;
    }

    /**
     * Constants describing optional filters.
     */
    public static final class MediaFilter {
        public static final String ALL = "all";
        public static final String IMAGE = "image";
        public static final String VIDEO = "video";

        private MediaFilter() {
        }
    }
}
