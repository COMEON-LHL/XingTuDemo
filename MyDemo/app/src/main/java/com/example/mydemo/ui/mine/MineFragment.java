package com.example.mydemo.ui.mine;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mydemo.R;
import com.example.mydemo.activity.LoginActivity;
import com.example.mydemo.activity.ProfileActivity;

/**
 * “我的”页面 Fragment。
 */
public class MineFragment extends Fragment {

    private TextView tvName;
    private TextView tvDesc;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mine, container, false);
        tvName = view.findViewById(R.id.tv_mine_name);
        tvDesc = view.findViewById(R.id.tv_mine_desc);
        view.findViewById(R.id.item_profile).setOnClickListener(v -> openProfile());
        view.findViewById(R.id.item_collection).setOnClickListener(v -> showToast("收藏夹开发中"));
        view.findViewById(R.id.item_settings).setOnClickListener(v -> showToast("系统设置开发中"));
        view.findViewById(R.id.btn_logout).setOnClickListener(v -> logout());
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        bindUserInfo();
    }

    private void bindUserInfo() {
        Context context = getContext();
        if (context == null) {
            return;
        }
        if (tvName == null || tvDesc == null) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(ProfileActivity.PREF_PROFILE, Context.MODE_PRIVATE);
        String name = prefs.getString(ProfileActivity.KEY_PROFILE_NAME, "醒图学员");
        String signature = prefs.getString(ProfileActivity.KEY_PROFILE_SIGNATURE, "欢迎加入醒图训练营");
        tvName.setText(name);
        tvDesc.setText(signature);
    }

    private void openProfile() {
        Context context = getContext();
        if (context != null) {
            startActivity(new Intent(context, ProfileActivity.class));
        }
    }

    private void logout() {
        Context context = getContext();
        if (context == null) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(ProfileActivity.PREF_PROFILE, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(ProfileActivity.KEY_IS_LOGIN, false).apply();
        Toast.makeText(context, R.string.profile_logout_toast, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(context, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void showToast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
