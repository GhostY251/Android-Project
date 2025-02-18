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
import android.widget.TextView;

import com.example.a_ghosty_tn.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link BodyFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class BodyFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    Button btn_start;
    TextView textCurrentBody,textTotalBody;
    private boolean isButtonClicked = false;
    private DatabaseReference mDatabase;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public BodyFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment BodyFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static BodyFragment newInstance(String param1, String param2) {
        BodyFragment fragment = new BodyFragment();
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
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        mDatabase = firebaseDatabase.getReference("Sensor/MicrowaveSensor");

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_body, container, false);
        textCurrentBody = view.findViewById(R.id.currentBody);
        textTotalBody = view.findViewById(R.id.totalBody);
        btn_start = view.findViewById(R.id.btn_start_searching_body);
        setBtn();
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    Integer currentBody = snapshot.child("CurrentBodyDetected").getValue(Integer.class);
                    Integer totalBody = snapshot.child("TotalBodyDetected").getValue(Integer.class);
                    if (currentBody != null && totalBody != null) {
                        textCurrentBody.setText(String.valueOf(currentBody));
                        textTotalBody.setText(String.valueOf(totalBody));
                    } else {
                        Log.e("Bodyy:: ", "Data is missing or incomplete");
                        if (currentBody == null) {
                            textCurrentBody.setText("0"); // or some default value
                        }
                        if (totalBody == null) {
                            textTotalBody.setText("0"); // or some default value
                        }
                    }
                } else {
                    Log.e("Bodyy:: ","snapshot doesn't exist");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Body::: ",error.getMessage());
            }
        });
        btn_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAdded()) { // Ensure the fragment is attached
                    if (isButtonClicked) {
                        // Change UI to previous state
                        btn_start.setText(getString(R.string.btnStart));
                        btn_start.setTextColor(Color.BLACK);
                        btn_start.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_btn_start_searching_body));
                        sendStringToFirebase("Disactivate");
                    } else {
                        // Change UI to new state
                        btn_start.setText(getString(R.string.btnStop));
                        btn_start.setTextColor(Color.WHITE);
                        btn_start.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_btn_stop_searching_body));
                        sendStringToFirebase("Activate");
                    }
                    isButtonClicked = !isButtonClicked; // Toggle the state
                }
            }
        });


        return view;
    }

    public void setBtn() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isAdded()) { // Ensure the fragment is attached
                    String order = snapshot.child("order").getValue(String.class);
                    if (order != null && order.equals("Activate")) {
                        btn_start.setText(getString(R.string.btnStop));
                        btn_start.setTextColor(Color.WHITE);
                        btn_start.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_btn_stop_searching_body));
                    } else {
                        btn_start.setText(getString(R.string.btnStart));
                        btn_start.setTextColor(Color.BLACK);
                        btn_start.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_btn_start_searching_body));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }


    private void sendStringToFirebase(String value) {
        mDatabase.child("order").setValue(value);
    }
}