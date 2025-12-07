package com.example.mydemo.feature.anr;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 简易 ANR 监控：后台线程定期往主线程投递任务，若在阈值内未执行视为一次 ANR 事件并记录日志。
 */
public class AnrMonitor extends Thread {

    private static final long DEFAULT_TIMEOUT_MS = 5000L;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final long timeoutMs;
    private final File logFile;
    private final AtomicInteger anrCount = new AtomicInteger();
    private volatile boolean running = true;

    public AnrMonitor(@NonNull Context context) {
        this(context, DEFAULT_TIMEOUT_MS);
    }

    public AnrMonitor(@NonNull Context context, long timeoutMs) {
        super("ANR-Monitor");
        this.timeoutMs = timeoutMs;
        setDaemon(true);
        File dir = new File(context.getFilesDir(), "logs");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        logFile = new File(dir, "anr_monitor_log.txt");
        ensureLogInitialized();
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            CountDownLatch latch = new CountDownLatch(1);
            mainHandler.post(latch::countDown);
            try {
                boolean responded = latch.await(timeoutMs, TimeUnit.MILLISECONDS);
                if (!responded) {
                    handleAnrEvent();
                }
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }

    private void handleAnrEvent() {
        anrCount.incrementAndGet();
        writeLog();
    }

    private void writeLog() {
        StringBuilder builder = new StringBuilder();
        builder.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date()))
                .append(" [ANR] main thread blocked >= ")
                .append(timeoutMs)
                .append("ms\n");
        StackTraceElement[] stack = Looper.getMainLooper().getThread().getStackTrace();
        for (StackTraceElement element : stack) {
            builder.append("    at ").append(element.toString()).append("\n");
        }
        builder.append("\n");
        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.write(builder.toString());
        } catch (IOException ignored) {
        }
    }

    private void ensureLogInitialized() {
        if (logFile.exists() && logFile.length() > 0) {
            return;
        }
        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.write("ANR monitor started at "
                    + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())
                    + ". 当前暂无 ANR 记录，若出现阻塞将写入此文件。\n\n");
        } catch (IOException ignore) {
        }
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    public int getAnrCount() {
        return anrCount.get();
    }

    @NonNull
    public File getLogFile() {
        return logFile;
    }
}
