package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import java.lang.ref.WeakReference;
/* loaded from: classes.dex */
public final class WamA11y {
    private static Application sApp;

    /* loaded from: classes.dex */
    static class Callbacks implements Application.ActivityLifecycleCallbacks {
        Callbacks() {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityCreated(Activity activity, Bundle bundle) {
            WamA11y.fixActivity(activity);
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityDestroyed(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityPaused(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityResumed(Activity activity) {
            WamA11y.fixActivity(activity);
            WamCityWiring.fix(activity);
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStarted(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStopped(Activity activity) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static class Layout implements ViewTreeObserver.OnGlobalLayoutListener {
        private int passes = 0;
        private final WeakReference<View> ref;

        Layout(View view) {
            this.ref = new WeakReference<>(view);
        }

        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public void onGlobalLayout() {
            View view = this.ref.get();
            if (view != null) {
                WamA11y.fix(view);
                int i = this.passes + 1;
                this.passes = i;
                if (i >= 3) {
                    view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            }
        }
    }

    private WamA11y() {
    }

    static void fix(View view) {
        if (view != null) {
            try {
                walk(view, 0);
            } catch (Throwable th) {
            }
        }
    }

    static void fixActivity(Activity activity) {
        View decorView;
        try {
            Window window = activity.getWindow();
            if (window == null || (decorView = window.getDecorView()) == null) {
                return;
            }
            fixToolbars(decorView);
            fix(decorView);
            WamA11yScreens.fixActivity(activity);
            decorView.getViewTreeObserver().addOnGlobalLayoutListener(new Layout(decorView));
        } catch (Throwable th) {
        }
    }

    private static void fixToolbars(View view) {
        if (view == null) {
            return;
        }
        try {
            if (view instanceof Toolbar) {
                Toolbar toolbar = (Toolbar) view;
                toolbar.setTitleTextAppearance(view.getContext(), R.style.WamToolbarTitle);
                toolbar.setSubtitleTextAppearance(view.getContext(), R.style.WamToolbarSubtitle);
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    fixToolbars(group.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static String hintFor(int i) {
        if (i == R.id.text_new_description) {
            return "Описание остановки";
        }
        if (i == R.id.text_new_name || i == R.id.editText2) {
            return "Название остановки";
        }
        return null;
    }

    public static void install(Application application) {
        try {
            if (sApp == null) {
                sApp = application;
                application.registerActivityLifecycleCallbacks(new Callbacks());
            }
        } catch (Throwable th) {
        }
    }

    private static String labelFor(int i) {
        if (i == R.id.fab_location) {
            return "Моё местоположение";
        }
        if (i == R.id.fab_zoom_in) {
            return "Приблизить карту";
        }
        if (i == R.id.fab_zoom_out) {
            return "Отдалить карту";
        }
        if (i == R.id.fh_fab_zoom_in) {
            return "Приблизить карту";
        }
        if (i == R.id.fh_fab_zoom_out) {
            return "Отдалить карту";
        }
        if (i == R.id.imageButton) {
            return "Показать прогноз";
        }
        if (i == R.id.progressBar) {
            return "Загрузка";
        }
        return null;
    }

    private static void walk(View view, int i) {
        if (view == null || i > 64) {
            return;
        }
        int id = view.getId();
        String hintFor = hintFor(id);
        if (hintFor != null && (view instanceof TextView)) {
            TextView textView = (TextView) view;
            if (textView.getHint() == null) {
                textView.setHint(hintFor);
            }
        }
        String labelFor = labelFor(id);
        if (labelFor != null && view.getContentDescription() == null) {
            view.setContentDescription(labelFor);
        }
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            try {
                if (WamLowVision.isEnabled(view.getContext())) {
                    textView.setAllCaps(false);
                    if (textView.getLineSpacingMultiplier() < 1.3f) {
                        textView.setLineSpacing(0.0f, 1.3f);
                    }
                    if (id == android.R.id.title && textView.getMaxLines() == 1) {
                        textView.setSingleLine(false);
                        textView.setMaxLines(3);
                        textView.setEllipsize(null);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (view instanceof Toolbar) {
            Toolbar toolbar = (Toolbar) view;
            if (toolbar.getNavigationContentDescription() == null && toolbar.getNavigationIcon() != null) {
                toolbar.setNavigationContentDescription("Назад");
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                walk(viewGroup.getChildAt(i2), i + 1);
            }
        }
    }
}
