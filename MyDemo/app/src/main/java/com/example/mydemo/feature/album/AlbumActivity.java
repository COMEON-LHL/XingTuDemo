package com.example.mydemo.feature.album;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mydemo.R;
import com.example.mydemo.feature.album.perf.AlbumPerformanceTracker;
import com.example.mydemo.feature.editor.EditorActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 相册页：runtime permission + MediaStore + RecyclerView grid + 性能对比。
 */
public class AlbumActivity extends AppCompatActivity implements AlbumAdapter.OnMediaClickListener {

    private static final int REQUEST_STORAGE = 0x88;
    private static final int PAGE_SIZE = 60;
    public static final String EXTRA_MEDIA_FILTER = "extra_media_filter";

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View emptyContainer;
    private Button retryButton;
    private AlbumAdapter adapter;
    private AlbumThumbnailLoader thumbnailLoader;
    private ExecutorService executor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String currentFilter = AlbumRepository.MediaFilter.ALL;
    private final List<AlbumMedia> mediaItems = new ArrayList<>();
    private boolean isLoading = false;
    private boolean hasMore = true;
    private int currentOffset = 0;
    private AlbumPerformanceTracker performanceTracker;
    private ScrollPrefetchController prefetchController;

    public static Intent createIntent(@NonNull android.content.Context context, @Nullable String filter) {
        Intent intent = new Intent(context, AlbumActivity.class);
        if (filter != null) {
            intent.putExtra(EXTRA_MEDIA_FILTER, filter);
        }
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album);
        currentFilter = getIntent().getStringExtra(EXTRA_MEDIA_FILTER);
        if (currentFilter == null) {
            currentFilter = AlbumRepository.MediaFilter.ALL;
        }
        setupViews();
        if (hasPermission()) {
            reloadMedia();
        } else {
            requestPermission();
        }
    }

    private void setupViews() {
        Toolbar toolbar = findViewById(R.id.album_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_nav_back);
        toolbar.setNavigationOnClickListener(v -> finish());
        recyclerView = findViewById(R.id.album_recycler);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        recyclerView.setLayoutManager(gridLayoutManager);
        progressBar = findViewById(R.id.album_progress);
        emptyContainer = findViewById(R.id.album_empty_view);
        retryButton = findViewById(R.id.btn_album_retry);
        retryButton.setOnClickListener(v -> {
            if (hasPermission()) {
                reloadMedia();
            } else {
                requestPermission();
            }
        });
        thumbnailLoader = new AlbumThumbnailLoader(this);
        adapter = new AlbumAdapter(thumbnailLoader, this);
        recyclerView.setAdapter(adapter);
        prefetchController = new ScrollPrefetchController();
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                prefetchController.onScrolled(dy);
                if (!hasMore || isLoading) {
                    return;
                }
                int lastVisible = gridLayoutManager.findLastVisibleItemPosition();
                int total = adapter.getItemCount();
                if (prefetchController.shouldPrefetch(total, lastVisible)) {
                    loadNextPage();
                }
            }
        });
        performanceTracker = new AlbumPerformanceTracker(this);
        performanceTracker.attachScrollMonitor(recyclerView);
        performanceTracker.setPhase("baseline");
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean images = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
            boolean video = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO)
                    == PackageManager.PERMISSION_GRANTED;
            if (AlbumRepository.MediaFilter.VIDEO.equals(currentFilter)) {
                return video;
            }
            return images && video;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (AlbumRepository.MediaFilter.VIDEO.equals(currentFilter)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_VIDEO},
                        REQUEST_STORAGE);
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO},
                        REQUEST_STORAGE);
            }
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_STORAGE);
        }
    }

    private void reloadMedia() {
        mediaItems.clear();
        adapter.submitList(new ArrayList<>());
        currentOffset = 0;
        hasMore = true;
        isLoading = false;
        if (thumbnailLoader != null) {
            thumbnailLoader.clearCache();
        }
        showLoading(true);
        resetExecutor();
        loadNextPage();
    }

    private void loadNextPage() {
        if (isLoading || !hasMore) {
            return;
        }
        isLoading = true;
        performanceTracker.setPhase("optimized");
        performanceTracker.markLoadStart();
        int pageIndex = currentOffset / PAGE_SIZE;
        executor.execute(() -> {
            SampleMediaSeeder.ensureSeeded(this);
            List<AlbumMedia> media = AlbumRepository.loadMediaPage(this, currentFilter, currentOffset, PAGE_SIZE);
            mainHandler.post(() -> {
                isLoading = false;
                showLoading(false);
                currentOffset += media.size();
                hasMore = media.size() == PAGE_SIZE;
                mediaItems.addAll(media);
                adapter.submitList(new ArrayList<>(mediaItems));
                emptyContainer.setVisibility(mediaItems.isEmpty() ? View.VISIBLE : View.GONE);
                performanceTracker.markLoadEnd(pageIndex, media.size());
            });
        });
    }

    private void resetExecutor() {
        if (executor != null) {
            executor.shutdownNow();
        }
        executor = Executors.newSingleThreadExecutor();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setAlpha(show ? 0.3f : 1f);
    }

    @Override
    public void onMediaClick(@NonNull AlbumMedia media) {
        if (media.isVideo()) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(media.getUri(), media.getMimeType());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.preview_video_not_found, Toast.LENGTH_SHORT).show();
            }
            return;
        }
        startActivity(EditorActivity.createIntent(this, media.getUri()));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE) {
            boolean granted = true;
            for (int result : grantResults) {
                granted &= result == PackageManager.PERMISSION_GRANTED;
            }
            if (granted) {
                reloadMedia();
            } else {
                Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
        if (adapter != null) {
            adapter.destroy();
        }
    }
}
