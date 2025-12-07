package com.example.mydemo;

import android.app.Application;

import androidx.annotation.Nullable;

import com.example.mydemo.feature.anr.AnrMonitor;

/**
 * Custom Application used to bootstrap global monitors.
 */
public class MyDemoApp extends Application {

    private static MyDemoApp instance;
    private AnrMonitor anrMonitor;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        anrMonitor = new AnrMonitor(this);
        anrMonitor.start();
    }

    public static MyDemoApp getInstance() {
        return instance;
    }

    @Nullable
    public AnrMonitor getAnrMonitor() {
        return anrMonitor;
    }
}
