package com.example.mydemo.data.info;

import com.example.mydemo.data.model.InfoArticle;

import java.util.ArrayList;
import java.util.List;

/**
 * 提供课程示例使用的Mock资讯数据。
 */
public class InfoRepository {
    private static final List<InfoArticle> ALL_ARTICLES = new ArrayList<>();

    static {
        ALL_ARTICLES.add(new InfoArticle("AI 辅助修图效率翻倍",
                "醒图训练营技术团队基于端侧AI模型，实现了笔触级别的抠图体验，预计将在下期版本灰度。",
                "科技", "2025-01-16", "2.4k阅读", true));
        ALL_ARTICLES.add(new InfoArticle("设计系统：构建跨端统一体验",
                "梳理多端组件样式、交互节奏与品牌语言，形成可沉淀的设计资产库。",
                "产品", "2025-01-15", "1.8k阅读", false));
        ALL_ARTICLES.add(new InfoArticle("客户端性能升级记",
                "通过Profile剖析定位到首页首屏的Bitmap复用问题，最终将内存峰值下降了35%。",
                "职场", "2025-01-14", "3.1k阅读", true));
        ALL_ARTICLES.add(new InfoArticle("多媒体渲染栈如何演进",
                "从OpenGL到Vulkan，讨论移动端实时渲染的演进与踩坑。",
                "科技", "2025-01-12", "4.2k阅读", false));
        ALL_ARTICLES.add(new InfoArticle("增长数据周报",
                "沉淀一套标准指标体系，搭建自动化BI看板，帮助团队日常追踪。",
                "趋势", "2025-01-10", "1.1k阅读", false));
        ALL_ARTICLES.add(new InfoArticle("开源项目贡献指南",
                "学习如何撰写高质量PR、提交代码前的自检清单。",
                "知识", "2025-01-09", "980阅读", false));
    }

    public static List<InfoArticle> getAllArticles() {
        return new ArrayList<>(ALL_ARTICLES);
    }

    public static List<InfoArticle> getHotArticles(int count) {
        return new ArrayList<>(ALL_ARTICLES.subList(0, Math.min(count, ALL_ARTICLES.size())));
    }

    public static List<InfoArticle> getArticlesByTag(String tag) {
        if ("推荐".equals(tag)) {
            return getAllArticles();
        }
        List<InfoArticle> filtered = new ArrayList<>();
        for (InfoArticle article : ALL_ARTICLES) {
            if (article.getTag().contains(tag)) {
                filtered.add(article);
            }
        }
        return filtered;
    }
}
