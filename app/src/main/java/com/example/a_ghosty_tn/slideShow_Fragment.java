package com.example.a_ghosty_tn;

import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class slideShow_Fragment extends Fragment {

    DatabaseReference databaseReference;
    LineChart lineChartAccel, lineChartGyro;
    private List<Double> xValues = new ArrayList<>();
    private List<Double> yValues = new ArrayList<>();
    private List<Double> zValues = new ArrayList<>();
    private List<Double> gxValues = new ArrayList<>();
    private List<Double> gyValues = new ArrayList<>();
    private List<Double> gzValues = new ArrayList<>();

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    public slideShow_Fragment() {
        // Required empty public constructor
    }

    public static slideShow_Fragment newInstance(String param1, String param2) {
        slideShow_Fragment fragment = new slideShow_Fragment();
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
        if (FirebaseApp.getApps(getActivity()).isEmpty()) {
            FirebaseApp.initializeApp(getActivity());
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("Sensor/mpu6050_data");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_slide_show_, container, false);

        lineChartAccel = view.findViewById(R.id.lineChartAccel);
        lineChartGyro = view.findViewById(R.id.lineChartGyro);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                updateChart(dataSnapshot);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Firebase Error", databaseError.getDetails());
            }
        });

        return view;
    }

    private void updateChart(DataSnapshot dataSnapshot) {
        if (dataSnapshot.hasChild("accel_x") && dataSnapshot.hasChild("accel_y") && dataSnapshot.hasChild("accel_z")
                && dataSnapshot.hasChild("GyroX") && dataSnapshot.hasChild("GyroY") && dataSnapshot.hasChild("GyroZ")) {
            Double x = dataSnapshot.child("accel_x").getValue(Double.class);
            Double y = dataSnapshot.child("accel_y").getValue(Double.class);
            Double z = dataSnapshot.child("accel_z").getValue(Double.class);

            Double Gx = dataSnapshot.child("GyroX").getValue(Double.class);
            Double Gy = dataSnapshot.child("GyroY").getValue(Double.class);
            Double Gz = dataSnapshot.child("GyroZ").getValue(Double.class);

            if (x != null && y != null && z != null && Gx != null && Gy != null && Gz != null) {
                xValues.add(x);
                yValues.add(y);
                zValues.add(z);
                gxValues.add(Gx);
                gyValues.add(Gy);
                gzValues.add(Gz);
                updateChartWithData();
            } else {
                Log.e("FirebaseData", "One or more values are null");
            }
        }
    }

    private void updateChartWithData() {
        LineDataSet dataSetX = new LineDataSet(getEntries(xValues), "X Axis");
        dataSetX.setColor(Color.RED);
        LineDataSet dataSetY = new LineDataSet(getEntries(yValues), "Y Axis");
        dataSetY.setColor(Color.BLUE);
        LineDataSet dataSetZ = new LineDataSet(getEntries(zValues), "Z Axis");
        dataSetZ.setColor(Color.GREEN);

        LineData lineDataAccel = new LineData(dataSetX, dataSetY, dataSetZ);
        lineChartAccel.setData(lineDataAccel);

        XAxis xAxisAccel = lineChartAccel.getXAxis();
        xAxisAccel.setGranularity(1f);
        xAxisAccel.setGranularityEnabled(true);

        YAxis yAxisAccel = lineChartAccel.getAxisLeft();
        yAxisAccel.setGranularity(1f);
        yAxisAccel.setGranularityEnabled(true);

        lineChartAccel.invalidate();

        LineDataSet dataSetGx = new LineDataSet(getEntries(gxValues), "Gx Axis");
        dataSetGx.setColor(Color.RED);
        LineDataSet dataSetGy = new LineDataSet(getEntries(gyValues), "Gy Axis");
        dataSetGy.setColor(Color.BLUE);
        LineDataSet dataSetGz = new LineDataSet(getEntries(gzValues), "Gz Axis");
        dataSetGz.setColor(Color.GREEN);

        LineData lineDataGyro = new LineData(dataSetGx, dataSetGy, dataSetGz);
        lineChartGyro.setData(lineDataGyro);

        XAxis xAxisGyro = lineChartGyro.getXAxis();
        xAxisGyro.setGranularity(1f);
        xAxisGyro.setGranularityEnabled(true);

        YAxis yAxisGyro = lineChartGyro.getAxisLeft();
        yAxisGyro.setGranularity(1f);
        yAxisGyro.setGranularityEnabled(true);

        lineChartGyro.invalidate();
    }

    private List<Entry> getEntries(List<Double> values) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            entries.add(new Entry(i, values.get(i).floatValue()));
        }
        return entries;
    }
}
