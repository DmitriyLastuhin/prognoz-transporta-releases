package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

/**
 * Автоматически подгоняет экран приложения под размер устройства.
 *
 * На планшетах и развёрнутых складных устройствах ширина содержимого
 * ограничивается, а по бокам появляются поля — интерфейс не растягивается на
 * всю ширину. На телефоне поля нулевые, вид не меняется.
 *
 * Реализовано через поля (margins) у корневого view экрана, а не через
 * дополнительный контейнер: так не ломается разметка нижних вкладок и
 * навигационного ящика, которые приложение добавляет поверх content view.
 */
public final class WamScreenFit {

    private static final String TAG = "WamScreenFit";
    private static final String TAG_ATTACHED = "wam_screen_fit";

    private WamScreenFit() {
    }

    public static void install(Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable ignored) {
        }
    }

    private static void fit(final Activity activity) {
        if (activity == null) {
            return;
        }
        String name = activity.getClass().getName();
        if (name == null || !name.startsWith("com.noillicedert.")) {
            return;
        }
        // Полноэкранные карты должны оставаться на всю ширину.
        if (name.endsWith(".MapActivity") || name.endsWith(".TransportMapLocationActivity")) {
            return;
        }
        try {
            final ViewGroup content = (ViewGroup) activity.findViewById(android.R.id.content);
            if (content == null) {
                return;
            }
            applySideMargins(activity, content);
            if (TAG_ATTACHED.equals(content.getTag())) {
                return;
            }
            content.setTag(TAG_ATTACHED);
            content.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    applySideMargins(activity, content);
                }
            });
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось подогнать " + name, error);
        }
    }

    private static void applySideMargins(Activity activity, ViewGroup content) {
        int width = content.getWidth();
        if (width <= 0 || content.getChildCount() == 0) {
            return;
        }
        int side = 0;
        try {
            int maxWidth = activity.getResources()
                    .getDimensionPixelSize(R.dimen.wam_content_max_width);
            boolean large = activity.getResources().getConfiguration().smallestScreenWidthDp >= 600;
            if (large && maxWidth > 0 && width > maxWidth) {
                side = (width - maxWidth) / 2;
            }
        } catch (Throwable ignored) {
        }
        View child = content.getChildAt(0);
        ViewGroup.LayoutParams params = child.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        if (margins.leftMargin == side && margins.rightMargin == side) {
            return;
        }
        margins.leftMargin = side;
        margins.rightMargin = side;
        child.setLayoutParams(margins);
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle bundle) {
            // content view ещё пуст — подгоняем на started/resumed.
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
