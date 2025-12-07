package com.example.mydemo.feature.editor;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Hosts the OpenGL renderer and handles gesture interactions + bitmap decoding.
 */
public class PhotoEditorView extends android.opengl.GLSurfaceView {

    private static final float MAX_SCALE = 4f;

    public interface ImageLoadListener {
        @MainThread
        void onImageLoaded();

        @MainThread
        void onImageLoadFailed(@NonNull Throwable throwable);
    }

    private final PhotoRenderer renderer;
    private final ScaleGestureDetector scaleDetector;
    private final GestureDetector gestureDetector;
    private final ExecutorService decodeExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ImageLoadListener imageLoadListener;
    private Bitmap currentBitmap;
    private Uri currentUri;

    private float baseScale = 1f;
    private float currentScale = 1f;
    private float baseOffsetX;
    private float baseOffsetY;
    private float translationX;
    private float translationY;

    private int viewWidth;
    private int viewHeight;
    private float cropAspectRatio;

    private final Deque<EditorState> undoStack = new ArrayDeque<>();
    private final Deque<EditorState> redoStack = new ArrayDeque<>();
    private static final int MAX_HISTORY = 20;
    private EditorHistoryListener historyListener;

    public PhotoEditorView(@NonNull Context context) {
        this(context, null);
    }

    public interface EditorHistoryListener {
        void onHistoryChanged(boolean canUndo, boolean canRedo);
    }

