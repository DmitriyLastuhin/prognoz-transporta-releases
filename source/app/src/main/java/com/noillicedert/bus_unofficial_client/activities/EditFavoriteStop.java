package com.noillicedert.bus_unofficial_client.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.snackbar.Snackbar;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
/* loaded from: classes.dex */
public class EditFavoriteStop extends WamLowVisionActivity {
    private CityDatabaseHelper cityDB;
    private FavoriteStop mFavStop;
    private AppCompatCheckBox mNewDescriptionCheck;
    private EditText mNewDescriptionText;
    private AppCompatCheckBox mNewNameCheck;
    private EditText mNewNameText;
    private View parent;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_edit_favorite_stop);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOnMenuItemClickListener(getMenuListener());
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        this.parent = findViewById(16908290);
        EditText editText = (EditText) findViewById(R.id.text_new_name);
        this.mNewNameText = editText;
        editText.setHint("Название остановки");
        EditText editText2 = (EditText) findViewById(R.id.text_new_description);
        this.mNewDescriptionText = editText2;
        editText2.setHint("Описание остановки");
        this.mNewNameCheck = (AppCompatCheckBox) findViewById(R.id.chb_new_name);
        this.mNewNameCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$EditFavoriteStop$m0Jfurr5fj8uPR4ATzjxKocV8hw
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                EditFavoriteStop.lambda$onCreate$0(EditFavoriteStop.this, compoundButton, z);
            }
        });
        this.mNewDescriptionCheck = (AppCompatCheckBox) findViewById(R.id.chb_new_description);
        this.mNewDescriptionCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$EditFavoriteStop$t0cAu1RLlTzhGAUIFA3u_R1IFUI
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                EditFavoriteStop.lambda$onCreate$1(EditFavoriteStop.this, compoundButton, z);
            }
        });
        this.cityDB = CityDatabaseHelper.getInstance(this, GlobalDatabaseHelper.getCurrentCityId(this));
        this.mFavStop = this.cityDB.getFavoriteStation(new StopId(getIntent().getIntExtra("stId", 88), getIntent().getStringExtra("stType")));
        bindFavoriteStop();
    }

    public static /* synthetic */ void lambda$onCreate$0(EditFavoriteStop editFavoriteStop, CompoundButton compoundButton, boolean z) {
        editFavoriteStop.mNewNameText.setEnabled(z);
        if (!z) {
            editFavoriteStop.mNewNameText.setText(editFavoriteStop.mFavStop.getName());
        } else {
            editFavoriteStop.mNewNameText.setSelection(editFavoriteStop.mNewNameText.getText().length());
        }
    }

    public static /* synthetic */ void lambda$onCreate$1(EditFavoriteStop editFavoriteStop, CompoundButton compoundButton, boolean z) {
        editFavoriteStop.mNewDescriptionText.setEnabled(z);
        if (!z) {
            editFavoriteStop.mNewDescriptionText.setText(editFavoriteStop.mFavStop.getDescr());
        } else {
            editFavoriteStop.mNewDescriptionText.setSelection(editFavoriteStop.mNewDescriptionText.getText().length());
        }
    }

    private void bindFavoriteStop() {
        if (this.mFavStop.isNewNameExists()) {
            this.mNewNameCheck.setChecked(true);
            this.mNewNameText.setText(this.mFavStop.getNewName());
            this.mNewNameText.setSelection(this.mNewNameText.getText().length());
        } else {
            this.mNewNameCheck.setChecked(false);
            this.mNewNameText.setText(this.mFavStop.getName());
        }
        if (this.mFavStop.isNewDescriptionExists()) {
            this.mNewDescriptionCheck.setChecked(true);
            this.mNewDescriptionText.setText(this.mFavStop.getNewDescription());
            this.mNewDescriptionText.setSelection(this.mNewDescriptionText.getText().length());
            return;
        }
        this.mNewDescriptionCheck.setChecked(false);
        this.mNewDescriptionText.setText(this.mFavStop.getDescr());
    }

    private Toolbar.OnMenuItemClickListener getMenuListener() {
        return new Toolbar.OnMenuItemClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$EditFavoriteStop$FJCBd2ssFJlYobWe0dijYM-CCLo
            @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return EditFavoriteStop.lambda$getMenuListener$2(EditFavoriteStop.this, menuItem);
            }
        };
    }

    public static /* synthetic */ boolean lambda$getMenuListener$2(EditFavoriteStop editFavoriteStop, MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_save) {
            editFavoriteStop.parseAndSaveNames();
            Snackbar.make(editFavoriteStop.parent, "Изменения сохранены", 0).show();
        }
        return false;
    }

    private void parseAndSaveNames() {
        if (this.mNewNameCheck.isChecked()) {
            this.mFavStop.setNewName(this.mNewNameText.getText().toString());
        } else {
            this.mFavStop.setNewName(null);
        }
        if (this.mNewDescriptionCheck.isChecked()) {
            this.mFavStop.setNewDescription(this.mNewDescriptionText.getText().toString());
        } else {
            this.mFavStop.setNewDescription(null);
        }
        this.cityDB.renameFavoriteStation(this.mFavStop);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.edit_fav_stop, menu);
        MenuTintUtils.tintAllIcons(menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        finish();
        return super.onOptionsItemSelected(menuItem);
    }
}
