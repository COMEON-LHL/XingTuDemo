package com.example.mydemo.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mydemo.MainTabActivity;
import com.example.mydemo.R;

/**
 * create by WUzejian on 2025/11/20
 */
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        // 模拟启动延迟
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(ProfileActivity.PREF_PROFILE, MODE_PRIVATE);
            boolean isLogin = prefs.getBoolean(ProfileActivity.KEY_IS_LOGIN, false);
            Class<?> target = isLogin ? MainTabActivity.class : LoginActivity.class;
            Intent intent = new Intent(SplashActivity.this, target);
            startActivity(intent);
            finish();
        }, 1500); // 1.5秒延迟
    }


}
