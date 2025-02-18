package com.example.a_ghosty_tn.fragments;

import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.a_ghosty_tn.MyView;
import com.example.a_ghosty_tn.R;
import com.github.lzyzsd.circleprogress.ArcProgress;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.lang.reflect.Field;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link TempHumFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class TempHumFragment extends Fragment {
    TextView celsius,fahrn;
    String text = "C°";
    String text1 = "F°";
    Integer temp = null ;
    DatabaseReference databaseReference;
    private ArcProgress arcProgress;
    SpannableString content1 = new SpannableString(text);
    SpannableString content = new SpannableString(text1);
    MyView myView;
    TextView rainText;
    ImageView imgRain;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public TempHumFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment TempHumFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static TempHumFragment newInstance(String param1, String param2) {
        TempHumFragment fragment = new TempHumFragment();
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
        View view =  inflater.inflate(R.layout.fragment_temp_hum, container, false);
        celsius = view.findViewById(R.id.celsius);
        fahrn = view.findViewById(R.id.fahrenheit);
        myView = view.findViewById(R.id.my_view);
        imgRain = view.findViewById(R.id.imgRain);
        rainText = view.findViewById(R.id.TextRain);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("Sensor/DHT22");
        arcProgress = view.findViewById(R.id.arc_progress);
        arcProgress.setSuffixText("C°");
        setBottomText(arcProgress, "TEMP");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                temp = snapshot.child("Temp").getValue(Integer.class);
                Float hum = snapshot.child("Hum").getValue(Float.class);
                setProgressColorBasedOnTemperature(temp);
                celsius.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(selectingCelsius()){
                            int cels = fahrenheitToCelsius(arcProgress.getProgress());
                            arcProgress.setProgress(cels);
                            arcProgress.setMax(100);
                        }

                    }
                });

                fahrn.setOnClickListener(new View.OnClickListener() {
                    @Override                    public void onClick(View view) {
                        if(selectingFahrenheit()){
                            int feher = celsiusToFahrenheit(arcProgress.getProgress());
                            arcProgress.setProgress(feher);
                            arcProgress.setMax(212);
                        }

                    }
                });

                if(hum != null ){
                    myView.setColor("#ff0303");
                    myView.setProgress(hum);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("DATABASE ERROR", "onCancelled: "+ error.getMessage());
            }
        });
        scanRain();
        return view;
    }

    private void setBottomText(com.github.lzyzsd.circleprogress.ArcProgress arcProgress, String text) {
        try {
            // Use reflection to access the private field
            Field field = com.github.lzyzsd.circleprogress.ArcProgress.class.getDeclaredField("bottomText");
            field.setAccessible(true);
            field.set(arcProgress, text);

            // Trigger a redraw of the view
            arcProgress.invalidate();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private void setProgressColorBasedOnTemperature(int temperature) {

        if (temperature <= 20) {
            arcProgress.setFinishedStrokeColor(getResources().getColor(R.color.purple_700));
        } else if (temperature > 20 && temperature < 30) {
            arcProgress.setFinishedStrokeColor(getResources().getColor(android.R.color.holo_blue_light));
        } else if (temperature >= 30 && temperature <= 40) {
            arcProgress.setFinishedStrokeColor(getResources().getColor(android.R.color.holo_orange_light));
        } else if (temperature > 40 && temperature <= 50) {
            arcProgress.setFinishedStrokeColor(getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            arcProgress.setFinishedStrokeColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        arcProgress.setProgress(temperature);
    }


    public static int celsiusToFahrenheit(int celsius) {
        return (celsius * 9 / 5) + 32;
    }

    public static int fahrenheitToCelsius(int fahrenheit) {
        return (fahrenheit - 32) * 5 / 9;
    }

    public boolean selectingCelsius(){
        if(arcProgress.getSuffixText().equals("C°")){
            Toast.makeText(getContext(),getString(R.string.ToastCelcius),Toast.LENGTH_SHORT).show();
            return false;
        }
        else {
            UnderlineSpan[] underlines = content.getSpans(0, content.length(), UnderlineSpan.class);
            if (underlines.length > 0) {
                content.removeSpan(underlines[0]);
                content.setSpan(new ForegroundColorSpan(Color.GRAY), 0, text1.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                fahrn.setText(content);
            }
            content1.setSpan(new UnderlineSpan(), 0, text.length(), 0);
            content1.setSpan(new ForegroundColorSpan(Color.BLUE), 0, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            celsius.setText(content1);
            arcProgress.setSuffixText("C°");
            return true;
        }
    }

    public boolean selectingFahrenheit(){
        if (arcProgress.getSuffixText().equals("F°")){
            Toast.makeText(getContext(),getString(R.string.ToastFahernheit),Toast.LENGTH_SHORT).show();
            return false;
        }
        else {
            UnderlineSpan[] underlines = content1.getSpans(0, content1.length(), UnderlineSpan.class);
            if (underlines.length > 0) {
                content1.removeSpan(underlines[0]);
                content1.setSpan(new ForegroundColorSpan(Color.GRAY), 0, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                celsius.setText(content1);
            }
            content.setSpan(new UnderlineSpan(), 0, text1.length(), 0);
            content.setSpan(new ForegroundColorSpan(Color.BLUE), 0, text1.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            fahrn.setText(content);
            arcProgress.setSuffixText("F°");
            return true;
        }
    }

    public void scanRain(){
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference databaseReference = database.getReference("Sensor");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String rain = snapshot.child("RainSensor").getValue(String.class);
                    if (rain != null && getActivity() != null) {
                        if (rain.equals("no rain")) {
                            Glide.with(getContext()).load(R.drawable.no_rain).into(imgRain);
                            rainText.setText(getString(R.string.TextNoRain));
                        } else if (rain.equals("rain")) {
                            Glide.with(getContext()).load(R.drawable.rain).into(imgRain);
                            rainText.setText(getString(R.string.TextRain));
                        } else {
                            Glide.with(getContext()).load(R.drawable.heavyrain).into(imgRain);
                            rainText.setText(getString(R.string.TextHeavyRain));
                        }
                    } else {
                        Log.e("RAIN::", "RainSensor value is null");
                    }
                } else {
                    Log.e("RAIN::", "empty snapshot");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("RAIN::", "Database error", error.toException());
            }
        });
    }


}