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

import com.example.mydemo.AppMainActivity;
import com.example.mydemo.R;

/**
 * 个人中心：展示头像、昵称、签名，并通过SharedPreferences落地。
 */
public class  ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String PREF_PROFILE = "profile_prefs";
    public static final String KEY_ACCOUNT_NAME = "key_account_name";
    public static final String KEY_PROFILE_NAME = "key_profile_name";
    public static final String KEY_PROFILE_SIGNATURE = "key_profile_signature";
    public static final String KEY_IS_LOGIN = "key_is_login";

    private TextView tvUserName;
    private TextView tvSignature;
    private EditText editUserName;
    private EditText editSignature;

    private SharedPreferences profilePrefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        profilePrefs = getSharedPreferences(PREF_PROFILE, MODE_PRIVATE);
        if (!profilePrefs.getBoolean(KEY_IS_LOGIN, false)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_profile);
        initViews();
        bindProfileInfo();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_user_name);
        tvSignature = findViewById(R.id.tv_signature);
        editUserName = findViewById(R.id.edit_user_name);
        editSignature = findViewById(R.id.edit_signature);

        findViewById(R.id.btn_save_profile).setOnClickListener(v -> saveProfile());
        findViewById(R.id.btn_logout).setOnClickListener(v -> logout());
        findViewById(R.id.btn_open_demo).setOnClickListener(v -> {
            startActivity(new Intent(this, AppMainActivity.class));
        });

        int[] clickableIds = new int[]{
                R.id.item_account,
                R.id.item_signature,
                R.id.item_collection,
                R.id.item_history,
                R.id.item_password,
                R.id.item_feedback,
                R.id.item_settings,
                R.id.item_growth,
                R.id.item_knowledge,
                R.id.item_trend,
                R.id.item_version
        };
        for (int id : clickableIds) {
            View view = findViewById(id);
            if (view != null) {
                view.setOnClickListener(this);
            }
        }
    }

    private void bindProfileInfo() {
        String defaultName = profilePrefs.getString(KEY_ACCOUNT_NAME, "醒图学员");
        String displayName = profilePrefs.getString(KEY_PROFILE_NAME, defaultName);
        String defaultSignature = getString(R.string.profile_signature_hint);
        String signature = profilePrefs.getString(KEY_PROFILE_SIGNATURE, defaultSignature);

        tvUserName.setText(displayName);
        tvSignature.setText(signature);
        editUserName.setText(displayName);
        editSignature.setText(signature);
    }

    private void saveProfile() {
        String name = editUserName.getText().toString().trim();
        String signature = editSignature.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            name = getString(R.string.profile_title);
        }
        if (TextUtils.isEmpty(signature)) {
            signature = getString(R.string.profile_signature_hint);
        }
        profilePrefs.edit()
                .putString(KEY_PROFILE_NAME, name)
                .putString(KEY_PROFILE_SIGNATURE, signature)
                .apply();
        tvUserName.setText(name);
        tvSignature.setText(signature);
        Toast.makeText(this, R.string.profile_saved_toast, Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        profilePrefs.edit().putBoolean(KEY_IS_LOGIN, false).apply();
        Toast.makeText(this, R.string.profile_logout_toast, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onClick(View v) {
        String label = getLabelForView(v.getId());
        if (!TextUtils.isEmpty(label)) {
            Toast.makeText(this, getString(R.string.profile_click_toast, label), Toast.LENGTH_SHORT).show();
        }
    }

    @NonNull
    private String getLabelForView(int id) {
        if (id == R.id.item_account) {
            return getString(R.string.profile_item_account);
        } else if (id == R.id.item_signature) {
            return getString(R.string.profile_item_signature);
        } else if (id == R.id.item_collection) {
            return getString(R.string.profile_item_collection);
        } else if (id == R.id.item_history) {
            return getString(R.string.profile_item_history);
        } else if (id == R.id.item_password) {
            return getString(R.string.profile_item_password);
        } else if (id == R.id.item_feedback) {
            return getString(R.string.profile_item_feedback);
        } else if (id == R.id.item_settings) {
            return getString(R.string.profile_item_settings);
        } else if (id == R.id.item_growth) {
            return getString(R.string.profile_item_growth);
        } else if (id == R.id.item_knowledge) {
            return getString(R.string.profile_item_knowledge);
        } else if (id == R.id.item_trend) {
            return getString(R.string.profile_item_trend);
        } else if (id == R.id.item_version) {
            return getString(R.string.profile_item_version);
        }
        return getString(R.string.profile_title);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
