package com.noillicedert.bus_unofficial_client;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.material.navigation.NavigationView;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

public final class WamNavA11y {
    private WamNavA11y() {
    }

    public static void apply(final NavigationView navigationView) {
        if (navigationView == null) {
            return;
        }
        navigationView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    int labelId = navigationView.getResources().getIdentifier(
                            "design_menu_item_text", "id",
                            navigationView.getContext().getPackageName());
                    if (labelId != 0) {
                        applyRows(navigationView, labelId);
                    }
                    attachListListeners(navigationView);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void attachListListeners(final NavigationView navigationView) {
        RecyclerView recycler = findRecycler(navigationView);
        if (recycler == null || recycler.getTag(R.id.navigation_view) != null) {
            return;
        }
        recycler.setTag(R.id.navigation_view, Boolean.TRUE);
        recycler.addOnChildAttachStateChangeListener(
                new RecyclerView.OnChildAttachStateChangeListener() {
                    @Override
                    public void onChildViewAttachedToWindow(View view) {
                        applyNow(navigationView);
                    }

                    @Override
                    public void onChildViewDetachedFromWindow(View view) {
                    }
                });
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                applyNow(navigationView);
            }
        });
    }

    private static RecyclerView findRecycler(View view) {
        if (view instanceof RecyclerView) {
            return (RecyclerView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                RecyclerView recycler = findRecycler(group.getChildAt(i));
                if (recycler != null) {
                    return recycler;
                }
            }
        }
        return null;
    }

    private static void applyNow(NavigationView navigationView) {
        try {
            int labelId = navigationView.getResources().getIdentifier(
                    "design_menu_item_text", "id",
                    navigationView.getContext().getPackageName());
            if (labelId != 0) {
                applyRows(navigationView, labelId);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyRows(View view, int labelId) {
        if (view == null) {
            return;
        }
        if (view.getId() == labelId && view instanceof TextView) {
            TextView label = (TextView) view;
            View row = label.getParent() instanceof View ? (View) label.getParent() : null;
            if (row != null) {
                CharSequence titleValue = label.getText();
                String title = titleValue == null ? "" : titleValue.toString();
                boolean lowVision = title.startsWith("Режим для слабовидящих");
                boolean guest = title.startsWith("Гостевой город")
                        || title.startsWith("Вернуться в ");
                boolean switchItem = lowVision || guest;
                row.setContentDescription(title);
                applyToRow(row, lowVision, guest, switchItem);
                label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                if (switchItem && WamLowVision.isEnabled(row.getContext())) {
                    label.setSingleLine(false);
                    label.setMaxLines(2);
                    label.setMinLines(2);
                }
                applyToLabel(label, lowVision, guest, switchItem);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRows(group.getChildAt(i), labelId);
            }
        }
    }

    private static boolean isSwitchChecked(View host, boolean lowVision, boolean guest) {
        try {
            if (lowVision) {
                return WamLowVision.isEnabled(host.getContext());
            }
            if (guest) {
                String guestId = GuestCityPrefs.getGuest(host.getContext());
                return guestId.length() > 0
                        && guestId.equals(GlobalDatabaseHelper.getCurrentCityId(host.getContext()));
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void applyToRow(View row, final boolean lowVision,
                                   final boolean guest, final boolean switchItem) {
        ViewCompat.setAccessibilityDelegate(row, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (switchItem) {
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(isSwitchChecked(host, lowVision, guest));
                    info.setRoleDescription("Переключатель");
                } else {
                    info.setClassName("android.widget.Button");
                    info.setCheckable(false);
                    info.setChecked(false);
                    info.setRoleDescription("Пункт меню");
                }
            }
        });
    }

    private static void applyToLabel(TextView label, final boolean lowVision,
                                     final boolean guest, final boolean switchItem) {
        ViewCompat.setAccessibilityDelegate(label, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (switchItem) {
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(isSwitchChecked(host, lowVision, guest));
                } else {
                    info.setClassName("android.widget.TextView");
                    info.setCheckable(false);
                    info.setChecked(false);
                }
            }
        });
    }
}
