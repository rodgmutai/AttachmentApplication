package com.example.attachmentapplication.lecturer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.attachmentapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class AccountFragmentLecturer extends Fragment {

    private TextView userEmailTextView;
    private TextView firstNameTextView;
    private TextView lastNameTextView;
    private TextView lecturerIdTextView;
    private TextView phoneNumberTextView;
    private Button editProfileButton;
    private Button logoutButton;
    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_account_lecturer, container, false);

        userEmailTextView = view.findViewById(R.id.userEmailTextView);
        firstNameTextView = view.findViewById(R.id.firstNameTextView);
        lastNameTextView = view.findViewById(R.id.lastNameTextView);
        lecturerIdTextView = view.findViewById(R.id.lecturerIdTextView);
        phoneNumberTextView = view.findViewById(R.id.phoneNumberTextView);
        editProfileButton = view.findViewById(R.id.editProfileButton);
        logoutButton=view.findViewById(R.id.logout);
        logoutButton.setEnabled(true);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Retrieve and display user information
        displayUserProfile();

        // Set onClickListener for the "Edit Profile" button
        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), UpdateProfileLecturerActivity.class);
                startActivity(intent);
            }
        });
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call the logout method
                logout();
                // Add a log statement to check if the onClick method is executed
                Log.d("AccountFragment", "Logout button clicked");
            }
        });


        return view;
    }

    private void displayUserProfile() {
        DocumentReference userRef = firestore.collection("users").document(currentUser.getUid());

        userRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Handle error
                Log.e("AccountFragmentLecturer", "Error getting user profile", error);
                return;
            }

            if (value != null && value.exists()) {
                UserProfile userProfile = value.toObject(UserProfile.class);
                if (userProfile != null) {
                    // Check user role
                    String role = userProfile.getRole();
                    if ("lecturer".equals(role)) {
                        // User is a lecturer, update UI
                        userEmailTextView.setText("User's Email: " + userProfile.getEmail());
                        firstNameTextView.setText("First Name: " + userProfile.getFirstName());
                        lastNameTextView.setText("Last Name: " + userProfile.getLastName());
                        lecturerIdTextView.setText("Lecturer ID: " + userProfile.getLecturerId());
                        phoneNumberTextView.setText("Phone Number: " + userProfile.getPhoneNumber());
                    } else {

                        Log.e("AccountFragmentLecturer", "User is not a lecturer");
                    }
                } else {
                    Log.e("AccountFragmentLecturer", "UserProfile is null");
                }
            } else {
                Log.e("AccountFragmentLecturer", "Document doesn't exist or is null");
            }
        });
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();

        saveLoginStatus(false);

        Intent intent = new Intent(getActivity(), LecturerLoginActivity.class);
        startActivity(intent);

        getActivity().finish();
    }

    private void saveLoginStatus(boolean isLoggedIn) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(LecturerLoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(LecturerLoginActivity.KEY_LOGGED_IN, isLoggedIn);
        editor.apply();
    }
}


