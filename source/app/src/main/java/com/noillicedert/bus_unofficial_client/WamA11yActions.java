package com.noillicedert.bus_unofficial_client;

import android.view.View;
import androidx.appcompat.widget.Toolbar;

import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityViewCommand;

import java.util.HashSet;
import java.util.WeakHashMap;

/**
 * Дополнительные действия TalkBack для строк списков.
 *
 * Позволяют добавить остановку в избранное из меню действий, не разыскивая
 * маленькую звёздочку свайпами.
 */
public final class WamA11yActions {

    /** Какие дополнительные действия сейчас заданы у каждой строки. */
    private static final WeakHashMap<View, HashSet<Integer>> ACTIONS = new WeakHashMap<>();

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
        HashSet<Integer> ids = ACTIONS.get(row);
        if (ids == null) {
            ids = new HashSet<>();
            ACTIONS.put(row, ids);
        }
        ids.add(actionId);
        installActionsHint(row);
    }

    public static void clearAction(View row, int actionId) {
        if (row != null) {
            ViewCompat.removeAccessibilityAction(row, actionId);
            HashSet<Integer> ids = ACTIONS.get(row);
            if (ids != null) {
                ids.remove(actionId);
                if (ids.isEmpty()) {
                    ACTIONS.remove(row);
                    row.setTag(R.id.wam_actions_hint_installed, null);
                    ViewCompat.setAccessibilityDelegate(row, new AccessibilityDelegateCompat());
                }
            }
        }
    }

    /**
     * Добавляет подсказку «Доступны действия» к узлу строки, у которой есть
     * дополнительные действия TalkBack. Само описание и действия при этом не
     * меняются: AndroidX добавит список действий из тега после этого delegate.
     */
    private static void installActionsHint(View row) {
        if (Boolean.TRUE.equals(row.getTag(R.id.wam_actions_hint_installed))) {
            return;
        }
        row.setTag(R.id.wam_actions_hint_installed, Boolean.TRUE);
        ViewCompat.setAccessibilityDelegate(row, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host,
                                                          AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                // TalkBack приклеивает hintText к описанию строки без паузы.
                // Запятая в начале даёт короткую паузу перед «Доступны действия».
                info.setHintText(", Доступны действия");
            }
        });
    }
}
