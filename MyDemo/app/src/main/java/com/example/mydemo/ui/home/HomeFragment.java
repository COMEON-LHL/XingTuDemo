package com.example.mydemo.ui.home;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mydemo.MainTabActivity;
import com.example.mydemo.R;
import com.example.mydemo.data.info.InfoRepository;
import com.example.mydemo.data.model.InfoArticle;
import com.example.mydemo.feature.album.AlbumActivity;
import com.example.mydemo.feature.album.AlbumRepository;
import com.example.mydemo.ui.info.InfoDetailActivity;
import com.example.mydemo.ui.recyclerview.adapter.InfoArticleAdapter;

/**
 * 首页 Fragment，包含功能模块和今日推荐资讯。
 */
public class HomeFragment extends Fragment implements InfoArticleAdapter.OnArticleClickListener {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initRecycler(view);
        bindClicks(view);
        return view;
    }

    private void initRecycler(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.home_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        InfoArticleAdapter adapter = new InfoArticleAdapter(this);
        recyclerView.setAdapter(adapter);
        adapter.submitList(InfoRepository.getHotArticles(3));
    }

    private void bindClicks(View root) {
        View.OnClickListener openInfo = v -> switchToInfoTab();
        root.findViewById(R.id.btn_open_info).setOnClickListener(openInfo);
        root.findViewById(R.id.entry_news).setOnClickListener(openInfo);
        root.findViewById(R.id.entry_trend).setOnClickListener(openInfo);
        root.findViewById(R.id.entry_community).setOnClickListener(v -> showToast("社区功能开发中"));
        root.findViewById(R.id.entry_knowledge).setOnClickListener(v -> showToast("知识库即将上线"));
        root.findViewById(R.id.tv_more_article).setOnClickListener(openInfo);
        root.findViewById(R.id.btn_open_album).setOnClickListener(v -> openAlbum(AlbumRepository.MediaFilter.ALL));
        root.findViewById(R.id.entry_album).setOnClickListener(v -> openAlbum(AlbumRepository.MediaFilter.ALL));
        root.findViewById(R.id.entry_editor).setOnClickListener(v -> openAlbum(AlbumRepository.MediaFilter.IMAGE));
        root.findViewById(R.id.entry_video).setOnClickListener(v -> openAlbum(AlbumRepository.MediaFilter.VIDEO));
    }

    private void showToast(String text) {
        Toast.makeText(getContext(), text, Toast.LENGTH_SHORT).show();
    }

    private void switchToInfoTab() {
        if (getActivity() instanceof MainTabActivity) {
            ((MainTabActivity) getActivity()).switchToTab(R.id.menu_info);
        }
    }

    private void openAlbum(@Nullable String filter) {
        Context context = getContext();
        if (context != null) {
            startActivity(AlbumActivity.createIntent(context, filter));
        }
    }

    @Override
    public void onArticleClick(@NonNull InfoArticle article) {
        Context context = getContext();
        if (context != null) {
            startActivity(InfoDetailActivity.createIntent(context, article));
        }
    }
}
