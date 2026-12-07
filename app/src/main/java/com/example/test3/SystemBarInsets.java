package com.example.test3;

import android.app.Activity;
import android.view.View;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Android 15（targetSdk 35）起强制全屏 edge-to-edge，界面内容会被状态栏 / 导航栏遮挡。
 * 这里在窗口 attach 之后取一次根窗口 insets，给 activity 的内容根视图补上系统栏内边距，
 * 保证顶部第一行列表项和底部按钮都完整显示。
 */
public final class SystemBarInsets {

    private SystemBarInsets() {
    }

    public static void apply(Activity activity) {
        Window window = activity.getWindow();
        window.getDecorView().post(() -> {
            View root = activity.findViewById(android.R.id.content);
            WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(window.getDecorView());
            if (root == null || insets == null) {
                return;
            }
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            root.setPadding(bars.left, bars.top, bars.right, bars.bottom);
        });
    }
}
