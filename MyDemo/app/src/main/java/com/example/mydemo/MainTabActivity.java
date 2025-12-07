package com.example.mydemo;

import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.mydemo.ui.home.HomeFragment;
import com.example.mydemo.ui.info.InfoFragment;
import com.example.mydemo.ui.mine.MineFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;
import java.util.Map;

/**
 * 承载“首页-资讯-我的”三个主入口的Tab Activity。
 */
public class MainTabActivity extends AppCompatActivity {

    private final Map<Integer, Fragment> fragments = new HashMap<>();
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_tab);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        initFragments();
        bottomNavigationView.setOnItemSelectedListener(item -> {
            switchFragment(item.getItemId());
            return true;
        });
        bottomNavigationView.setSelectedItemId(R.id.menu_home);
    }

    private void initFragments() {
        fragments.put(R.id.menu_home, findOrCreateFragment(R.id.menu_home, "menu_home", new HomeFragment()));
        fragments.put(R.id.menu_info, findOrCreateFragment(R.id.menu_info, "menu_info", new InfoFragment()));
        fragments.put(R.id.menu_mine, findOrCreateFragment(R.id.menu_mine, "menu_mine", new MineFragment()));

        // 先将所有已添加的隐藏，避免恢复状态时重叠
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            transaction.hide(fragment);
        }
        transaction.commitNowAllowingStateLoss();
    }

    private Fragment findOrCreateFragment(int menuId, String tag, Fragment fallback) {
        Fragment existing = getSupportFragmentManager().findFragmentByTag(tag);
        return existing != null ? existing : fallback;
    }

    private void switchFragment(@IdRes int menuId) {
        Fragment target = fragments.get(menuId);
        if (target == null) {
            return;
        }
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        for (Map.Entry<Integer, Fragment> entry : fragments.entrySet()) {
            Fragment fragment = entry.getValue();
            if (fragment.isAdded()) {
                if (entry.getKey() == menuId) {
                    transaction.show(fragment);
                } else {
                    transaction.hide(fragment);
                }
            }
        }
        if (!target.isAdded()) {
            transaction.add(R.id.fragment_container, target, getTagForMenu(menuId));
        }
        transaction.commitAllowingStateLoss();
    }

    private String getTagForMenu(int menuId) {
        if (menuId == R.id.menu_home) {
            return "menu_home";
        } else if (menuId == R.id.menu_info) {
            return "menu_info";
        }
        return "menu_mine";
    }

    public void switchToTab(@IdRes int menuId) {
        bottomNavigationView.setSelectedItemId(menuId);
    }
}
