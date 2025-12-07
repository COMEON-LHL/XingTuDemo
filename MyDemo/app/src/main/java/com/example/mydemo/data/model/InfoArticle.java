package com.example.mydemo.data.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * 简单资讯实体，提供本地Mock数据和Intent传输能力。
 */
public class InfoArticle implements Parcelable {
    private final String title;
    private final String description;
    private final String tag;
    private final String time;
    private final String reads;
    private final boolean highlight;

    public InfoArticle(String title, String description, String tag, String time, String reads, boolean highlight) {
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.time = time;
        this.reads = reads;
        this.highlight = highlight;
    }

    protected InfoArticle(Parcel in) {
        title = in.readString();
        description = in.readString();
        tag = in.readString();
        time = in.readString();
        reads = in.readString();
        highlight = in.readByte() != 0;
    }

    public static final Creator<InfoArticle> CREATOR = new Creator<InfoArticle>() {
        @Override
        public InfoArticle createFromParcel(Parcel in) {
            return new InfoArticle(in);
        }

        @Override
        public InfoArticle[] newArray(int size) {
            return new InfoArticle[size];
        }
    };

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTag() {
        return tag;
    }

    public String getTime() {
        return time;
    }

    public String getReads() {
        return reads;
    }

    public boolean isHighlight() {
        return highlight;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(tag);
        dest.writeString(time);
        dest.writeString(reads);
        dest.writeByte((byte) (highlight ? 1 : 0));
    }
}
