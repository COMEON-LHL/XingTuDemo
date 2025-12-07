package com.example.mydemo.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mydemo.MainTabActivity;
import com.example.mydemo.R;
import com.example.mydemo.data.database.UserAccount;
import com.example.mydemo.data.database.UserDatabaseHelper;

/**
 * 登录页：基于SQLite验证账号密码并跳转到个人中心。
 */
public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private TextView errorView;

    private UserDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        databaseHelper = new UserDatabaseHelper(this);
        initViews();
    }

    private void initViews() {
        usernameEditText = findViewById(R.id.et_username);
        passwordEditText = findViewById(R.id.et_password);
        errorView = findViewById(R.id.tv_error);

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btn_wechat_login).setOnClickListener(v -> showSocialToast(getString(R.string.login_wechat)));
        findViewById(R.id.btn_apple_login).setOnClickListener(v -> showSocialToast(getString(R.string.login_apple)));

        SharedPreferences prefs = getSharedPreferences(ProfileActivity.PREF_PROFILE, MODE_PRIVATE);
        String savedUsername = prefs.getString(ProfileActivity.KEY_ACCOUNT_NAME, "");
        if (!TextUtils.isEmpty(savedUsername)) {
            usernameEditText.setText(savedUsername);
            usernameEditText.setSelection(savedUsername.length());
        }
    }

    private void attemptLogin() {
        hideError();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.login_empty_error));
            return;
        }
        UserAccount account = databaseHelper.authenticate(username, password);
        if (account == null) {
            showError(getString(R.string.login_fail_error));
        } else {
            persistProfile(account);
            Toast.makeText(this, "欢迎回来，" + account.getDisplayName(), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainTabActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void persistProfile(@NonNull UserAccount account) {
        SharedPreferences prefs = getSharedPreferences(ProfileActivity.PREF_PROFILE, MODE_PRIVATE);
        prefs.edit()
                .putString(ProfileActivity.KEY_ACCOUNT_NAME, account.getUsername())
                .putString(ProfileActivity.KEY_PROFILE_NAME, account.getDisplayName())
                .putString(ProfileActivity.KEY_PROFILE_SIGNATURE, account.getSignature())
                .putBoolean(ProfileActivity.KEY_IS_LOGIN, true)
                .apply();
    }

    private void showSocialToast(@NonNull String platform) {
        Toast.makeText(this, platform + " 暂未开通，欢迎体验账号登录～", Toast.LENGTH_SHORT).show();
    }

    private void showError(@NonNull String message) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorView.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
