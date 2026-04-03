package com.example.attachmentapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.admin.AdminLoginActivity;
import com.example.attachmentapplication.lecturer.LecturerLoginActivity;
import com.example.attachmentapplication.student.StudentLoginActivity;

public class SelectUserActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_user);

        Button studentButton = findViewById(R.id.studentButton);
        Button lecturerButton = findViewById(R.id.lecturerButton);
        Button adminButton = findViewById(R.id.adminButton);

        studentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to signupstudent
                Intent intent = new Intent(SelectUserActivity.this, StudentLoginActivity.class);
                startActivity(intent);
            }
        });

        lecturerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to signupLecturer
                Intent intent = new Intent(SelectUserActivity.this, LecturerLoginActivity.class);
                startActivity(intent);
            }
        });

        adminButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to HomeActivityAdmin
                Intent intent = new Intent(SelectUserActivity.this, AdminLoginActivity.class);
                startActivity(intent);
            }
        });
    }
}
