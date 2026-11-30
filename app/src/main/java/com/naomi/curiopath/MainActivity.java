package com.naomi.curiopath;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.naomi.curiopath.favorites.FavoritesFragment;
import com.naomi.curiopath.home.HomeFragment;
import com.naomi.curiopath.itinerary.ItineraryFragment;
import com.naomi.curiopath.profile.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //Top, left and right bars only. The bottom nav handles its own bottom inset
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        //Selected item in dark purple, the rest in soft purple-gray
        ColorStateList colors = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.parseColor("#281848"), Color.parseColor("#9A8FB8")});
        nav.setItemIconTintList(colors);
        nav.setItemTextColor(colors);

        //Swap the fragment when a tab is selected
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_favorites) {
                fragment = new FavoritesFragment();
            } else if (id == R.id.nav_itinerary) {
                fragment = new ItineraryFragment();
            } else {
                fragment = new ProfileFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        });

        //Start on Home
        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_home);
        }
    }
}