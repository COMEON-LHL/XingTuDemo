package com.example.mydemo.ui.recyclerview.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mydemo.R;
import com.example.mydemo.data.model.InfoArticle;

import java.util.ArrayList;
import java.util.List;

public class InfoArticleAdapter extends RecyclerView.Adapter<InfoArticleAdapter.InfoViewHolder> {

    public interface OnArticleClickListener {
        void onArticleClick(@NonNull InfoArticle article);
    }

    private final List<InfoArticle> data = new ArrayList<>();
    private final OnArticleClickListener listener;

    public InfoArticleAdapter(@NonNull OnArticleClickListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<InfoArticle> newData) {
        data.clear();
        data.addAll(newData);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InfoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_info_article, parent, false);
        return new InfoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InfoViewHolder holder, int position) {
        InfoArticle article = data.get(position);
        holder.title.setText(article.getTitle());
        holder.desc.setText(article.getDescription());
        holder.tag.setText(article.getTag());
        holder.time.setText(article.getTime());
        holder.meta.setText(article.getReads());
        holder.badge.setVisibility(article.isHighlight() ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> listener.onArticleClick(article));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class InfoViewHolder extends RecyclerView.ViewHolder {
        TextView tag;
        TextView badge;
        TextView title;
        TextView desc;
        TextView time;
        TextView meta;

        public InfoViewHolder(@NonNull View itemView) {
            super(itemView);
            tag = itemView.findViewById(R.id.tv_tag);
            badge = itemView.findViewById(R.id.tv_badge);
            title = itemView.findViewById(R.id.tv_title);
            desc = itemView.findViewById(R.id.tv_desc);
            time = itemView.findViewById(R.id.tv_time);
            meta = itemView.findViewById(R.id.tv_meta);
        }
    }
}
