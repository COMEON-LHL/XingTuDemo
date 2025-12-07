package com.example.mydemo.ui.info;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mydemo.R;
import com.example.mydemo.data.model.InfoArticle;

/**
 * 资讯详情页。
 */
public class InfoDetailActivity extends AppCompatActivity {

    private static final String EXTRA_ARTICLE = "extra_article";

    public static Intent createIntent(Context context, InfoArticle article) {
        Intent intent = new Intent(context, InfoDetailActivity.class);
        intent.putExtra(EXTRA_ARTICLE, article);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info_detail);
        InfoArticle article = getIntent().getParcelableExtra(EXTRA_ARTICLE);
        bindArticle(article);
    }

    private void bindArticle(@Nullable InfoArticle article) {
        if (article == null) {
            finish();
            return;
        }
        TextView tvTag = findViewById(R.id.tv_detail_tag);
        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvMeta = findViewById(R.id.tv_detail_meta);
        TextView tvContent = findViewById(R.id.tv_detail_content);

        tvTag.setText(article.getTag());
        tvTitle.setText(article.getTitle());
        tvMeta.setText(article.getTime() + "  |  " + article.getReads());
        StringBuilder contentBuilder = new StringBuilder(article.getDescription())
                .append("\n\n")
                .append("· 课程实践：将案例拆为需求、设计、实现三部分。\n")
                .append("· 关键指标：持续跟踪留存、播放完成率、用户满意度。\n")
                .append("· 研发心得：利用Jetpack组件与数据存储，快速迭代稳定版本。\n\n")
                .append("以上内容由醒图训练营自动生成，用于展示资讯详情页结构。");
        tvContent.setText(contentBuilder.toString());
    }
}
