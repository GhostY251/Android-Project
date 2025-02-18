package com.example.a_ghosty_tn.fragments;

import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.a_ghosty_tn.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ShakingsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ShakingsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    DatabaseReference databaseReference;

    TextView xAxis,yAxis,zAxis,textWarn;
    ImageView imgWarn;
    Button btn;
    private boolean isButtonClicked = false;
    public ShakingsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ShakingsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ShakingsFragment newInstance(String param1, String param2) {
        ShakingsFragment fragment = new ShakingsFragment();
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
        View view = inflater.inflate(R.layout.fragment_shakings, container, false);
        xAxis = view.findViewById(R.id.Xaxis);
        yAxis = view.findViewById(R.id.Yaxis);
        zAxis = view.findViewById(R.id.Zaxis);
        btn = view.findViewById(R.id.btn_shakings);
        imgWarn = view.findViewById(R.id.warningImg);
        textWarn = view.findViewById(R.id.textWarn);
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Sensor/mpu6050_data");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    Double accel_x = snapshot.child("accel_x").getValue(Double.class);
                    Double accel_y = snapshot.child("accel_y").getValue(Double.class);
                    Double accel_z = snapshot.child("accel_z").getValue(Double.class);
                    xAxis.setText(String.valueOf(accel_x));
                    yAxis.setText(String.valueOf(accel_y));
                    zAxis.setText(String.valueOf(accel_z));
                }else{
                    Log.e("ERROR SHAKING ::","snapshot doesn't exist");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        clicked();
        return view;
    }

    public void clicked(){
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isButtonClicked){
                    btn.setBackground(ContextCompat.getDrawable(getContext(),R.drawable.rounded_btn_stop_monitor_shakings));
                    btn.setText(getString(R.string.btnStop));
                    btn.setTextColor(Color.WHITE);
                    imgWarn.setVisibility(View.INVISIBLE);
                    textWarn.setVisibility(View.INVISIBLE);
                    sendStringToFirebase("Activate");
                }
                else {
                    btn.setBackground(ContextCompat.getDrawable(getContext(),R.drawable.rounded_btn_start_monitor_shakings));
                    btn.setText(getString(R.string.btnStart));
                    btn.setTextColor(Color.BLACK);
                    imgWarn.setVisibility(View.VISIBLE);
                    textWarn.setVisibility(View.VISIBLE);
                    sendStringToFirebase("Disactivate");
                }
                isButtonClicked = !isButtonClicked;
            }

        });

    }

    private void sendStringToFirebase(String value) {
        databaseReference.child("order").setValue(value);
    }

}