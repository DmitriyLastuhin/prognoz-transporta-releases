package com.noillicedert.bus_unofficial_client.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.Toolbar;

import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamAbout;
import com.noillicedert.bus_unofficial_client.WamSettings;

/**
 * Экран «О приложении» с обычной верхней стрелкой возврата.
 */
public class AboutActivity extends WamLowVisionActivity {

    @Override
    protected void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_about);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarS);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        ViewGroup content = (ViewGroup) findViewById(R.id.about_content);
        View aboutContent = WamAbout.createContent(this);
        if (content != null && aboutContent != null) {
            content.addView(aboutContent,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        finish();
        return true;
    }
}
