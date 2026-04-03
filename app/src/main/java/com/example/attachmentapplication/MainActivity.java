package com.example.attachmentapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.admin.HomeActivityAdmin;
import com.example.attachmentapplication.lecturer.HomeActivityLecturer;
import com.example.attachmentapplication.student.HomeActivityStudent;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "MyPrefs";
    private static final String KEY_LOGGED_IN = "loggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if any user is already logged in
        if (isLoggedIn()) {
            redirectToHome();
            return;
        }

        Button startButton = findViewById(R.id.startButton);

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to SelectUserActivity
                Intent intent = new Intent(MainActivity.this, SelectUserActivity.class);
                startActivity(intent);
            }
        });
    }

    private boolean isLoggedIn() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(KEY_LOGGED_IN, false);
    }

    private void redirectToHome() {
        // Redirect to the home activity based on the user type
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String userType = sharedPreferences.getString("userType", "");

        if ("student".equalsIgnoreCase(userType)) {
            Intent intent = new Intent(MainActivity.this, HomeActivityStudent.class);
            startActivity(intent);
            finish();
        } else if ("lecturer".equalsIgnoreCase(userType)) {
            Intent intent = new Intent(MainActivity.this, HomeActivityLecturer.class);
            startActivity(intent);
            finish();
        } else if ("admin".equalsIgnoreCase(userType)) {
            Intent intent = new Intent(MainActivity.this, HomeActivityAdmin.class);
            startActivity(intent);
            finish();
        }
        // Add more conditions for other user types if needed
    }
}
