package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
/* loaded from: classes.dex */
/**
 * Режим для слабовидящих: высокий контраст, крупный шрифт и увеличенные
 * элементы управления. По умолчанию выключен.
 */
public final class WamLowVision {
    public static final String KEY_ENABLED = "wam_low_vision";
    public static final String KEY_THEME = "wam_low_vision_theme";
    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    public static final int BLACK = Color.BLACK;
    public static final int WHITE = Color.WHITE;
    public static final int HIGH_CONTRAST_ACCENT = Color.parseColor("#FFFFE600");

    /** Минимальное увеличение текста в этом режиме относительно обычного. */
    private static final float MIN_FONT_SCALE = 1.4f;
    /** Верхняя граница, чтобы интерфейс не разваливался при крупном системном шрифте. */
    private static final float MAX_FONT_SCALE = 2.0f;
    /** Если системный шрифт уже увеличен, добавляем ещё немного. */
    private static final float SYSTEM_FONT_GROWTH = 1.15f;

    private WamLowVision() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return prefs(context).getBoolean(KEY_ENABLED, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) {
            return;
        }
        try {
            prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    public static String themeMode(Context context) {
        if (context == null) {
            return THEME_SYSTEM;
        }
        try {
            String value = prefs(context).getString(KEY_THEME, THEME_SYSTEM);
            if (THEME_LIGHT.equals(value) || THEME_DARK.equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        return THEME_SYSTEM;
    }

    public static void setThemeMode(Context context, String mode) {
        if (context == null) {
            return;
        }
        if (!THEME_LIGHT.equals(mode) && !THEME_DARK.equals(mode)) {
            mode = THEME_SYSTEM;
        }
        try {
            prefs(context).edit().putString(KEY_THEME, mode).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isDark(Context context) {
        if (context == null) {
            return false;
        }
        String mode = themeMode(context);
        if (THEME_DARK.equals(mode)) {
            return true;
        }
        if (THEME_LIGHT.equals(mode)) {
            return false;
        }
        return isSystemDark(context);
    }

    private static boolean isSystemDark(Context context) {
        try {
            return (context.getResources().getConfiguration().uiMode & 48) == 32;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Увеличивает системный масштаб шрифта для экранов приложения.
     * Вызывается из attachBaseContext() базовой Activity.
     */
    public static Context wrap(Context base) {
        if (base == null || !isEnabled(base)) {
            return base;
        }
        try {
            Configuration config = new Configuration(base.getResources().getConfiguration());
            float scale = config.fontScale * SYSTEM_FONT_GROWTH;
            if (scale < MIN_FONT_SCALE) {
                scale = MIN_FONT_SCALE;
            }
            if (scale > MAX_FONT_SCALE) {
                scale = MAX_FONT_SCALE;
            }
            config.fontScale = scale;
            return base.createConfigurationContext(config);
        } catch (Throwable ignored) {
            return base;
        }
    }

    /** Применяет высококонтрастную тему. Вызывается до AppCompatActivity.onCreate(). */
    public static void applyTheme(Activity activity) {
        if (activity == null || !isEnabled(activity)) {
            return;
        }
        try {
            activity.setTheme(isDark(activity) ? R.style.LowVisionDarkTheme : R.style.LowVisionLightTheme);
        } catch (Throwable ignored) {
        }
    }

    /** Настраивает кнопку быстрого включения на главном экране. */
    public static void bindToggle(final Activity activity, final Button button) {
        if (activity == null || button == null) {
            return;
        }
        syncToggle(button, isEnabled(activity));
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean next = !isEnabled(activity);
                setEnabled(activity, next);
                activity.recreate();
            }
        });
    }

    public static void syncToggle(Button button, boolean enabled) {
        if (button == null) {
            return;
        }
        button.setAllCaps(false);
        if (enabled) {
            button.setText("Режим для слабовидящих: включён. Выключить");
            button.setContentDescription("Режим для слабовидящих включён. Нажмите, чтобы выключить.");
        } else {
            button.setText("Режим для слабовидящих: включить");
            button.setContentDescription("Режим для слабовидящих выключен. Нажмите, чтобы включить высокий контраст и крупный шрифт.");
        }
    }

    /** Делает кнопки, создаваемые кодом поверх карты, контрастными и крупными. */
    public static void styleOverlayButton(Button button) {
        if (button == null) {
            return;
        }
        if (!isEnabled(button.getContext())) {
            return;
        }
        int dp2 = dp(button.getContext(), 2);
        GradientDrawable background = new GradientDrawable();
        background.setColor(HIGH_CONTRAST_ACCENT);
        background.setStroke(dp2, BLACK);
        background.setCornerRadius(dp(button.getContext(), 6));
        button.setTextColor(BLACK);
        button.setBackground(background);
        button.setMinHeight(dp(button.getContext(), 64));
        button.setMinimumHeight(dp(button.getContext(), 64));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.0f);
        button.setPadding(dp(button.getContext(), 16), dp(button.getContext(), 10),
                dp(button.getContext(), 16), dp(button.getContext(), 10));
    }

    /** Контрастный номер маршрута на светлом фоне в списке маршрутов. */
    public static void styleRouteBadge(TextView view) {
        if (view == null || !isEnabled(view.getContext())) {
            return;
        }
        GradientDrawable background = new GradientDrawable();
        background.setColor(HIGH_CONTRAST_ACCENT);
        background.setStroke(dp(view.getContext(), 2), BLACK);
        background.setCornerRadius(dp(view.getContext(), 8));
        view.setTextColor(BLACK);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        if (android.os.Build.VERSION.SDK_INT >= 16) {
            view.setBackground(background);
        } else {
            view.setBackgroundDrawable(background);
        }
    }

    public static int accentColor(Context context) {
        return HIGH_CONTRAST_ACCENT;
    }

    public static int accentTextColor(Context context) {
        return BLACK;
    }

    /**
     * Цвет заполненной звезды избранного в строках списков. На светлом фоне
     * (в том числе в светлой теме режима слабовидящих) оранжевая звезда даёт
     * контраст 1,63:1; используем чёрную. На тёмном фоне остаётся прежний цвет.
     */
    public static int listFavoriteColor(Context context) {
        return WamSettings.isNightNow(context) ? R.color.favorite : R.color.lv_ink;
    }

    /** Высококонтрастная светло-серая карта: подписи и дороги без бледных оттенков. */
    public static ColorFilter highContrastMapFilter() {
        try {
            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(0.0f);
            ColorMatrix contrast = new ColorMatrix(new float[]{
                    1.55f, 0.0f, 0.0f, 0.0f, -70.0f,
                    0.0f, 1.55f, 0.0f, 0.0f, -70.0f,
                    0.0f, 0.0f, 1.55f, 0.0f, -70.0f,
                    0.0f, 0.0f, 0.0f, 1.0f, 0.0f
            });
            matrix.postConcat(contrast);
            return new ColorMatrixColorFilter(matrix);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** В режиме слабовидящих делает меню шире и разрешает перенос подписей. */
    public static void fitNavigationView(final Activity activity, final View navigationView) {
        if (activity == null || navigationView == null || !isEnabled(activity)) {
            return;
        }
        try {
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int width = Math.min(dp(activity, 360), screenWidth - dp(activity, 16));
            ViewGroup.LayoutParams params = navigationView.getLayoutParams();
            if (params != null) {
                params.width = width;
                navigationView.setLayoutParams(params);
            }
            final int menuTextId = navigationView.getResources().getIdentifier(
                    "design_menu_item_text", "id", navigationView.getContext().getPackageName());
            navigationView.post(new Runnable() {
                @Override
                public void run() {
                    allowMenuTextWrap(navigationView, menuTextId);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void allowMenuTextWrap(View view, int menuTextId) {
        if (view == null) {
            return;
        }
        if (view instanceof TextView) {
            if (menuTextId != 0 && view.getId() == menuTextId) {
                TextView textView = (TextView) view;
                textView.setSingleLine(false);
                textView.setMaxLines(2);
                textView.setEllipsize(null);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                allowMenuTextWrap(group.getChildAt(i), menuTextId);
            }
        }
    }

    public static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
