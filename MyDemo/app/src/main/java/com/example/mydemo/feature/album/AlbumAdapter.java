package com.example.mydemo.feature.album;

import android.graphics.Bitmap;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mydemo.R;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter showing media grid.
 */
public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.MediaViewHolder> {

    public interface OnMediaClickListener {
        void onMediaClick(@NonNull AlbumMedia media);
    }

    private final List<AlbumMedia> mediaItems = new ArrayList<>();
    private final AlbumThumbnailLoader thumbnailLoader;
    private final OnMediaClickListener clickListener;

    public AlbumAdapter(@NonNull AlbumThumbnailLoader loader, @NonNull OnMediaClickListener listener) {
        this.thumbnailLoader = loader;
        this.clickListener = listener;
    }

    public void submitList(@NonNull List<AlbumMedia> data) {
        mediaItems.clear();
        mediaItems.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album_media, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        holder.bind(mediaItems.get(position));
    }

    @Override
    public int getItemCount() {
        return mediaItems.size();
    }

    public void destroy() {
        thumbnailLoader.shutdown();
    }

    final class MediaViewHolder extends RecyclerView.ViewHolder {

        private final ImageView thumbnailView;
        private final TextView videoTagView;
        private AlbumMedia bound;

        MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnailView = itemView.findViewById(R.id.iv_album_thumbnail);
            videoTagView = itemView.findViewById(R.id.tv_album_video_tag);
            itemView.setOnClickListener(v -> {
                if (bound != null) {
                    clickListener.onMediaClick(bound);
                }
            });
        }

        void bind(@NonNull AlbumMedia media) {
            bound = media;
            String key = media.getUri().toString();
            thumbnailView.setTag(key);
            thumbnailView.setImageResource(R.drawable.bg_panel_white);
            videoTagView.setVisibility(media.isVideo() ? View.VISIBLE : View.GONE);
            if (media.isVideo() && media.getDuration() > 0) {
                videoTagView.setText(formatDuration(media.getDuration()));
            } else if (media.isVideo()) {
                videoTagView.setText(R.string.album_video_tag);
            }
            thumbnailLoader.loadThumbnail(media, (k, bitmap) -> {
                Object tag = thumbnailView.getTag();
                if (!(tag instanceof String) || !TextUtils.equals((String) tag, k)) {
                    return;
                }
                if (bitmap != null) {
                    thumbnailView.setImageBitmap(bitmap);
                } else {
                    thumbnailView.setImageResource(R.drawable.bg_panel_white);
                }
            });
        }

        private String formatDuration(long durationMs) {
            long totalSeconds = durationMs / 1000;
            long minutes = totalSeconds / 60;
            long seconds = totalSeconds % 60;
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}
