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
 * Дополнительно снизу добавляется отступ системной навигационной панели,
 * чтобы последние пункты списков и нижние панели не уходили под кнопки
 * «назад / домой / обзор».
 */
public final class WamInsets {

    private static final Map<View, Integer> ORIGINAL_TOP = new WeakHashMap<>();
    private static final Map<View, Integer> ORIGINAL_BOTTOM = new WeakHashMap<>();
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
            ORIGINAL_BOTTOM.put(root, root.getPaddingBottom());
            ViewCompat.setOnApplyWindowInsetsListener(root,
                    new androidx.core.view.OnApplyWindowInsetsListener() {
                        @Override
                        public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
                            int top = insets.getInsets(
                                    WindowInsetsCompat.Type.statusBars()
                                            | WindowInsetsCompat.Type.displayCutout()).top;
                            int bottom = insets.getInsets(
                                    WindowInsetsCompat.Type.navigationBars()
                                            | WindowInsetsCompat.Type.displayCutout()).bottom;
                            Integer originalTop = ORIGINAL_TOP.get(view);
                            Integer originalBottom = ORIGINAL_BOTTOM.get(view);
                            int baseTop = originalTop == null ? 0 : originalTop;
                            int baseBottom = originalBottom == null ? 0 : originalBottom;
                            int wantedTop = baseTop + top;
                            int wantedBottom = baseBottom + bottom;
                            if (view.getPaddingTop() != wantedTop
                                    || view.getPaddingBottom() != wantedBottom) {
                                view.setPadding(view.getPaddingLeft(), wantedTop,
                                        view.getPaddingRight(), wantedBottom);
                            }
                            return insets;
                        }
                    });
            applyAppearance(activity);
            ViewCompat.requestApplyInsets(root);
        } catch (Throwable ignored) {
        }
    }

    /** Добавляет нижний системный отступ конкретному view (например, bottom sheet). */
    public static void padBottom(final View view) {
        if (view == null || Build.VERSION.SDK_INT < 35) {
            return;
        }
        try {
            final int baseBottom = view.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(view,
                    new androidx.core.view.OnApplyWindowInsetsListener() {
                        @Override
                        public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                            int bottom = insets.getInsets(
                                    WindowInsetsCompat.Type.navigationBars()
                                            | WindowInsetsCompat.Type.displayCutout()).bottom;
                            int wanted = baseBottom + bottom;
                            if (v.getPaddingBottom() != wanted) {
                                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(),
                                        v.getPaddingRight(), wanted);
                            }
                            return insets;
                        }
                    });
            ViewCompat.requestApplyInsets(view);
            ViewCompat.postOnAnimation(view, new Runnable() {
                @Override
                public void run() {
                    try {
                        WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(view);
                        if (insets == null) {
                            return;
                        }
                        int bottom = insets.getInsets(
                                WindowInsetsCompat.Type.navigationBars()
                                        | WindowInsetsCompat.Type.displayCutout()).bottom;
                        int wanted = baseBottom + bottom;
                        if (view.getPaddingBottom() != wanted) {
                            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(),
                                    view.getPaddingRight(), wanted);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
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
