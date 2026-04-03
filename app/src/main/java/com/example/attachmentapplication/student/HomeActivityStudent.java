package com.example.attachmentapplication.student;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.attachmentapplication.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivityStudent extends AppCompatActivity {

    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_student);

        // Set up the ActionBar
        setSupportActionBar(findViewById(R.id.toolbar));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        assert navHostFragment != null;
        navController = navHostFragment.getNavController();

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.dashboardFragment, R.id.attachmentsFragment, R.id.notificationsFragment, R.id.accountFragment)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        setupDestinationChangeListener();
    }

    private void setupDestinationChangeListener() {
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            // Check if the user is signed in
            if (currentUser != null) {
                // User is signed in, get the email
                String userEmail = currentUser.getEmail();

                // Pass user email to AccountFragment
                Bundle bundle = new Bundle();
                bundle.putString("userEmail", userEmail);

                // Check if the destination is AccountFragment
                if (destination.getId() == R.id.accountFragment) {
                    // Add bundle to destination
                    destination.getArguments();
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (navController != null && navController.getCurrentDestination() != null) {
            // Check if the user is in a specific fragment (e.g., AccountFragment)
            if (navController.getCurrentDestination().getId() == R.id.accountFragment) {
                // Handle the back button press behavior for the specific fragment
                // For example, show a dialog or perform any other desired action
                // In this example, I'm finishing the activity (you can customize this part)
                finish();
            } else {
                // Allow the default back button behavior for other fragments
                super.onBackPressed();
            }
        } else {
            // If navController is null, handle the back button as usual
            super.onBackPressed();
        }
    }
}
