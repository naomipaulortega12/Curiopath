package com.naomi.curiopath;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.naomi.curiopath.favorites.FavoritesFragment;
import com.naomi.curiopath.home.HomeFragment;
import com.naomi.curiopath.itinerary.ItineraryFragment;
import com.naomi.curiopath.profile.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_HOME = "TAG_HOME";
    private static final String TAG_FAVORITES = "TAG_FAVORITES";
    private static final String TAG_ITINERARY = "TAG_ITINERARY";
    private static final String TAG_PROFILE = "TAG_PROFILE";
    private static final String KEY_SELECTED_TAB = "KEY_SELECTED_TAB";

    private Fragment homeFragment;
    private Fragment favoritesFragment;
    private Fragment itineraryFragment;
    private Fragment profileFragment;
    private Fragment activeFragment;

    private int selectedTabId = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Top, left and right bars only. The bottom nav handles its own bottom inset
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        ColorStateList colors = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.parseColor("#281848"), Color.parseColor("#9A8FB8")});
        nav.setItemIconTintList(colors);
        nav.setItemTextColor(colors);

        FragmentManager fm = getSupportFragmentManager();

        if (savedInstanceState != null) {
            selectedTabId = savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home);
            homeFragment = fm.findFragmentByTag(TAG_HOME);
            favoritesFragment = fm.findFragmentByTag(TAG_FAVORITES);
            itineraryFragment = fm.findFragmentByTag(TAG_ITINERARY);
            profileFragment = fm.findFragmentByTag(TAG_PROFILE);
        }

        if (homeFragment == null) homeFragment = new HomeFragment();
        if (favoritesFragment == null) favoritesFragment = new FavoritesFragment();
        if (itineraryFragment == null) itineraryFragment = new ItineraryFragment();
        if (profileFragment == null) profileFragment = new ProfileFragment();

        // Initial setup of fragment instances if not already added
        FragmentTransaction ft = fm.beginTransaction();
        if (!homeFragment.isAdded()) ft.add(R.id.fragmentContainer, homeFragment, TAG_HOME);
        if (!favoritesFragment.isAdded()) ft.add(R.id.fragmentContainer, favoritesFragment, TAG_FAVORITES);
        if (!itineraryFragment.isAdded()) ft.add(R.id.fragmentContainer, itineraryFragment, TAG_ITINERARY);
        if (!profileFragment.isAdded()) ft.add(R.id.fragmentContainer, profileFragment, TAG_PROFILE);

        // Hide all initially
        ft.hide(homeFragment).hide(favoritesFragment).hide(itineraryFragment).hide(profileFragment);

        // Show the active tab
        activeFragment = getFragmentForTabId(selectedTabId);
        ft.show(activeFragment).commit();

        nav.setSelectedItemId(selectedTabId);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment target = getFragmentForTabId(id);
            if (target != null && target != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .hide(activeFragment)
                        .show(target)
                        .commit();
                activeFragment = target;
                selectedTabId = id;
            }
            return true;
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTabId);
    }

    private Fragment getFragmentForTabId(int tabId) {
        if (tabId == R.id.nav_favorites) return favoritesFragment;
        if (tabId == R.id.nav_itinerary) return itineraryFragment;
        if (tabId == R.id.nav_profile) return profileFragment;
        return homeFragment;
    }
}
