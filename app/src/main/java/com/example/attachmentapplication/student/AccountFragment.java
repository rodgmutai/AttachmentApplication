// AccountFragment.java
package com.example.attachmentapplication.student;

import static com.example.attachmentapplication.student.StudentLoginActivity.KEY_LOGGED_IN;
import static com.example.attachmentapplication.student.StudentLoginActivity.PREF_NAME;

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

public class AccountFragment extends Fragment {

    private TextView userEmailTextView;
    private TextView firstNameTextView;
    private TextView lastNameTextView;
    private TextView registrationNumberTextView;
    private TextView phoneNumberTextView;
    private Button editProfileButton;
    private Button logoutButton;

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        userEmailTextView = view.findViewById(R.id.userEmailTextView);
        firstNameTextView = view.findViewById(R.id.firstNameTextView);
        lastNameTextView = view.findViewById(R.id.lastNameTextView);
        registrationNumberTextView = view.findViewById(R.id.registrationNumberTextView);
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
                Intent intent = new Intent(getActivity(), UpdateProfileActivity.class);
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
                return;
            }

            if (value != null && value.exists()) {
                // User profile exists, update UI
                UserProfile userProfile = value.toObject(UserProfile.class);
                if (userProfile != null) {
                    userEmailTextView.setText("User's Email: " + userProfile.getEmail());
                    firstNameTextView.setText("First Name: " + userProfile.getFirstName());
                    lastNameTextView.setText("Last Name: " + userProfile.getLastName());
                    registrationNumberTextView.setText("Registration Number: " + userProfile.getRegistrationNumber());
                    phoneNumberTextView.setText("Phone Number: " + userProfile.getPhoneNumber());
                }
            }
        });
    }
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        // Save login status as false
        saveLoginStatus(false);
        // Redirect to your login or start activity
        Intent intent = new Intent(getActivity(), StudentLoginActivity.class);
        startActivity(intent);
        // Ensure that the user cannot go back to the AccountFragment after logging out
        getActivity().finish();
    }



    private void saveLoginStatus(boolean isLoggedIn) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

}
