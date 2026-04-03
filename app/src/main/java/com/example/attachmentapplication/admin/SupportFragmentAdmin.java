package com.example.attachmentapplication.admin;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.lecturer.LecturerLoginActivity;
import com.example.attachmentapplication.student.MessageDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class SupportFragmentAdmin extends Fragment {

    private FirebaseFirestore firestore;
    private List<MessageDetails> messagesList;
    private MessageListAdapter messageListAdapter;
    private Button logoutButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_support_admin, container, false);

        firestore = FirebaseFirestore.getInstance();
        messagesList = new ArrayList<>();

        logoutButton=view.findViewById(R.id.logout);
        logoutButton.setEnabled(true);


        ListView listView = view.findViewById(R.id.listViewMessages);
        messageListAdapter = new MessageListAdapter(getContext(), messagesList);
        listView.setAdapter(messageListAdapter);

        retrieveMessages();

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

    private void retrieveMessages() {
        firestore.collection("messages")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        messagesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            MessageDetails message = document.toObject(MessageDetails.class);
                            messagesList.add(message);
                        }
                        messageListAdapter.notifyDataSetChanged();
                    } else {
                        // Handle errors
                    }
                });
    }
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        // Save login status as false
        saveLoginStatus(false);
        // Redirect to your login or start activity
        Intent intent = new Intent(getActivity(), LecturerLoginActivity.class);
        startActivity(intent);
        // Ensure that the user cannot go back to the AccountFragmentLecturer after logging out
        getActivity().finish();
    }

    private void saveLoginStatus(boolean isLoggedIn) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(LecturerLoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(LecturerLoginActivity.KEY_LOGGED_IN, isLoggedIn);
        editor.apply();
    }
}
