package com.example.a_ghosty_tn;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.a_ghosty_tn.databinding.ActivityMapsBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        Intent intent = getIntent();
        String Slat = intent.getStringExtra("lat");
        String Slog = intent.getStringExtra("log");
        //String Scity = intent.getStringExtra("city");
        Log.e("Galeryyyyyyyyyyyyy: ",Slat);
        Log.e("Galeryyyyyyyyyyyyy: ",Slog);
        if (Slat != null && !Slat.isEmpty() && Slog != null && !Slog.isEmpty() ) {
            try {
                Double lat = Double.parseDouble(Slat);
                Double log = Double.parseDouble(Slog);
                // Double city = Double.parseDouble(Scity); // No need to parse city as double

                mMap = googleMap;
                LatLng pos = new LatLng(lat, log);

                // Clear previous circles if any
                mMap.clear();

                // Add blue circle to represent the position
                mMap.addCircle(new CircleOptions()
                        .center(pos)
                        .radius(5)  // Radius in meters
                        .strokeColor(Color.BLUE)
                        .fillColor(Color.BLUE));

                // Move camera to the new position
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15)); // Zoom level 15

            } catch (NumberFormatException e) {
                Log.e("MapsActivity", "NumberFormatException: " + e.getMessage());
            }
        } else {
            Log.e("MapsActivity", "One or more values (lat, log, city) are null or empty.");
        }
    }

}