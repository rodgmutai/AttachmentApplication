// MapActivity.java
package com.example.attachmentapplication.student;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;
    private Button buttonSave;
    private LatLng selectedLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        buttonSave = findViewById(R.id.saveButton);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveLocation();
            }
        });


    }

    private void saveLocation() {
        if (selectedLatLng != null) {
            AttachmentDetails attachmentDetails = new AttachmentDetails();
            attachmentDetails.setUid(currentUser.getUid());
            attachmentDetails.setLatitude(selectedLatLng.latitude);
            attachmentDetails.setLongitude(selectedLatLng.longitude);

            // Save to Firebase
            saveToFirestore(attachmentDetails);

            // Show success message
            Toast.makeText(MapActivity.this, "Location saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            // Handle case where no location is selected
            Toast.makeText(MapActivity.this, "Please select a location", Toast.LENGTH_SHORT).show();
        }
    }
    private void saveToFirestore(AttachmentDetails attachmentDetails) {
        if (currentUser != null) {
            firestore.collection("users")
                    .document(currentUser.getUid())
                    .collection("attachments")
                    .document("attachment_details")
                    .update("latitude", attachmentDetails.getLatitude(), "longitude", attachmentDetails.getLongitude())
                    .addOnSuccessListener(aVoid -> {
                        // Handle success if needed
                    })
                    .addOnFailureListener(e -> {
                        // Handle failure if needed
                    });
        }
    }


    private void loadExistingLocation() {
        DocumentReference locationRef = firestore.collection("users")
                .document(currentUser.getUid())
                .collection("attachments")
                .document("attachment_details");

        locationRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Handle error
                return;
            }

            if (value != null && value.exists()) {
                LocationDetails locationDetails = value.toObject(LocationDetails.class);
                if (locationDetails != null) {
                    LatLng existingLatLng = new LatLng(locationDetails.getLatitude(), locationDetails.getLongitude());
                    if (mMap != null) {
                        Marker marker = mMap.addMarker(new MarkerOptions().position(existingLatLng).title("Existing Location"));
                        mMap.moveCamera(CameraUpdateFactory.newLatLng(existingLatLng));
                        selectedLatLng = existingLatLng;
                    }
                }
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                if (mMap != null) {
                    mMap.clear(); // Clear existing markers
                    Marker marker = mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
                    mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
                    selectedLatLng = latLng;
                }
            }
        });

        // Load existing location on map
        loadExistingLocation();
    }
}
