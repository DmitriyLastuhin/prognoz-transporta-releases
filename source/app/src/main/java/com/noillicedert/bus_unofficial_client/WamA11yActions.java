package com.noillicedert.bus_unofficial_client;

import android.view.View;
import androidx.appcompat.widget.Toolbar;

import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityViewCommand;

/**
 * Дополнительные действия TalkBack для строк списков.
 *
 * Позволяют добавить остановку в избранное из меню действий, не разыскивая
 * маленькую звёздочку свайпами.
 */
public final class WamA11yActions {

    private WamA11yActions() {
    }

    public static void setFavoriteAction(View row, View favoriteIcon, String label) {
        if (row == null || favoriteIcon == null) {
            return;
        }
        setAction(row, R.id.action_toggle_favorite, label, new Runnable() {
            @Override
            public void run() {
                favoriteIcon.performClick();
            }
        });
    }

    /**
     * TalkBack читает и contentDescription, и tooltip. У ActionMenuItemView
     * подсказка по умолчанию равна title, поэтому название действия звучит
     * дважды. Убираем tooltip из accessibility-узла, оставляя видимую подсказку.
     */
    public static void hideTooltipFromTalkBack(View view) {
        if (view == null) {
            return;
        }
        try {
            if (view.getTooltipText() == null) {
                return;
            }
            ViewCompat.setAccessibilityDelegate(view, new AccessibilityDelegateCompat() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host,
                                                              AccessibilityNodeInfoCompat info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setTooltipText(null);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /**
     * Убирает у кнопок панели инструментов видимую подсказку, которую TalkBack
     * дополнительно читал после content description. Вызывать после обновления
     * content description пунктов меню и после того, как ActionMenuView создал
     * свои дочерние кнопки.
     */
    public static void clearActionTooltips(final Toolbar toolbar, final int... ids) {
        if (toolbar == null) {
            return;
        }
        toolbar.post(new Runnable() {
            @Override
            public void run() {
                for (int id : ids) {
                    View action = toolbar.findViewById(id);
                    if (action != null) {
                        action.setTooltipText(null);
                    }
                }
            }
        });
    }

    /** Добавляет или заменяет произвольное действие в меню действий TalkBack. */
    public static void setAction(View row, int actionId, String label, final Runnable action) {
        if (row == null || action == null) {
            return;
        }
        AccessibilityNodeInfoCompat.AccessibilityActionCompat accessibilityAction =
                new AccessibilityNodeInfoCompat.AccessibilityActionCompat(actionId, label);
        ViewCompat.replaceAccessibilityAction(row, accessibilityAction, label,
                new AccessibilityViewCommand() {
                    @Override
                    public boolean perform(View view, AccessibilityViewCommand.CommandArguments arguments) {
                        action.run();
                        return true;
                    }
                });
    }

    public static void clearAction(View row, int actionId) {
        if (row != null) {
            ViewCompat.removeAccessibilityAction(row, actionId);
        }
    }
}
