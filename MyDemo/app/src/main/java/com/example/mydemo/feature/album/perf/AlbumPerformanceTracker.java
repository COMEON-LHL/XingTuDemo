package com.example.mydemo.feature.album.perf;

import android.content.Context;
import android.os.Environment;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lightweight tracker that records album加载耗时和滚动帧率，对比优化前后的效果。
 */
public class AlbumPerformanceTracker implements Choreographer.FrameCallback {

    private static final String TAG = "AlbumPerfTracker";
    private static final long FRAME_BUDGET_MS = 16L;

    private final File logFile;
    private final Choreographer choreographer = Choreographer.getInstance();

    private long loadStartMs;
    private String currentPhase = "baseline";
    private boolean monitoringFrames;
    private long lastFrameTimeNs;
    private int totalFrames;
    private int droppedFrames;

    public AlbumPerformanceTracker(@NonNull Context context) {
        File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (dir == null) {
            dir = context.getFilesDir();
        }
        logFile = new File(dir, "album_performance_report.txt");
    }

    public void setPhase(@NonNull String phase) {
        currentPhase = phase;
    }

    public void markLoadStart() {
        loadStartMs = SystemClock.elapsedRealtime();
    }

    public void markLoadEnd(int pageIndex, int count) {
        if (loadStartMs == 0) {
            return;
        }
        long duration = SystemClock.elapsedRealtime() - loadStartMs;
        writeLog("LOAD_PAGE",
                "page=" + pageIndex + ",count=" + count + ",durationMs=" + duration + ",phase=" + currentPhase);
        loadStartMs = 0;
    }

    public void attachScrollMonitor(@NonNull RecyclerView recyclerView) {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    startFrameMonitor();
                } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    stopFrameMonitor(recyclerView.computeVerticalScrollOffset(),
                            recyclerView.computeVerticalScrollRange());
                }
            }
        });
    }

    private void startFrameMonitor() {
        if (monitoringFrames) {
            return;
        }
        monitoringFrames = true;
        lastFrameTimeNs = 0;
        totalFrames = 0;
        droppedFrames = 0;
        choreographer.postFrameCallback(this);
    }

    private void stopFrameMonitor(int offset, int range) {
        if (!monitoringFrames) {
            return;
        }
        monitoringFrames = false;
        choreographer.removeFrameCallback(this);
        writeLog("SCROLL",
                "frames=" + totalFrames + ",dropped=" + droppedFrames + ",phase=" + currentPhase
                        + ",offset=" + offset + ",range=" + range);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!monitoringFrames) {
            return;
        }
        if (lastFrameTimeNs > 0) {
            long diffMs = (frameTimeNanos - lastFrameTimeNs) / 1_000_000;
            totalFrames++;
            if (diffMs > FRAME_BUDGET_MS) {
                droppedFrames++;
            }
        }
        lastFrameTimeNs = frameTimeNanos;
        choreographer.postFrameCallback(this);
    }

    private void writeLog(@NonNull String label, @NonNull String content) {
        String line = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                .format(new Date()) + " [" + label + "] " + content + "\n";
        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.write(line);
        } catch (IOException e) {
            Log.e(TAG, "writeLog error", e);
        }
    }

    @NonNull
    public File getLogFile() {
        return logFile;
    }
}
