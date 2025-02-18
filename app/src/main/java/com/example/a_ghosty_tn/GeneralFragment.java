package com.example.a_ghosty_tn;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.github.lzyzsd.circleprogress.ArcProgress;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link GeneralFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class GeneralFragment extends Fragment {

    ImageView FrontLight1,FrontLight2,BackLight1,BackLight2;
    ArcProgress Engine1,Engine2;
    DatabaseReference databaseReference;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public GeneralFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment GeneralFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static GeneralFragment newInstance(String param1, String param2) {
        GeneralFragment fragment = new GeneralFragment();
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
        View view =  inflater.inflate(R.layout.fragment_general, container, false);
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Robot");
        FrontLight1 = view.findViewById(R.id.front_lamp1);
        FrontLight2 = view.findViewById(R.id.front_lamp2);
        BackLight1 = view.findViewById(R.id.back_lamp1);
        BackLight2 = view.findViewById(R.id.back_lamp2);
        Engine1 = view.findViewById(R.id.wheel1);
        Engine2 = view.findViewById(R.id.wheel2);
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    String frontLight1 = snapshot.child("FrontLight1").getValue(String.class);
                    String frontLight2 = snapshot.child("FrontLight2").getValue(String.class);
                    String backLight1 = snapshot.child("BackLight1").getValue(String.class);
                    String backLight2 = snapshot.child("BackLight2").getValue(String.class);
                    Integer enginge1 = snapshot.child("Engine1").getValue(Integer.class);
                    Integer enginge2 = snapshot.child("Engine2").getValue(Integer.class);
                    if(frontLight1.equals("no light")){
                        Glide.with(getContext()).load(R.drawable.light_off).into(FrontLight1);
                    }else {
                        Glide.with(getContext()).load(R.drawable.light_on).into(FrontLight1);
                    }
                    if(frontLight2.equals("no light")){
                        Glide.with(getContext()).load(R.drawable.light_off).into(FrontLight2);
                    }else {
                        Glide.with(getContext()).load(R.drawable.light_on).into(FrontLight2);
                    }
                    if(backLight1.equals("no light")){
                        Glide.with(getContext()).load(R.drawable.light_off).into(BackLight1);
                    }else {
                        Glide.with(getContext()).load(R.drawable.light_on).into(BackLight1);
                    }
                    if(backLight2.equals("no light")){
                        Glide.with(getContext()).load(R.drawable.light_off).into(BackLight2);
                    }else {
                        Glide.with(getContext()).load(R.drawable.light_on).into(BackLight2);
                    }
                    if(enginge1 != null || enginge2 != null){
                        Engine1.setProgress(enginge1);
                        Engine2.setProgress(enginge2);
                    }else {
                        Toast.makeText(getContext(), "RPM Engines null", Toast.LENGTH_SHORT).show();
                    }

                }else {
                    Toast.makeText(getContext(), "NO FETCHED", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        return view;
    }
}