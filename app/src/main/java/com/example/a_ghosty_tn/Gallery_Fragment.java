package com.example.a_ghosty_tn;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Gallery_Fragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Gallery_Fragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    private DatabaseReference databaseReference;
    TextView lat,log,time,date;
    ImageView imageView;
    public Gallery_Fragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Gallery_Fragment.
     */
    // TODO: Rename and change types and number of parameters
    public static Gallery_Fragment newInstance(String param1, String param2) {
        Gallery_Fragment fragment = new Gallery_Fragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_gallery_, container, false);
        firebaseAuth = FirebaseAuth.getInstance();
        lat = view.findViewById(R.id.text_latitude_number);
        log = view.findViewById(R.id.text_longitude_number);
        imageView = view.findViewById(R.id.save);
        time = view.findViewById(R.id.time);
        date = view.findViewById(R.id.date);
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Sensor/GPS");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Add a marker in Sydney and move the camera
                if(snapshot.hasChild("Latitude") && snapshot.hasChild("Longitude")
                        && snapshot.hasChild("Time") && snapshot.hasChild("Date")){
                    Double Flat = snapshot.child("Latitude").getValue(Double.class);
                    Double Flog = snapshot.child("Longitude").getValue(Double.class);
                    String Ftime = snapshot.child("Time").getValue(String.class);
                    String Fdate = snapshot.child("Date").getValue(String.class);
                    //adding data to xml
                    lat.setText(String.valueOf(Flat));
                    log.setText(String.valueOf(Flog));
                    time.setText(Ftime);
                    date.setText(Fdate);

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ERROR",error.getDetails());
            }
        });


        Button checkmap = view.findViewById(R.id.btnViewMap);
        checkmap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MapsActivity.class);
                String lat1 = lat.getText().toString();
                String log1 = log.getText().toString();
                Log.e("Galeryyyyyyyyyyyyy: ",lat1);
                Log.e("Galeryyyyyyyyyyyyy: ",log1);
                // city1 = city.getText().toString();

                intent.putExtra("lat",lat1);
                intent.putExtra("log",log1);

               // intent.putExtra("city",city1);
                startActivity(intent);
            }
        });
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String latValue = lat.getText().toString();
                String logValue = log.getText().toString();
                String timeValue = time.getText().toString();
                String dateValue = date.getText().toString();

                String userId = firebaseAuth.getCurrentUser().getUid();

                // Create a JSON object with the data
                JSONObject jsonData = new JSONObject();
                try {
                    jsonData.put("Latitude", latValue);
                    jsonData.put("Longitude", logValue);
                    jsonData.put("Time", timeValue);
                    jsonData.put("Date", dateValue);
                } catch (JSONException e) {
                    Log.e("JSONError", "Error creating JSON object", e);
                }

                // Convert JSON object to byte array
                byte[] jsonDataBytes = jsonData.toString().getBytes();
                InputStream stream = new ByteArrayInputStream(jsonDataBytes);

                // Create a reference to the file in Firebase Storage
                StorageReference fileRef = storageRef.child("users/" + userId + "/Location" + "/data_" + System.currentTimeMillis() + ".json");

                // Upload the JSON data
                UploadTask uploadTask = fileRef.putStream(stream);
                uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                        fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(Uri uri) {
                                Log.d("Storage", "Data successfully uploaded: " + uri.toString());
                                Toast.makeText(getContext(), getString(R.string.Toastgps), Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.e("Storage", "Error getting download URL", e);
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("Storage", "Error uploading file", e);
                    }
                });
            }
        });
        return  view;
    }

}