    public PhotoEditorView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setEGLContextClientVersion(2);
        renderer = new PhotoRenderer();
        setRenderer(renderer);
        setRenderMode(RENDERMODE_WHEN_DIRTY);
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
        gestureDetector = new GestureDetector(context, new GestureListener());
    }

    public void setImageLoadListener(@Nullable ImageLoadListener listener) {
        this.imageLoadListener = listener;
    }

    public void setHistoryListener(@Nullable EditorHistoryListener listener) {
        this.historyListener = listener;
        notifyHistoryListener();
    }

    public void setCropAspectRatio(float ratio) {
        this.cropAspectRatio = ratio;
    }

    public void setImageUri(@NonNull Uri uri) {
        currentUri = uri;
        decodeExecutor.submit(() -> {
            try {
                Bitmap bitmap = decodeBitmap(uri);
                mainHandler.post(() -> bindBitmap(bitmap));
            } catch (IOException | RuntimeException e) {
                mainHandler.post(() -> {
                    if (imageLoadListener != null) {
                        imageLoadListener.onImageLoadFailed(e);
                    }
                });
            }
        });
    }

    private void bindBitmap(@Nullable Bitmap bitmap) {
        if (bitmap == null) {
            if (imageLoadListener != null) {
                imageLoadListener.onImageLoadFailed(new IllegalStateException("Bitmap decode failed"));
            }
            return;
        }
        if (currentBitmap != null && !currentBitmap.isRecycled()) {
            currentBitmap.recycle();
        }
        currentBitmap = bitmap;
        resetTransform();
        requestRender();
        queueEvent(() -> renderer.setBitmap(bitmap));
        if (imageLoadListener != null) {
            imageLoadListener.onImageLoaded();
        }
    }

    private Bitmap decodeBitmap(@NonNull Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sampleSize = 1;
        final int maxSize = 4096;
        while ((bounds.outWidth / sampleSize) > maxSize || (bounds.outHeight / sampleSize) > maxSize) {
            sampleSize *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = Math.max(1, sampleSize);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(in, null, opts);
        }
    }

    private void resetTransform() {
        currentScale = 1f;
        translationX = 0f;
        translationY = 0f;
        computeBaseValues();
        applyTransform();
        clearHistory();
    }

    private void computeBaseValues() {
        if (currentBitmap == null || viewWidth == 0 || viewHeight == 0) {
            return;
        }
        float widthRatio = (float) viewWidth / currentBitmap.getWidth();
        float heightRatio = (float) viewHeight / currentBitmap.getHeight();
        baseScale = Math.min(widthRatio, heightRatio);
        float scaledWidth = currentBitmap.getWidth() * baseScale;
        float scaledHeight = currentBitmap.getHeight() * baseScale;
        baseOffsetX = (viewWidth - scaledWidth) / 2f;
        baseOffsetY = (viewHeight - scaledHeight) / 2f;
    }

    private void applyTransform() {
        if (currentBitmap == null) {
            return;
        }
        clampTranslation();
        float displayScale = baseScale * currentScale;
        float totalOffsetX = baseOffsetX + translationX;
        float totalOffsetY = baseOffsetY + translationY;
        queueEvent(() -> renderer.updateTransform(displayScale, totalOffsetX, totalOffsetY));
        requestRender();
    }

    private void clampTranslation() {
        float scaledWidth = currentBitmap.getWidth() * baseScale * currentScale;
        float scaledHeight = currentBitmap.getHeight() * baseScale * currentScale;
        float limitX = Math.max(0f, (scaledWidth - viewWidth) / 2f);
        float limitY = Math.max(0f, (scaledHeight - viewHeight) / 2f);
        translationX = Math.min(Math.max(translationX, -limitX), limitX);
        translationY = Math.min(Math.max(translationY, -limitY), limitY);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        boolean result = scaleDetector.onTouchEvent(event);
        result = gestureDetector.onTouchEvent(event) || result;
        if (event.getActionMasked() == MotionEvent.ACTION_UP
                || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            recordHistoryPoint();
        }
        return result || super.onTouchEvent(event);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewWidth = w;
        viewHeight = h;
        queueEvent(() -> renderer.updateViewport(w, h));
        computeBaseValues();
        applyTransform();
    }

    public void reset() {
        resetTransform();
    }

    public boolean undo() {
        if (undoStack.size() <= 1) {
            return false;
        }
        EditorState currentState = undoStack.pop();
        redoStack.push(currentState);
        EditorState previous = undoStack.peek();
        if (previous != null) {
            applyEditorState(previous);
            notifyHistoryListener();
            return true;
        }
        return false;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        EditorState state = redoStack.pop();
        undoStack.push(state);
        applyEditorState(state);
        notifyHistoryListener();
        return true;
    }

    public boolean canUndo() {
        return undoStack.size() > 1;
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public ExportState createExportState() {
        ExportState state = new ExportState();
        state.bitmap = currentBitmap;
        state.baseScale = baseScale;
        state.userScale = currentScale;
        state.baseOffsetX = baseOffsetX;
        state.baseOffsetY = baseOffsetY;
        state.translationX = translationX;
        state.translationY = translationY;
        state.viewWidth = viewWidth;
        state.viewHeight = viewHeight;
        state.sourceUri = currentUri;
        state.cropAspectRatio = cropAspectRatio;
        return state;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        decodeExecutor.shutdownNow();
        queueEvent(renderer::release);
    }

    private final class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            currentScale *= detector.getScaleFactor();
            currentScale = Math.max(1f, Math.min(currentScale, MAX_SCALE));
            applyTransform();
            return true;
        }
    }

    private final class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            translationX -= distanceX;
            translationY -= distanceY;
            applyTransform();
            return true;
        }

        @Override
        public boolean onDoubleTap(MotionEvent e) {
            currentScale = Math.min(MAX_SCALE, currentScale + 0.5f);
            applyTransform();
            recordHistoryPoint();
            return true;
        }
    }

    /**
     * Snapshot of the current editing state for export.
     */
    public static class ExportState {
        private Bitmap bitmap;
        private Uri sourceUri;
        private float baseScale;
        private float userScale;
        private float baseOffsetX;
        private float baseOffsetY;
        private float translationX;
        private float translationY;
        private int viewWidth;
        private int viewHeight;
        private float cropAspectRatio;

        @Nullable
        public Bitmap getBitmap() {
            return bitmap;
        }

        public float getBaseScale() {
            return baseScale;
        }

        public float getUserScale() {
            return userScale;
        }

        public float getBaseOffsetX() {
            return baseOffsetX;
        }

        public float getBaseOffsetY() {
            return baseOffsetY;
        }

        public float getTranslationX() {
            return translationX;
        }

        public float getTranslationY() {
            return translationY;
        }

        public int getViewWidth() {
            return viewWidth;
        }

        public int getViewHeight() {
            return viewHeight;
        }

        public Uri getSourceUri() {
            return sourceUri;
        }

        public float getCropAspectRatio() {
            return cropAspectRatio;
        }
    }

    private void recordHistoryPoint() {
        if (currentBitmap == null) {
            return;
        }
        EditorState latest = EditorState.fromValues(currentScale, translationX, translationY);
        if (!undoStack.isEmpty() && undoStack.peek().isSimilar(latest)) {
            return;
        }
        undoStack.push(latest);
        while (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }
        redoStack.clear();
        notifyHistoryListener();
    }

    private void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        if (currentBitmap != null) {
            undoStack.push(EditorState.fromValues(currentScale, translationX, translationY));
        }
        notifyHistoryListener();
    }

    private void applyEditorState(@NonNull EditorState state) {
        currentScale = state.scale;
        translationX = state.translationX;
        translationY = state.translationY;
        applyTransform();
    }

    private void notifyHistoryListener() {
        if (historyListener != null) {
            historyListener.onHistoryChanged(canUndo(), canRedo());
        }
    }

    private static final class EditorState {
        final float scale;
        final float translationX;
        final float translationY;

        EditorState(float scale, float translationX, float translationY) {
            this.scale = scale;
            this.translationX = translationX;
            this.translationY = translationY;
        }

        static EditorState fromValues(float scale, float tx, float ty) {
            return new EditorState(scale, tx, ty);
        }

        boolean isSimilar(@NonNull EditorState other) {
            return Math.abs(scale - other.scale) < 0.01f
                    && Math.abs(translationX - other.translationX) < 4f
                    && Math.abs(translationY - other.translationY) < 4f;
        }
    }
}
