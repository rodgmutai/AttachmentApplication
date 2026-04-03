package com.example.attachmentapplication.lecturer;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.attachmentapplication.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivityLecturer extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_lecturer);

        // Set up the ActionBar
        setSupportActionBar(findViewById(R.id.toolbar));  // Assuming you have a Toolbar in your layout with id 'toolbar'

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Use NavHostFragment's ID instead of the NavHostFragment itself
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        assert navHostFragment != null;
        NavController navController = navHostFragment.getNavController();

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.attachmentsFragmentLecturer, R.id.accountFragmentLecturer, R.id.notificationsFragmentLecturer)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);
    }
}
