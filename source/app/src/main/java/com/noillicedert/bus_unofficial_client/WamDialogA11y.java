package com.noillicedert.bus_unofficial_client;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.widget.Button;

/**
 * Делает кнопки обычных (не AppCompat) диалогов видимыми в режиме
 * слабовидящих: на тёмном фоне — белые, на светлом — чёрные.
 */
public final class WamDialogA11y {
    private WamDialogA11y() {
    }

    public static void styleButton(Button button, Context context) {
        if (button == null || context == null || !WamLowVision.isEnabled(context)) {
            return;
        }
        try {
            button.setTextColor(WamLowVision.isDark(context) ? Color.WHITE : Color.BLACK);
            button.setAllCaps(false);
        } catch (Throwable ignored) {
        }
    }

    public static void styleButtons(AlertDialog dialog, Context context) {
        if (dialog == null || context == null || !WamLowVision.isEnabled(context)) {
            return;
        }
        int color = WamLowVision.isDark(context) ? Color.WHITE : Color.BLACK;
        int[] ids = {
                DialogInterface.BUTTON_POSITIVE,
                DialogInterface.BUTTON_NEGATIVE,
                DialogInterface.BUTTON_NEUTRAL
        };
        for (int id : ids) {
            try {
                Button button = dialog.getButton(id);
                if (button != null) {
                    button.setTextColor(color);
                    button.setAllCaps(false);
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
