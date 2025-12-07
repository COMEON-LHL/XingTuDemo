package com.example.mydemo.feature.editor;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mydemo.R;
import com.google.android.material.chip.ChipGroup;

/**
 * 编辑器页面：OpenGL 渲染 + 手势编辑 + 导出。
 */
public class EditorActivity extends AppCompatActivity implements
        PhotoEditorView.ImageLoadListener,
        PhotoEditorView.EditorHistoryListener {

    private PhotoEditorView editorView;
    private ProgressBar progressBar;
    private TextView hintView;
    private PhotoExportManager exportManager;
    private CropOverlayView cropOverlayView;
    private ImageButton undoButton;
    private ImageButton redoButton;

    public static Intent createIntent(@NonNull Context context, @NonNull Uri uri) {
        Intent intent = new Intent(context, EditorActivity.class);
        intent.setData(uri);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);
        exportManager = new PhotoExportManager(this);
        editorView = findViewById(R.id.photo_editor_view);
        progressBar = findViewById(R.id.editor_progress);
        hintView = findViewById(R.id.tv_editor_hint);
        cropOverlayView = findViewById(R.id.crop_overlay);
        Uri uri = getIntent().getData();
        if (uri == null) {
            Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        editorView.setImageLoadListener(this);
        ImageButton resetButton = findViewById(R.id.btn_editor_reset);
        ImageButton exportButton = findViewById(R.id.btn_editor_export);
        resetButton.setOnClickListener(v -> editorView.reset());
        exportButton.setOnClickListener(v -> exportImage());
        findViewById(R.id.editor_back).setOnClickListener(v -> finish());
        undoButton = findViewById(R.id.btn_editor_undo);
        redoButton = findViewById(R.id.btn_editor_redo);
        undoButton.setOnClickListener(v -> {
            if (!editorView.undo()) {
                Toast.makeText(this, R.string.editor_undo, Toast.LENGTH_SHORT).show();
            }
        });
        redoButton.setOnClickListener(v -> {
            if (!editorView.redo()) {
                Toast.makeText(this, R.string.editor_redo, Toast.LENGTH_SHORT).show();
            }
        });
        ChipGroup ratioGroup = findViewById(R.id.chip_ratio_group);
        ratioGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyCropRatio(group.getCheckedChipId()));
        editorView.setHistoryListener(this);
        editorView.setImageUri(uri);
        applyCropRatio(ratioGroup.getCheckedChipId());
    }

    private void exportImage() {
        hintView.setText(R.string.export_in_progress);
        progressBar.setVisibility(View.VISIBLE);
        PhotoEditorView.ExportState state = editorView.createExportState();
        exportManager.export(state, new PhotoExportManager.Callback() {
            @Override
            public void onExportSuccess(@NonNull Uri uri) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    hintView.setText(R.string.editor_export_success);
                    Toast.makeText(EditorActivity.this, R.string.editor_export_success, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onExportFailed(@NonNull Throwable throwable) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    hintView.setText(R.string.editor_export_fail);
                    Toast.makeText(EditorActivity.this, R.string.editor_export_fail, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onImageLoaded() {
        progressBar.setVisibility(View.GONE);
        hintView.setText(R.string.editor_hint_gesture);
    }

    @Override
    public void onImageLoadFailed(@NonNull Throwable throwable) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, throwable.getMessage(), Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        exportManager.shutdown();
    }

    @Override
    protected void onPause() {
        super.onPause();
        editorView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        editorView.onResume();
    }

    private void applyCropRatio(int chipId) {
        float ratio;
        if (chipId == R.id.chip_ratio_square) {
            ratio = 1f;
        } else if (chipId == R.id.chip_ratio_34) {
            ratio = 3f / 4f;
        } else if (chipId == R.id.chip_ratio_916) {
            ratio = 9f / 16f;
        } else {
            ratio = 0f;
        }
        editorView.setCropAspectRatio(ratio);
        cropOverlayView.setAspectRatio(ratio);
    }

    @Override
    public void onHistoryChanged(boolean canUndo, boolean canRedo) {
        updateButtonState(undoButton, canUndo);
        updateButtonState(redoButton, canRedo);
    }

    private void updateButtonState(@NonNull ImageButton button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.3f);
    }
}
