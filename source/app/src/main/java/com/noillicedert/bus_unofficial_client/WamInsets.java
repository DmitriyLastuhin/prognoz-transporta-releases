package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Убирает наезд содержимого экрана на строку состояния.
 *
 * На Android 15+ приложение рисуется «от края до края», и без обработки
 * отступов toolbar уходит под часы и значки уведомлений. Здесь для экранов,
 * которые ещё не обрабатывают системные отступы, сверху добавляется ровно
 * высота строки состояния (и выреза), а цвет значков строки состояния
 * подбирается под светлую или тёмную тему.
 *
 * Экраны, у которых уже стоит fitsSystemWindows (главный, прогноз, карты
 * маршрута и остановки), не трогаются — иначе отступ задвоился бы.
 */
public final class WamInsets {

    private static final Map<View, Integer> ORIGINAL_TOP = new WeakHashMap<>();
    private static final Map<View, Boolean> FITTED = new WeakHashMap<>();

    private WamInsets() {
    }

    public static void install(Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable ignored) {
        }
    }

    private static void fit(Activity activity) {
        if (activity == null) {
            return;
        }
        // До Android 15 окно само не заходит под строку состояния — трогать
        // отступы не нужно, иначе получился бы двойной отступ.
        if (Build.VERSION.SDK_INT < 35) {
            return;
        }
        String name = activity.getClass().getName();
        if (name == null || !name.startsWith("com.noillicedert.")) {
            return;
        }
        try {
            ViewGroup content = (ViewGroup) activity.findViewById(android.R.id.content);
            if (content == null || content.getChildCount() == 0) {
                return;
            }
            final View root = content.getChildAt(0);
            applyAppearance(activity);
            if (FITTED.containsKey(root)) {
                return;
            }
            if (hasFitSystemWindows(root)) {
                return;
            }
            FITTED.put(root, Boolean.TRUE);
            ORIGINAL_TOP.put(root, root.getPaddingTop());
            ViewCompat.setOnApplyWindowInsetsListener(root,
                    new androidx.core.view.OnApplyWindowInsetsListener() {
                        @Override
                        public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
                            int top = insets.getInsets(
                                    WindowInsetsCompat.Type.statusBars()
                                            | WindowInsetsCompat.Type.displayCutout()).top;
                            Integer original = ORIGINAL_TOP.get(view);
                            int base = original == null ? 0 : original;
                            if (view.getPaddingTop() != base + top) {
                                view.setPadding(view.getPaddingLeft(), base + top,
                                        view.getPaddingRight(), view.getPaddingBottom());
                            }
                            return insets;
                        }
                    });
            applyAppearance(activity);
            ViewCompat.requestApplyInsets(root);
        } catch (Throwable ignored) {
        }
    }

    private static void applyAppearance(Activity activity) {
        try {
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                    activity.getWindow(), activity.getWindow().getDecorView());
            controller.setAppearanceLightStatusBars(!WamSettings.isNightNow(activity));
        } catch (Throwable ignored) {
        }
    }

    private static boolean hasFitSystemWindows(View view) {
        if (view == null) {
            return false;
        }
        if (view.getFitsSystemWindows()) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasFitSystemWindows(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle bundle) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
            fit(activity);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            fit(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
