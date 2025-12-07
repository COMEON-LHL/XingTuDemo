package com.example.mydemo.ui.info;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mydemo.R;
import com.example.mydemo.data.info.InfoRepository;
import com.example.mydemo.data.model.InfoArticle;
import com.example.mydemo.ui.recyclerview.adapter.InfoArticleAdapter;
import com.google.android.material.chip.ChipGroup;

/**
 * 资讯列表 Fragment。
 */
public class InfoFragment extends Fragment implements InfoArticleAdapter.OnArticleClickListener {

    private InfoArticleAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_info, container, false);
        initRecycler(view);
        initChips(view);
        return view;
    }

    private void initRecycler(View root) {
        RecyclerView recyclerView = root.findViewById(R.id.info_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new InfoArticleAdapter(this);
        recyclerView.setAdapter(adapter);
        adapter.submitList(InfoRepository.getAllArticles());
    }

    private void initChips(View root) {
        ChipGroup chipGroup = root.findViewById(R.id.chip_group);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String tag;
            if (checkedId == R.id.chip_tech) {
                tag = "科技";
            } else if (checkedId == R.id.chip_ai) {
                tag = "智能";
            } else if (checkedId == R.id.chip_career) {
                tag = "职场";
            } else {
                tag = "推荐";
            }
            adapter.submitList(InfoRepository.getArticlesByTag(tag));
        });
    }

    @Override
    public void onArticleClick(@NonNull InfoArticle article) {
        Context context = getContext();
        if (context != null) {
            startActivity(InfoDetailActivity.createIntent(context, article));
        }
    }
}
