package com.noillicedert.bus_unofficial_client;

import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.material.navigation.NavigationView;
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
                    if (navigationView.getMenu() == null) {
                        return;
                    }
                    int labelId = navigationView.getResources().getIdentifier(
                            "design_menu_item_text", "id",
                            navigationView.getContext().getPackageName());
                    for (int i = 0; i < navigationView.getMenu().size(); i++) {
                        MenuItem item = navigationView.getMenu().getItem(i);
                        if (item == null) {
                            continue;
                        }
                        boolean switchItem = item.getItemId() == R.id.nav_low_vision
                                || item.getItemId() == R.id.nav_guest_city;
                        if (!switchItem) {
                            item.setCheckable(false);
                            item.setChecked(false);
                        }
                        View row = navigationView.findViewById(item.getItemId());
                        if (row == null) {
                            continue;
                        }
                        row.setContentDescription(item.getTitle());
                        applyToRow(row, item, switchItem);
                        if (labelId != 0) {
                            View label = row.findViewById(labelId);
                            if (label instanceof TextView) {
                                label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                                if (switchItem && WamLowVision.isEnabled(navigationView.getContext())) {
                                    TextView textView = (TextView) label;
                                    textView.setSingleLine(false);
                                    textView.setMaxLines(2);
                                    textView.setMinLines(2);
                                }
                                applyToLabel((TextView) label, item, switchItem);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static boolean isSwitchChecked(View host, MenuItem item) {
        try {
            if (item.getItemId() == R.id.nav_low_vision) {
                return WamLowVision.isEnabled(host.getContext());
            }
            if (item.getItemId() == R.id.nav_guest_city) {
                String guest = GuestCityPrefs.getGuest(host.getContext());
                return guest.length() > 0
                        && guest.equals(GlobalDatabaseHelper.getCurrentCityId(host.getContext()));
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void applyToRow(View row, final MenuItem item, final boolean switchItem) {
        ViewCompat.setAccessibilityDelegate(row, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (switchItem) {
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(isSwitchChecked(host, item));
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

    private static void applyToLabel(TextView label, final MenuItem item, final boolean switchItem) {
        ViewCompat.setAccessibilityDelegate(label, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (switchItem) {
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(isSwitchChecked(host, item));
                } else {
                    info.setClassName("android.widget.TextView");
                    info.setCheckable(false);
                    info.setChecked(false);
                }
            }
        });
    }
}
