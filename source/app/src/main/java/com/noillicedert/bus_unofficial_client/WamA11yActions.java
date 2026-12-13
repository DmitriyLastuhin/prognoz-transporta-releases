package com.noillicedert.bus_unofficial_client;

import android.view.View;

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
