package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
/* loaded from: classes.dex */
public final class WamTabs {
    private static final String EXTRA_TAB = "wam_tab";
    public static final int TAB_FAVORITES = 1;
    public static final int TAB_NEAREST = 2;
    private static final String TAG_BAR = "wam_tabs_bar";
    private static final String TAG_INDICATOR = "wam_tabs_indicator";
    private static boolean sInstalled = false;
    private static final WeakHashMap<Activity, Boolean> sDrawerOpen = new WeakHashMap<>();
    private static Method sShowFragment = null;

    private WamTabs() {
    }

    public static void install(Application application) {
        if (application == null || sInstalled) {
            return;
        }
        sInstalled = true;
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() { // from class: com.noillicedert.bus_unofficial_client.WamTabs.1
                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityCreated(Activity activity, Bundle bundle) {
                    WamTabs.inject(activity);
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityStarted(Activity activity) {
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityResumed(Activity activity) {
                    WamTabs.inject(activity);
                    WamTabs.sync(activity);
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityPaused(Activity activity) {
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityStopped(Activity activity) {
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
                }

                @Override // android.app.Application.ActivityLifecycleCallbacks
                public void onActivityDestroyed(Activity activity) {
                }
            });
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void inject(Activity activity) {
        // Нижние вкладки показываем только на главном экране: на остальных они мешают.
        ViewGroup viewGroup;
        if (activity == null || activity.isFinishing() || !isHome(activity)) {
            return;
        }
        try {
            if ((viewGroup = (ViewGroup) activity.findViewById(16908290)) != null && viewGroup.getChildCount() != 0) {
                if (TAG_BAR.equals(viewGroup.getChildAt(0).getTag())) {
                    sync(activity);
                    return;
                }
                FrameLayout frameLayout = new FrameLayout(activity);
                while (viewGroup.getChildCount() > 0) {
                    View childAt = viewGroup.getChildAt(0);
                    viewGroup.removeViewAt(0);
                    frameLayout.addView(childAt);
                }
                LinearLayout linearLayout = new LinearLayout(activity);
                linearLayout.setOrientation(1);
                linearLayout.setTag(TAG_BAR);
                try {
                    linearLayout.setFitsSystemWindows(true);
                } catch (Throwable th) {
                }
                linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
                int barHeight = barHeight(activity);
                View bar = buildBar(activity);
                bar.setMinimumHeight(dp(activity, barHeight));
                linearLayout.addView(bar, new LinearLayout.LayoutParams(
                        -1, ViewGroup.LayoutParams.WRAP_CONTENT));
                viewGroup.addView(linearLayout, new LinearLayout.LayoutParams(-1, -1));
                sync(activity);
            }
        } catch (Throwable th2) {
        }
    }

    private static int barHeight(Activity activity) {
        if (WamLowVision.isEnabled(activity)) {
            float fontScale = activity.getResources().getConfiguration().fontScale;
            return (int) Math.ceil(44.0f + 42.0f * fontScale);
        }
        return 60;
    }

    private static View buildBar(Activity activity) {
        boolean lowVision = WamLowVision.isEnabled(activity);
        int height = barHeight(activity);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(lowVision ? WamLowVision.BLACK : color(activity, "primary", -6543440));
        linearLayout.setMinimumHeight(dp(activity, height));
        View view = new View(activity);
        view.setBackgroundColor(lowVision ? WamLowVision.WHITE : 855638016);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Math.max(1, dp(activity, 1))));
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setMinimumHeight(dp(activity, Math.max(48, height - 1)));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(
                -1, ViewGroup.LayoutParams.WRAP_CONTENT));
        View nearestTab = buildTab(activity, 2, "all_nearest_24dp", "nearest");
        View favoritesTab = buildTab(activity, 1, "all_starfilled_24dp", "favorites");
        int tabMinHeight = dp(activity, Math.max(48, height - 1));
        nearestTab.setMinimumHeight(tabMinHeight);
        favoritesTab.setMinimumHeight(tabMinHeight);
        linearLayout2.addView(nearestTab, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        linearLayout2.addView(favoritesTab, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        return linearLayout;
    }

    private static View buildTab(final Activity activity, final int i, String str, String str2) {
        String str3;
        if (i == 2) {
            str3 = "Ближайшие остановки";
        } else {
            str3 = "Избранные остановки";
        }
        String str4 = str(activity, str2, str3);
        String actionLabel = i == 2
                ? "Открыть ближайшие остановки"
                : "Открыть избранные остановки";
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setClickable(true);
        linearLayout.setFocusable(true);
        linearLayout.setTag(Integer.valueOf(i));
        linearLayout.setContentDescription(actionLabel);
        linearLayout.setPadding(0, dp(activity, 3), 0, dp(activity, 3));
        ImageView imageView = new ImageView(activity);
        int identifier = activity.getResources().getIdentifier(str, "drawable", activity.getPackageName());
        if (identifier != 0) {
            imageView.setImageResource(identifier);
        }
        boolean lowVision = WamLowVision.isEnabled(activity);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, lowVision ? 28 : 22), dp(activity, lowVision ? 28 : 22)));
        hideFromA11y(imageView);
        TextView textView = new TextView(activity);
        textView.setText(str4);
        textView.setTextSize(lowVision ? 14.0f : 11.0f);
        textView.setGravity(17);
        textView.setMaxLines(3);
        textView.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        hideFromA11y(textView);
        linearLayout.addView(imageView);
        linearLayout.addView(textView);
        View indicator = new View(activity);
        indicator.setTag(TAG_INDICATOR);
        indicator.setVisibility(View.INVISIBLE);
        linearLayout.addView(indicator, new LinearLayout.LayoutParams(-1, dp(activity, 2)));
        ViewCompat.setAccessibilityDelegate(linearLayout, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setRoleDescription("Вкладка");
            }
        });
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                WamTabs.select(activity, i);
            }
        });
        applyTabState(activity, linearLayout, i, false);
        return linearLayout;
    }

    private static void hideFromA11y(View view) {
        try {
            view.setImportantForAccessibility(2);
        } catch (Throwable th) {
        }
    }

    private static void applyTabState(Activity activity, View view, int i, boolean z) {
        try {
            view.setSelected(z);
            boolean lowVision = WamLowVision.isEnabled(activity);
            int color;
            if (lowVision) {
                view.setBackgroundColor(z ? WamLowVision.HIGH_CONTRAST_ACCENT : 0);
                color = z ? WamLowVision.BLACK : WamLowVision.WHITE;
            } else {
                color = z ? WamLowVision.WHITE : -419430401;
            }
            View indicator = view.findViewWithTag(TAG_INDICATOR);
            if (indicator != null) {
                indicator.setVisibility(z ? View.VISIBLE : View.INVISIBLE);
                indicator.setBackgroundColor(lowVision ? WamLowVision.BLACK : WamLowVision.WHITE);
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                    View childAt = viewGroup.getChildAt(i2);
                    if (childAt instanceof ImageView) {
                        ((ImageView) childAt).setColorFilter(color, PorterDuff.Mode.SRC_IN);
                    } else if (childAt instanceof TextView) {
                        ((TextView) childAt).setTextColor(color);
                        ((TextView) childAt).setTypeface(null,
                                z ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                    }
                }
            }
            // Подпись без слова «выбрана»: состояние TalkBack берёт из selected,
            // иначе на выбранной вкладке оно звучит дважды. «Открыть …» не
            // совпадает с заголовком экрана и не дублирует его для сканера.
            view.setContentDescription(i == 2
                    ? "Открыть ближайшие остановки"
                    : "Открыть избранные остановки");
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void select(Activity activity, int i) {
        try {
            if (isHome(activity)) {
                closeDrawer(activity);
                if (showFragment(activity, i)) {
                    syncIndex(activity, i);
                } else {
                    startHome(activity, i);
                }
            } else {
                startHome(activity, i);
            }
        } catch (Throwable th) {
            try {
                startHome(activity, i);
            } catch (Throwable th2) {
            }
        }
    }

    private static boolean showFragment(Activity activity, int i) {
        try {
            if (sShowFragment == null) {
                sShowFragment = activity.getClass().getDeclaredMethod("showFragment", Integer.TYPE, Boolean.TYPE);
                sShowFragment.setAccessible(true);
            }
            sShowFragment.invoke(activity, Integer.valueOf(i), Boolean.FALSE);
            return true;
        } catch (Throwable th) {
            sShowFragment = null;
            return false;
        }
    }

    private static void startHome(Activity activity, int i) {
        Intent intent = new Intent();
        intent.setClassName(activity, "com.noillicedert.bus_unofficial_client.activities.HomeActivity");
        intent.putExtra(EXTRA_TAB, i);
        intent.addFlags(603979776);
        activity.startActivity(intent);
    }

    public static void applyIntent(Activity activity) {
        if (activity == null || !isHome(activity)) {
            return;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent != null) {
                int intExtra = intent.getIntExtra(EXTRA_TAB, 0);
                if (intExtra != 2 && intExtra != 1) {
                    return;
                }
                intent.removeExtra(EXTRA_TAB);
                showFragment(activity, intExtra);
                sync(activity);
            }
        } catch (Throwable th) {
        }
    }

    public static void sync(Activity activity) {
        if (activity == null) {
            return;
        }
        syncIndex(activity, isHome(activity) ? currentSection(activity) : 0);
    }

    /** Скрывает нижние вкладки, пока открыто боковое меню. */
    public static void setDrawerOpen(Activity activity, boolean open) {
        if (activity == null) {
            return;
        }
        try {
            if (open) {
                sDrawerOpen.put(activity, Boolean.TRUE);
            } else {
                sDrawerOpen.remove(activity);
            }
            sync(activity);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isDrawerOpen(Activity activity) {
        try {
            return Boolean.TRUE.equals(sDrawerOpen.get(activity));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Проставляет состояние вкладок по известному номеру раздела (1 — избранное, 2 — ближайшие). */
    public static void syncIndex(Activity activity, int section) {
        if (activity == null) {
            return;
        }
        try {
            ViewGroup viewGroup = (ViewGroup) activity.findViewById(16908290);
            if (viewGroup != null && viewGroup.getChildCount() != 0) {
                View childAt = viewGroup.getChildAt(0);
                if (!TAG_BAR.equals(childAt.getTag())) {
                    return;
                }
                ViewGroup viewGroup2 = (ViewGroup) childAt;
                if (viewGroup2.getChildCount() < 2) {
                    return;
                }
                View childAt2 = viewGroup2.getChildAt(1);
                boolean tabsVisible = (section == 1 || section == 2) && !isDrawerOpen(activity);
                childAt2.setVisibility(tabsVisible ? View.VISIBLE : View.GONE);
                View tripBar = activity.findViewById(R.id.home_trip_bar);
                if (tripBar != null) {
                    tripBar.setVisibility(tabsVisible ? View.VISIBLE : View.GONE);
                }
                if (!(childAt2 instanceof ViewGroup)) {
                    return;
                }
                ViewGroup viewGroup3 = (ViewGroup) childAt2;
                if (viewGroup3.getChildCount() < 2) {
                    return;
                }
                View childAt3 = viewGroup3.getChildAt(1);
                if (!(childAt3 instanceof ViewGroup)) {
                    return;
                }
                ViewGroup viewGroup4 = (ViewGroup) childAt3;
                int currentSection = section;
                for (int i = 0; i < viewGroup4.getChildCount(); i++) {
                    View childAt4 = viewGroup4.getChildAt(i);
                    Object tag = childAt4.getTag();
                    if (tag instanceof Integer) {
                        int intValue = ((Integer) tag).intValue();
                        applyTabState(activity, childAt4, intValue, intValue == currentSection);
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static int currentSection(Activity activity) {
        try {
            Field sectionField = activity.getClass().getDeclaredField("currentSection");
            sectionField.setAccessible(true);
            int section = sectionField.getInt(activity);
            if (section >= 1 && section <= 4) {
                return section;
            }
        } catch (Throwable ignored) {
        }
        Object invoke = null;
        Object invoke2;
        try {
            invoke = activity.getClass().getMethod("getSupportFragmentManager", new Class[0]).invoke(activity, new Object[0]);
        } catch (Throwable th) {
        }
        if (invoke == null) {
            return 0;
        }
        try {
            Method method = Class.forName("androidx.fragment.app.FragmentManager").getMethod("findFragmentById", Integer.TYPE);
            int identifier = activity.getResources().getIdentifier("fragment_holder", "id", activity.getPackageName());
            if (identifier == 0 || (invoke2 = method.invoke(invoke, Integer.valueOf(identifier))) == null) {
                return 0;
            }
        } catch (Throwable th) {
            return 0;
        }
        String name = invoke2.getClass().getName();
        if (name.endsWith("NearestStopsFragment")) {
            return 2;
        }
        return name.endsWith("FavoriteStopsFragment") ? 1 : 0;
    }

    private static void closeDrawer(Activity activity) {
        try {
            Field declaredField = activity.getClass().getDeclaredField("mDrawer");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(activity);
            if (obj != null) {
                obj.getClass().getMethod("closeDrawers", new Class[0]).invoke(obj, new Object[0]);
            }
        } catch (Throwable th) {
        }
    }

    private static boolean isHome(Activity activity) {
        return activity.getClass().getName().endsWith("activities.HomeActivity");
    }

    private static int dp(Activity activity, int i) {
        try {
            return Math.round(i * activity.getResources().getDisplayMetrics().density);
        } catch (Throwable th) {
            return i;
        }
    }

    private static int color(Activity activity, String str, int i) {
        try {
            int identifier = activity.getResources().getIdentifier(str, "color", activity.getPackageName());
            if (identifier != 0) {
                return activity.getResources().getColor(identifier);
            }
        } catch (Throwable th) {
        }
        return i;
    }

    private static String str(Activity activity, String str, String str2) {
        try {
            int identifier = activity.getResources().getIdentifier(str, "string", activity.getPackageName());
            if (identifier != 0) {
                return activity.getString(identifier);
            }
        } catch (Throwable th) {
        }
        return str2;
    }
}
