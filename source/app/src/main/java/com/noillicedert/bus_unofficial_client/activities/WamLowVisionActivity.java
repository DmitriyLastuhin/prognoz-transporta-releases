package com.noillicedert.bus_unofficial_client.activities;

import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.noillicedert.bus_unofficial_client.WamLowVision;
/* loaded from: classes.dex */
/**
 * Базовая Activity: применяет крупный шрифт и высококонтрастную тему
 * для режима слабовидящих до создания интерфейса.
 */
public abstract class WamLowVisionActivity extends AppCompatActivity {
    private boolean appliedLowVision;
    private String appliedTheme;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(WamLowVision.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        WamLowVision.applyTheme(this);
        appliedLowVision = WamLowVision.isEnabled(this);
        appliedTheme = WamLowVision.themeMode(this);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appliedLowVision != WamLowVision.isEnabled(this)
                || !appliedTheme.equals(WamLowVision.themeMode(this))) {
            recreate();
        }
    }
}
