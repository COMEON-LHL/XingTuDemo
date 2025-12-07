package com.example.mydemo.feature.album;

import android.net.Uri;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Model describing a single media item loaded from MediaStore.
 */
public class AlbumMedia {
    private final Uri uri;
    private final String mimeType;
    private final boolean video;
    private final long duration;

    public AlbumMedia(@NonNull Uri uri, @NonNull String mimeType, boolean video, long duration) {
        this.uri = uri;
        this.mimeType = mimeType;
        this.video = video;
        this.duration = duration;
    }

    @NonNull
    public Uri getUri() {
        return uri;
    }

    @NonNull
    public String getMimeType() {
        return mimeType;
    }

    public boolean isVideo() {
        return video;
    }

    public long getDuration() {
        return duration;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlbumMedia)) {
            return false;
        }
        AlbumMedia media = (AlbumMedia) o;
        return video == media.video
                && Objects.equals(uri, media.uri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uri, video);
    }
}
