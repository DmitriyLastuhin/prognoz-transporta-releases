package com.noillicedert.bus_unofficial_client.activities;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.view.ActionMode;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.navigation.NavigationView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.CityAutoDetect;
import com.noillicedert.bus_unofficial_client.GuestCityPrefs;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamAbout;
import com.noillicedert.bus_unofficial_client.WamCityClick;
import com.noillicedert.bus_unofficial_client.WamHeaderA11y;
import com.noillicedert.bus_unofficial_client.WamHelp;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamNavA11y;
import com.noillicedert.bus_unofficial_client.WamNearby;
import com.noillicedert.bus_unofficial_client.WamPermissionOnboarding;
import com.noillicedert.bus_unofficial_client.WamPermissions;
import com.noillicedert.bus_unofficial_client.WamSupport;
import com.noillicedert.bus_unofficial_client.WamTabs;
import com.noillicedert.bus_unofficial_client.WamUpdater;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment;
import com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment;
import com.noillicedert.bus_unofficial_client.fragments.RoutesListsFragment;
import com.noillicedert.bus_unofficial_client.trip.TripService;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import com.wam.license.WamLicense;
import java.util.ArrayDeque;
/* loaded from: classes.dex */
public class HomeActivity extends WamLowVisionActivity implements FavoriteStopsFragment.OnFragmentInteractionListener, NearestStopsFragment.OnFragmentInteractionListener {
    private TextView city;
    private CityDatabaseHelper cityDB;
    private String currentCityId;
    private Fragment currentFragment;
    private int currentSection;
    private boolean drawerItemSelected;
    private boolean drawerMainDestination;
    private View drawerReturnFocus;
    private boolean drawerWasOpen;
    private ArrayDeque<Integer> fragmentsOrder;
    private GlobalDatabaseHelper globalDB;
    private ActionMode mActionMode;
    private DrawerLayout mDrawer;
    private NavigationView mNavView;
    private ActionBarDrawerToggle mToggle;
    private NearestStopsFragment nearestFragment;
    private boolean nearestNeedsPermissionAfterOnboarding;
    private TextView url;
    private final int REQUEST_CODE_ASK_PERMISSIONS = 123;
    private final int REQUEST_CODE_PICK_CITY = 124;
    private static final int REQUEST_HOME_TRIP_LOCATION = 331;
    private static final int REQUEST_HOME_TRIP_NOTIFICATIONS = 332;
    private Button homeTripButton;
    private TextView homeTripStatus;
    private boolean homeTripNotificationAsked;
    private final Handler homeTripHandler = new Handler(Looper.getMainLooper());
    private final Runnable homeTripPoll = new Runnable() {
        @Override
        public void run() {
            try {
                updateHomeTripButton();
            } catch (Throwable ignored) {
            }
            homeTripHandler.postDelayed(this, 1500L);
        }
    };
    private ActionMode.Callback mActionModeCallback = new ActionMode.Callback() { // from class: com.noillicedert.bus_unofficial_client.activities.HomeActivity.1
        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
            actionMode.getMenuInflater().inflate(R.menu.favorites_edit, menu);
            MenuTintUtils.tintAllIcons(menu);
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            HomeActivity.this.mDrawer.setDrawerLockMode(1);
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
            if (HomeActivity.this.currentFragment instanceof FavoriteStopsFragment) {
                FavoriteStopsFragment favoriteStopsFragment = (FavoriteStopsFragment) HomeActivity.this.currentFragment;
                int itemId = menuItem.getItemId();
                if (itemId == R.id.action_delete) {
                    favoriteStopsFragment.deleteItems();
                    return true;
                } else if (itemId == R.id.action_down) {
                    favoriteStopsFragment.moveItemsDown();
                    return true;
                } else if (itemId != R.id.action_up) {
                    return false;
                } else {
                    favoriteStopsFragment.moveItemsUp();
                    return true;
                }
            }
            return false;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode actionMode) {
            HomeActivity.this.mActionMode = null;
            if (HomeActivity.this.currentFragment instanceof FavoriteStopsFragment) {
                FavoriteStopsFragment favoriteStopsFragment = (FavoriteStopsFragment) HomeActivity.this.currentFragment;
                favoriteStopsFragment.finishMultiSelection();
                favoriteStopsFragment.commitChanges(HomeActivity.this.cityDB);
            }
            HomeActivity.this.mDrawer.setDrawerLockMode(0);
        }
    };
    private BroadcastReceiver mLocationStateReceiver = new BroadcastReceiver() { // from class: com.noillicedert.bus_unofficial_client.activities.HomeActivity.2
        long lastIntentTime = 0;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null || !action.matches("android.location.PROVIDERS_CHANGED")) {
                return;
            }
            long currentTimeMillis = System.currentTimeMillis();
            this.lastIntentTime = currentTimeMillis;
            if (currentTimeMillis - this.lastIntentTime <= 1000 || !(HomeActivity.this.currentFragment instanceof NearestStopsFragment)) {
                return;
            }
            ((NearestStopsFragment) HomeActivity.this.currentFragment).onLocationSettingsChanged();
        }
    };

    private int getNavigationItemIndex(int i) {
        return i + 0;
    }

    /** Отмечает пункт меню, соответствующий вкладке. В меню этих пунктов может не быть. */
    private void checkMenuItem(int i) {
        try {
            int id;
            switch (i) {
                case 1:
                    id = R.id.nav_favorites;
                    break;
                case 2:
                    id = R.id.nav_nearest;
                    break;
                case 3:
                    id = R.id.nav_routes_lists;
                    break;
                default:
                    return;
            }
            MenuItem menuItem = this.mNavView.getMenu().findItem(id);
            if (menuItem != null && menuItem.isCheckable()) {
                menuItem.setChecked(true);
            }
        } catch (Throwable th) {
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int tab = intent == null ? 0 : intent.getIntExtra("wam_tab", 0);
        if (tab == 1 || tab == 2) {
            WamTabs.applyIntent(this);
            return;
        }
        if (isSubsection()) {
            leaveSubsection();
        }
    }

    public void showCityPicker() {
        try {
            DrawerLayout drawerLayout = this.mDrawer;
            if (drawerLayout != null) {
                drawerLayout.closeDrawers();
            }
            startActivityForResult(new Intent(this, CityPickerActivity.class), REQUEST_CODE_PICK_CITY);
        } catch (Throwable th) {
            Toast.makeText(this, String.valueOf(th), 0).show();
        }
    }

    public void wamSetupCityButton() {
        try {
            TextView textView = this.city;
            if (textView != null) {
                textView.setOnClickListener(new WamCityClick(this));
                textView.setClickable(true);
                textView.setFocusable(true);
                textView.setImportantForAccessibility(1);
                WamHeaderA11y.labelCity(textView);
            }
        } catch (Throwable th) {
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        WamNearby.onCreate(this, bundle);
        WamLicense.enforce(this);
        setContentView(R.layout.activity_home);
        this.homeTripButton = (Button) findViewById(R.id.home_trip_button);
        this.homeTripStatus = (TextView) findViewById(R.id.home_trip_status);
        if (this.homeTripButton != null) {
            this.homeTripButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onHomeTripButtonClicked();
                }
            });
        }
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        this.mDrawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        this.mToggle = new ActionBarDrawerToggle(this, this.mDrawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        this.mToggle.setDrawerIndicatorEnabled(true);
        this.mDrawer.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                if (slideOffset > 0.0f && !HomeActivity.this.drawerWasOpen) {
                    HomeActivity.this.captureDrawerReturnFocus();
                }
                WamTabs.setDrawerOpen(HomeActivity.this, slideOffset > 0.0f);
            }

            @Override
            public void onDrawerOpened(View drawerView) {
                WamTabs.setDrawerOpen(HomeActivity.this, true);
                HomeActivity.this.drawerWasOpen = true;
                HomeActivity.this.drawerItemSelected = false;
                HomeActivity.this.drawerMainDestination = false;
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                WamTabs.setDrawerOpen(HomeActivity.this, false);
                HomeActivity.this.drawerWasOpen = false;
                boolean noSelection = !HomeActivity.this.drawerItemSelected;
                boolean mainDestination = noSelection
                        || HomeActivity.this.drawerMainDestination;
                boolean onMain = HomeActivity.this.currentSection == 1
                        || HomeActivity.this.currentSection == 2;
                HomeActivity.this.drawerItemSelected = false;
                HomeActivity.this.drawerMainDestination = false;
                boolean restored;
                if (noSelection) {
                    restored = HomeActivity.this.restoreDrawerReturnFocus(
                            onMain ? HomeActivity.this.menuExitText() : null);
                } else {
                    HomeActivity.this.drawerReturnFocus = null;
                    restored = false;
                }
                if (mainDestination && !restored) {
                    HomeActivity.this.announceMenuExit();
                }
            }
        });
        this.mNavView = (NavigationView) findViewById(R.id.navigation_view);
        WamLowVision.fitNavigationView(this, this.mNavView);
        this.mNavView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$HomeActivity$R8zYyxm6r0hjjEVRUM6lhQjB2Tg
            @Override // com.google.android.material.navigation.NavigationView.OnNavigationItemSelectedListener
            public final boolean onNavigationItemSelected(MenuItem menuItem) {
                return HomeActivity.lambda$onCreate$0(HomeActivity.this, menuItem);
            }
        });
        this.city = (TextView) this.mNavView.getHeaderView(0).findViewById(R.id.city_name_text);
        this.url = (TextView) this.mNavView.getHeaderView(0).findViewById(R.id.city_url_text);
        this.fragmentsOrder = new ArrayDeque<>(3);
        this.mNavView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$HomeActivity$mtrF4jWdiZue6SRFlabjKA8iZ-g
            @Override // com.google.android.material.navigation.NavigationView.OnNavigationItemSelectedListener
            public final boolean onNavigationItemSelected(MenuItem menuItem) {
                return HomeActivity.lambda$onCreate$1(HomeActivity.this, menuItem);
            }
        });
        WamAbout.addMenuItem(this);
        WamSupport.addMenuItem(this);
        WamHelp.addMenuItem(this);
        try {
            updateLowVisionMenuItem();
            updateGuestButton();
            WamNavA11y.apply(this.mNavView);
        } catch (Throwable ignored) {
        }
        try {
            wamSetupCityButton();
        } catch (Throwable unused) {
        }
        this.globalDB = new GlobalDatabaseHelper(this);
        this.currentCityId = GlobalDatabaseHelper.getCurrentCityId(this);
        if (this.currentCityId == null) {
            startActivityForResult(new Intent(this, CityPickerActivity.class), REQUEST_CODE_PICK_CITY);
        } else if (!this.globalDB.isCityInDB(this.currentCityId)) {
            Intent intent = new Intent(this, CityPickerActivity.class);
            intent.putExtra("migration", this.currentCityId);
            this.currentCityId = null;
            startActivityForResult(intent, REQUEST_CODE_PICK_CITY);
        } else {
            citySpecificOperations(this.currentCityId);
            WamTabs.applyIntent(this);
        }
    }

    public static /* synthetic */ boolean lambda$onCreate$0(HomeActivity homeActivity, MenuItem menuItem) {
        menuItem.setChecked(true);
        homeActivity.mDrawer.closeDrawers();
        return true;
    }

    public static /* synthetic */ boolean lambda$onCreate$1(HomeActivity homeActivity, MenuItem menuItem) {
        homeActivity.drawerItemSelected = true;
        homeActivity.drawerMainDestination = false;
        homeActivity.mDrawer.closeDrawers();
        int itemId = menuItem.getItemId();
        if (itemId == 2131365873) {
            homeActivity.showCityPicker();
            return false;
        } else if (itemId == 2131392377) {
            WamAbout.show(homeActivity);
            return false;
        } else if (itemId == 2131392378) {
            WamHelp.show(homeActivity);
            return false;
        } else if (itemId == WamSupport.MENU_ID) {
            WamSupport.show(homeActivity);
            return false;
        } else {
            switch (itemId) {
                case R.id.nav_low_vision:
                    homeActivity.toggleLowVision();
                    return true;
                case R.id.nav_guest_city:
                    homeActivity.switchGuestCity();
                    return true;
                case R.id.nav_favorites /* 2131362003 */:
                    homeActivity.showFragment(4, true);
                    return false;
                case R.id.nav_map /* 2131362004 */:
                    homeActivity.showMap();
                    return false;
                case R.id.nav_nearest /* 2131362005 */:
                    homeActivity.showFragment(2, true);
                    return false;
                case R.id.nav_routes /* 2131362006 */:
                    homeActivity.showRoutes();
                    return false;
                case R.id.nav_routes_lists /* 2131362007 */:
                    homeActivity.showFragment(3, true);
                    return false;
                case R.id.nav_search /* 2131362008 */:
                    homeActivity.showSearch();
                    return false;
                case R.id.nav_settings /* 2131362009 */:
                    homeActivity.showSettings();
                    return false;
                default:
                    return false;
            }
        }
    }

    private void citySpecificOperations(String str) {
        this.cityDB = CityDatabaseHelper.getInstance(this, str);
        showFragment(2, false);
        NewCity cityInfo = this.globalDB.getCityInfo(GlobalDatabaseHelper.getCurrentCityId(this));
        CityPickerActivity.checkAndUpdateCityUrl(cityInfo, this.globalDB, this);
        String name = cityInfo.getName();
        TextView textView = this.city;
        textView.setText(name);
        textView.setContentDescription("Город: " + ((CharSequence) name) + ". Нажмите, чтобы изменить город");
        this.url.setText(cityInfo.getUrl());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == REQUEST_CODE_PICK_CITY) {
            CityAutoDetect.noteManualSwitch(this);
            GuestCityPrefs.noteManualCitySelected(this,
                    GlobalDatabaseHelper.getCurrentCityId(this));
            this.currentCityId = GlobalDatabaseHelper.getCurrentCityId(this);
            updateGuestButton();
            if (this.mDrawer != null) {
                this.mDrawer.closeDrawers();
            }
            String selectedCityId = GlobalDatabaseHelper.getCurrentCityId(this);
            if (i2 == RESULT_OK && selectedCityId != null) {
                this.currentCityId = selectedCityId;
                citySpecificOperations(selectedCityId);
                WamTabs.applyIntent(this);
            }
            return;
        }
        if (this.currentFragment instanceof NearestStopsFragment) {
            this.currentFragment.onActivityResult(i, i2, intent);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.mActionMode != null) {
            this.mActionMode.finish();
        } else if (this.mDrawer.isDrawerOpen(8388611)) {
            this.mDrawer.closeDrawer(8388611);
        } else if (isSubsection()) {
            leaveSubsection();
        } else if (this.fragmentsOrder.size() > 1) {
            this.fragmentsOrder.pollFirst();
            showFragment(this.fragmentsOrder.peekFirst().intValue(), false);
        } else {
            super.onBackPressed();
        }
    }

    private void showFragment(int i, boolean z) {
        if (z && isAlreadyShown(i)) {
            return;
        }
        checkMenuItem(i);
        String fragmentTitle = getFragmentTitle(i);
        getSupportActionBar().setTitle(fragmentTitle);
        setTitle(fragmentTitle);
        Fragment fragment = getFragment(i);
        FragmentTransaction beginTransaction = getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_holder, fragment);
        beginTransaction.setTransition(4097);
        beginTransaction.commit();
        this.currentFragment = fragment;
        this.currentSection = i;
        if (z) {
            updateFragmentHistory(i);
        }
        supportInvalidateOptionsMenu();
        WamTabs.syncIndex(this, i);
        applyToolbarNavigation(i);
    }

    private void leaveSubsection() {
        if (this.fragmentsOrder != null) {
            this.fragmentsOrder.clear();
        }
        showFragment(2, false);
    }

    private boolean isSubsection() {
        return this.currentSection == 3 || this.currentSection == 4;
    }

    private void announceMenuExit() {
        String text = menuExitText();
        if (text != null) {
            announceText(text);
        }
    }

    private String menuExitText() {
        if (this.currentSection != 1 && this.currentSection != 2) {
            return null;
        }
        String where = this.currentSection == 1
                ? "Избранные остановки"
                : "Главный экран";
        return "Выход из меню, " + where;
    }

    private void announceText(final String message) {
        try {
            if (!isFinishing() && !isDestroyed()) {
                getWindow().getDecorView().announceForAccessibility(message);
            }
        } catch (Throwable ignored) {
        }
    }

    private void captureDrawerReturnFocus() {
        if (this.drawerReturnFocus != null) {
            return;
        }
        try {
            View focused = findAccessibilityFocused(getWindow().getDecorView());
            if (focused == null) {
                focused = getCurrentFocus();
            }
            if (focused != null) {
                this.drawerReturnFocus = focused;
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean restoreDrawerReturnFocus(final String exitPhrase) {
        View target = this.drawerReturnFocus;
        if (target == null || !target.isAttachedToWindow() || !target.isShown()) {
            target = findViewWithDescription("Меню");
            if (target == null) {
                target = findViewWithDescription("Перейти вверх");
            }
        }
        this.drawerReturnFocus = null;
        if (target == null) {
            return false;
        }
        final View view = target;
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!isFinishing() && !isDestroyed() && view.isAttachedToWindow()
                            && view.isShown()) {
                        View current = findAccessibilityFocused(getWindow().getDecorView());
                        if (current != null && current != view
                                && !isInsideNavigation(current)) {
                            return;
                        }
                        boolean focused = view.performAccessibilityAction(
                                AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        if (!focused && exitPhrase != null) {
                            getWindow().getDecorView().announceForAccessibility(exitPhrase);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }, exitPhrase == null ? 100L : 300L);
        return exitPhrase == null;
    }

    private boolean isInsideNavigation(View view) {
        View navigation = findViewById(R.id.navigation_view);
        View current = view;
        while (current != null) {
            if (current == navigation) {
                return true;
            }
            android.view.ViewParent parent = current.getParent();
            if (!(parent instanceof View)) {
                return false;
            }
            current = (View) parent;
        }
        return false;
    }

    private View findAccessibilityFocused(View view) {
        if (view == null) {
            return null;
        }
        if (view.isAccessibilityFocused()) {
            return view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findAccessibilityFocused(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private View findViewWithDescription(String description) {
        return findViewWithDescription(getWindow().getDecorView(), description);
    }

    private View findViewWithDescription(View view, String description) {
        if (view == null) {
            return null;
        }
        CharSequence own = view.getContentDescription();
        if (own != null && description.contentEquals(own)) {
            return view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findViewWithDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void applyToolbarNavigation(int section) {
        try {
            Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
            ActionBar actionBar = getSupportActionBar();
            if (section == 3 || section == 4) {
                if (this.mToggle != null) {
                    this.mToggle.setDrawerIndicatorEnabled(false);
                }
                if (actionBar != null) {
                    actionBar.setDisplayHomeAsUpEnabled(true);
                }
                if (toolbar != null) {
                    toolbar.setNavigationIcon(R.drawable.ic_arrow_back_24dp);
                    toolbar.setNavigationContentDescription("Перейти вверх");
                    toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            leaveSubsection();
                        }
                    });
                }
            } else {
                if (actionBar != null) {
                    actionBar.setDisplayHomeAsUpEnabled(false);
                }
                if (this.mToggle != null) {
                    this.mToggle.setDrawerIndicatorEnabled(true);
                    this.mToggle.syncState();
                }
                if (toolbar != null) {
                    toolbar.setNavigationContentDescription(R.string.navigation_drawer_open);
                    toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (HomeActivity.this.mDrawer != null) {
                                HomeActivity.this.captureDrawerReturnFocus();
                                HomeActivity.this.mDrawer.openDrawer(GravityCompat.START);
                            }
                        }
                    });
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isAlreadyShown(int i) {
        return this.fragmentsOrder.size() > 0 && this.fragmentsOrder.peekFirst().intValue() == i;
    }

    private void updateFragmentHistory(int i) {
        this.fragmentsOrder.remove(Integer.valueOf(i));
        this.fragmentsOrder.addFirst(Integer.valueOf(i));
    }

    private Fragment getFragment(int i) {
        switch (i) {
            case 1:
                return new FavoriteStopsFragment();
            case 2:
                this.nearestFragment = new NearestStopsFragment();
                return this.nearestFragment;
            case 3:
                return new RoutesListsFragment();
            case 4:
                return new FavoriteStopsFragment();
            default:
                return null;
        }
    }

    private String getFragmentTitle(int i) {
        switch (i) {
            case 1:
                return getString(R.string.favorites);
            case 2:
                return getString(R.string.nearest);
            case 3:
                return getString(R.string.routes_lists);
            case 4:
                return getString(R.string.favorites);
            default:
                return null;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (WamPermissionOnboarding.onRequestPermissionsResult(i)) {
            continueNearestAfterOnboarding();
            return;
        }
        if (i == REQUEST_HOME_TRIP_LOCATION) {
            if (iArr != null && iArr.length > 0 && iArr[0] == PackageManager.PERMISSION_GRANTED) {
                onHomeTripButtonClicked();
            } else if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                showHomeTripApproximateDialog();
            } else {
                showHomeTripLocationDialog();
            }
            return;
        }
        if (i == REQUEST_HOME_TRIP_NOTIFICATIONS) {
            onHomeTripButtonClicked();
            return;
        }
        if (i == 123) {
            if (WamPermissions.hasLocation(this)) {
                this.nearestFragment.permissionGranted();
                return;
            } else {
                this.nearestFragment.permissionDenied();
                return;
            }
        }
        super.onRequestPermissionsResult(i, strArr, iArr);
    }

    public void showSearch() {
        SearchActivity.start(this);
    }

    public void showRoutes() {
        TransportRoutesActivity.startAllRoutes(this);
    }

    private void showPermissionSettings() {
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()));
        intent.addCategory("android.intent.category.DEFAULT");
        intent.setFlags(268435456);
        startActivityForResult(intent, 123);
    }

    public void showForecast(StopId stopId, boolean z) {
        ForecastActivity.startFavoriteStop(this, stopId, z);
    }

    public void showForecast(StopId stopId) {
        showForecast(stopId, true);
    }

    public void showMap() {
        Intent intent = new Intent(this, MapActivity.class);
        intent.putExtra("all_stops", true);
        startActivity(intent);
    }

    public void showSettings() {
        startActivity(new Intent(this, PrefActivity.class));
    }

    private void onHomeTripButtonClicked() {
        if (TripService.isRunning()) {
            stopHomeTrip();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                showHomeTripApproximateDialog();
                return;
            }
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_HOME_TRIP_LOCATION);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && !this.homeTripNotificationAsked
                && ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            this.homeTripNotificationAsked = true;
            ActivityCompat.requestPermissions(this,
                    new String[]{"android.permission.POST_NOTIFICATIONS"},
                    REQUEST_HOME_TRIP_NOTIFICATIONS);
            return;
        }
        startHomeTrip();
    }

    private void startHomeTrip() {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(TripService.ACTION_START);
            ContextCompat.startForegroundService(this, intent);
            Toast.makeText(this, "Объявление остановок включено. Экран можно погасить.",
                    Toast.LENGTH_SHORT).show();
            this.homeTripHandler.removeCallbacks(this.homeTripPoll);
            this.homeTripHandler.postDelayed(this.homeTripPoll, 400L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось запустить поездку: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    private void stopHomeTrip() {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(TripService.ACTION_STOP);
            startService(intent);
            Toast.makeText(this, "Объявление остановок выключено", Toast.LENGTH_SHORT).show();
            this.homeTripHandler.removeCallbacks(this.homeTripPoll);
            this.homeTripHandler.postDelayed(this.homeTripPoll, 400L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось остановить объявления: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    private void updateHomeTripButton() {
        if (this.homeTripButton == null) {
            return;
        }
        boolean running = TripService.isRunning();
        String label = getString(running ? R.string.trip_stop : R.string.trip_start);
        if (!label.contentEquals(this.homeTripButton.getText())) {
            this.homeTripButton.setText(label);
        }
        if (this.homeTripStatus == null) {
            return;
        }
        if (running) {
            TripService.Snapshot snapshot = TripService.snapshot();
            String status;
            if (snapshot != null && snapshot.destinationName != null
                    && snapshot.destinationName.length() > 0) {
                status = "Поездка до «" + snapshot.destinationName + "» включена";
            } else {
                status = "Объявление остановок включено";
            }
            if (!status.contentEquals(this.homeTripStatus.getText())) {
                this.homeTripStatus.setText(status);
            }
            this.homeTripStatus.setVisibility(View.VISIBLE);
        } else {
            this.homeTripStatus.setVisibility(View.GONE);
        }
    }

    private void showHomeTripLocationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Нужен доступ к геолокации")
                .setMessage("Без геолокации приложение не знает, где вы находитесь, "
                        + "и не может объявлять остановки. Разрешите доступ в настройках приложения.")
                .setPositiveButton("Открыть настройки", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        openHomeTripAppSettings();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showHomeTripApproximateDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Нужен точный доступ")
                .setMessage("Остановки объявляются за 250 метров, поэтому нужен точный доступ "
                        + "к геолокации, а не приблизительный. Разрешите «Точно» в настройках приложения.")
                .setPositiveButton("Открыть настройки", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        openHomeTripAppSettings();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openHomeTripAppSettings() {
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS",
                    Uri.parse("package:" + getPackageName()));
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.currentFragment instanceof RoutesListsFragment) {
            getMenuInflater().inflate(R.menu.routes_lists, menu);
            MenuTintUtils.tintAllIcons(menu);
            return true;
        }
        return true;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        this.mToggle.syncState();
        applyToolbarNavigation(this.currentSection);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == android.R.id.home
                && isSubsection()) {
            leaveSubsection();
            return true;
        }
        if (this.mToggle.onOptionsItemSelected(menuItem)) {
            return true;
        }
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_add) {
            EditRoutesListActivity.showActivity(this);
        }
        return itemId == R.id.action_settings || super.onOptionsItemSelected(menuItem);
    }

    @Override // android.app.Activity, androidx.appcompat.app.AppCompatActivity
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            WamPermissionOnboarding.maybeShow(this);
            continueNearestAfterOnboarding();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onDestroy() {
        WamPermissionOnboarding.cancelActive();
        homeTripHandler.removeCallbacks(homeTripPoll);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        WamUpdater.onPause(this);
        try {
            unregisterReceiver(this.mLocationStateReceiver);
        } catch (Exception unused) {
        }
        homeTripHandler.removeCallbacks(homeTripPoll);
        super.onPause();
    }    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        WamUpdater.onResume(this);
        String currentCityId = GlobalDatabaseHelper.getCurrentCityId(this);
        if (this.currentCityId == null || !this.currentCityId.equals(currentCityId)) {
            this.currentCityId = currentCityId;
            if (!this.globalDB.isCityInDB(this.currentCityId)) {
                this.currentCityId = null;
            }
            if (this.currentCityId != null && this.globalDB.isCityInDB(this.currentCityId)) {
                citySpecificOperations(this.currentCityId);
            }
            if (this.currentFragment instanceof FavoriteStopsFragment) {
                ((FavoriteStopsFragment) this.currentFragment).cityChanged(this.currentCityId);
            }
        }
        registerReceiver(this.mLocationStateReceiver, new IntentFilter("android.location.PROVIDERS_CHANGED"));
        super.onResume();
        updateLowVisionMenuItem();
        updateGuestButton();
        WamNavA11y.apply(this.mNavView);
        homeTripHandler.removeCallbacks(homeTripPoll);
        homeTripHandler.post(homeTripPoll);
        getWindow().getDecorView().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing() && !isDestroyed() && hasWindowFocus()) {
                    CityAutoDetect.maybeSuggest(HomeActivity.this);
                    WamPermissionOnboarding.maybeShow(HomeActivity.this);
                    continueNearestAfterOnboarding();
                }
            }
        }, 3500L);
        WamPermissionOnboarding.maybeShow(this);
        continueNearestAfterOnboarding();
    }

    /** Переключение города после подсказки по геолокации. */
    public void switchCityFromAutoDetect(String cityId) {
        if (cityId == null) {
            return;
        }
        this.currentCityId = cityId;
        if (this.mDrawer != null) {
            this.mDrawer.closeDrawers();
        }
        citySpecificOperations(cityId);
        WamTabs.applyIntent(this);
        updateGuestButton();
    }

    /** Переключение между основным и гостевым городом. */
    public void switchGuestCity() {
        String target = GuestCityPrefs.switchTarget(this);
        if (target.length() == 0 || !this.globalDB.isCityInDB(target)) {
            updateGuestButton();
            return;
        }
        GlobalDatabaseHelper.setCurrentCityId(this, target);
        this.currentCityId = target;
        CityAutoDetect.noteManualSwitch(this);
        if (this.mDrawer != null) {
            this.mDrawer.closeDrawers();
        }
        citySpecificOperations(target);
        WamTabs.applyIntent(this);
        updateGuestButton();
        WamNavA11y.apply(this.mNavView);
    }

    private void updateLowVisionMenuItem() {
        if (this.mNavView == null) {
            return;
        }
        MenuItem item = this.mNavView.getMenu().findItem(R.id.nav_low_vision);
        if (item == null) {
            return;
        }
        item.setTitle(WamLowVision.isEnabled(this)
                ? "Режим для слабовидящих: Включён"
                : "Режим для слабовидящих: Выключен");
    }

    public void toggleLowVision() {
        WamLowVision.setEnabled(this, !WamLowVision.isEnabled(this));
        recreate();
    }

    private void updateGuestButton() {
        if (this.mNavView == null || this.globalDB == null) {
            return;
        }
        MenuItem item = this.mNavView.getMenu().findItem(R.id.nav_guest_city);
        if (item == null) {
            return;
        }
        String guest = GuestCityPrefs.getGuest(this);
        if (guest.length() == 0 || !this.globalDB.isCityInDB(guest)) {
            item.setVisible(false);
            return;
        }
        NewCity guestCity = this.globalDB.getCityInfo(guest);
        NewCity primaryCity = this.globalDB.getCityInfo(GuestCityPrefs.getPrimary(this));
        String guestName = guestCity == null ? guest : guestCity.getName();
        String primaryName = primaryCity == null ? "основной город" : primaryCity.getName();
        boolean inGuest = guest.equals(this.currentCityId);
        item.setVisible(true);
        item.setTitle(inGuest
                ? "Вернуться в " + primaryName
                : "Гостевой город: " + guestName);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment.OnFragmentInteractionListener
    public void onStopSelected(StopId stopId) {
        showForecast(stopId);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment.OnFragmentInteractionListener
    public void onMultiSelectionChanged(int i) {
        if (this.mActionMode == null) {
            this.mActionMode = startSupportActionMode(this.mActionModeCallback);
        }
        ActionMode actionMode = this.mActionMode;
        actionMode.setTitle(i + " выбрано");
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment.OnFragmentInteractionListener
    public void onMultiSelectionFinished() {
        if (this.mActionMode != null) {
            this.mActionMode.finish();
            this.mActionMode = null;
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment.OnFragmentInteractionListener
    public void onStopRename(StopId stopId) {
        Intent intent = new Intent(this, EditFavoriteStop.class);
        intent.putExtra("stId", stopId.getId());
        intent.putExtra("stType", stopId.getType());
        startActivity(intent);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment.OnFragmentInteractionListener
    public void onAskPermission() {
        if (WamPermissions.hasLocation(this)) {
            return;
        }
        if (!WamPermissionOnboarding.isDone(this) || WamPermissionOnboarding.isActive()) {
            this.nearestNeedsPermissionAfterOnboarding = true;
            WamPermissionOnboarding.maybeShow(this);
            return;
        }
        WamPermissions.requestLocation(this, 123);
    }

    private void continueNearestAfterOnboarding() {
        if (!this.nearestNeedsPermissionAfterOnboarding
                || WamPermissionOnboarding.isActive()
                || !WamPermissionOnboarding.isDone(this)) {
            return;
        }
        this.nearestNeedsPermissionAfterOnboarding = false;
        if (this.nearestFragment == null) {
            return;
        }
        if (WamPermissions.hasLocation(this)) {
            this.nearestFragment.permissionGranted();
        } else {
            this.nearestFragment.permissionDenied();
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment.OnFragmentInteractionListener
    public void stopClicked(NewStop newStop) {
        showForecast(newStop.getStopId(), false);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment.OnFragmentInteractionListener
    public void stopAddedToFav(NewStop newStop) {
        String string;
        if (!this.cityDB.isFavoriteStop(newStop)) {
            this.cityDB.insertFavoriteStop(newStop);
            string = getResources().getString(R.string.fav_stop_added, newStop.getName());
        } else {
            this.cityDB.deleteFavoriteStop(newStop);
            string = getResources().getString(R.string.fav_stop_deleted, newStop.getName());
        }
        Toast.makeText(this, string, 1).show();
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment.OnFragmentInteractionListener
    public void showAppSettings() {
        showPermissionSettings();
    }
}
