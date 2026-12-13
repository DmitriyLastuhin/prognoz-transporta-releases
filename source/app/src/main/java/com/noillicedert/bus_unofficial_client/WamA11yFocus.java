package com.noillicedert.bus_unofficial_client;

import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * Удерживает фокус TalkBack на том же элементе при обновлении списка.
 *
 * Запоминается не только строка (по стабильному id), но и конкретный элемент
 * внутри неё — например, кнопка «Добавить в избранное» или «Показать все рейсы».
 * Иначе после автообновления фокус с кнопки перескакивал на саму остановку.
 */
public final class WamA11yFocus {

    private WamA11yFocus() {
    }

    /** Где был фокус: строка и конкретный дочерний элемент. */
    public static final class Focus {
        final long itemId;
        final int viewId;
        final String contentDescription;
        final String className;

        Focus(long itemId, int viewId, String contentDescription, String className) {
            this.itemId = itemId;
            this.viewId = viewId;
            this.contentDescription = contentDescription;
            this.className = className;
        }
    }

    /** Запомнить текущий фокус TalkBack внутри списка. */
    public static Focus capture(RecyclerView recyclerView) {
        if (recyclerView == null) {
            return null;
        }
        View focused = findAccessibilityFocused(recyclerView);
        if (focused == null) {
            return null;
        }
        View row = rowOf(recyclerView, focused);
        if (row == null) {
            return null;
        }
        RecyclerView.ViewHolder holder = recyclerView.getChildViewHolder(row);
        if (holder == null) {
            return null;
        }
        Focus focus = new Focus(holder.getItemId(), focused.getId(),
                descriptionOf(focused), focused.getClass().getName());
        return focus;
    }

    /** Вернуть фокус на тот же элемент, если он потерялся. */
    public static void restore(final RecyclerView recyclerView, final Focus focus) {
        if (recyclerView == null || focus == null) {
            return;
        }
        recyclerView.post(new Runnable() {
            @Override
            public void run() {
                if (recyclerView.getAdapter() == null) {
                    return;
                }
                if (matches(capture(recyclerView), focus)) {
                    return;
                }
                final int position = findPosition(recyclerView, focus.itemId);
                if (position < 0) {
                    return;
                }
                recyclerView.scrollToPosition(position);
                recyclerView.post(new Runnable() {
                    @Override
                    public void run() {
                        View row = findView(recyclerView, position);
                        if (row == null) {
                            return;
                        }
                        View target = findTarget(row, focus);
                        if (target == null) {
                            target = row;
                        }
                        try {
                            target.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        });
    }

    private static boolean matches(Focus first, Focus second) {
        if (first == null || second == null) {
            return false;
        }
        if (first.itemId != second.itemId
                || first.viewId != second.viewId
                || !first.className.equals(second.className)) {
            return false;
        }
        if (first.viewId != View.NO_ID) {
            return true;
        }
        return first.contentDescription.isEmpty()
                || first.contentDescription.equals(second.contentDescription);
    }

    private static View findTarget(View row, Focus focus) {
        if (focus.viewId != View.NO_ID) {
            View byId = row.findViewById(focus.viewId);
            if (byId != null) {
                return byId;
            }
        }
        ArrayList<View> all = new ArrayList<>();
        collect(row, all);
        for (int i = 0; i < all.size(); i++) {
            View view = all.get(i);
            if (!focus.className.equals(view.getClass().getName())) {
                continue;
            }
            if (focus.contentDescription.isEmpty()
                    || focus.contentDescription.equals(descriptionOf(view))) {
                return view;
            }
        }
        return null;
    }

    private static void collect(View view, ArrayList<View> out) {
        if (view == null) {
            return;
        }
        out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), out);
            }
        }
    }

    private static String descriptionOf(View view) {
        if (view == null) {
            return "";
        }
        CharSequence description = view.getContentDescription();
        return description == null ? "" : description.toString();
    }

    private static View findAccessibilityFocused(View view) {
        if (view == null) {
            return null;
        }
        if (view.isAccessibilityFocused()) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findAccessibilityFocused(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View rowOf(RecyclerView recyclerView, View focused) {
        View current = focused;
        while (current != null && current.getParent() instanceof View) {
            View parent = (View) current.getParent();
            if (parent == recyclerView) {
                return current;
            }
            current = parent;
        }
        return null;
    }

    private static int findPosition(RecyclerView recyclerView, long itemId) {
        RecyclerView.Adapter adapter = recyclerView.getAdapter();
        if (adapter == null) {
            return -1;
        }
        for (int i = 0; i < adapter.getItemCount(); i++) {
            if (adapter.getItemId(i) == itemId) {
                return i;
            }
        }
        return -1;
    }

    private static View findView(RecyclerView recyclerView, int position) {
        RecyclerView.LayoutManager manager = recyclerView.getLayoutManager();
        if (manager instanceof LinearLayoutManager) {
            return ((LinearLayoutManager) manager).findViewByPosition(position);
        }
        for (int i = 0; i < recyclerView.getChildCount(); i++) {
            View child = recyclerView.getChildAt(i);
            RecyclerView.ViewHolder holder = recyclerView.getChildViewHolder(child);
            if (holder != null && holder.getAdapterPosition() == position) {
                return child;
            }
        }
        return null;
    }
}
