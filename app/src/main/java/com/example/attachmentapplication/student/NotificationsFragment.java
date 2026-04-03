package com.example.attachmentapplication.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.attachmentapplication.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NotificationsFragment extends Fragment {

    private EditText regNo;
    private EditText message;
    private Button btnSend;
    private Button btnuserGuide;
    private FirebaseFirestore firestore;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);
        regNo = view.findViewById(R.id.regNo);
        message = view.findViewById(R.id.message);
        btnSend = view.findViewById(R.id.btnSend);
        btnuserGuide = view.findViewById(R.id.btnUserGuide);
        firestore = FirebaseFirestore.getInstance();

        btnuserGuide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to User Guide activity
                Intent intent = new Intent(getActivity(), UserGuideActivity.class);
                startActivity(intent);
            }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String regNoText = regNo.getText().toString();
                String messageText = message.getText().toString();

                // Check if both regNo and message are not empty
                if (!regNoText.isEmpty() && !messageText.isEmpty()) {
                    saveToFirebase(regNoText, messageText);
                } else {
                    Toast.makeText(getActivity(), "Please fill in both fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    private void saveToFirebase(String regNoText, String messageText) {
        // Create a Map to represent the message details
        Map<String, Object> messageDetails = new HashMap<>();
        messageDetails.put("regNo", regNoText);
        messageDetails.put("message", messageText);
        messageDetails.put("sentDate", FieldValue.serverTimestamp());

        firestore.collection("messages")
                .add(messageDetails)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getActivity(), "Message sent successfully", Toast.LENGTH_SHORT).show();
                    regNo.setText("");
                    message.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error sending", Toast.LENGTH_SHORT).show();
                });
    }
}
