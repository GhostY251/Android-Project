package com.example.a_ghosty_tn.fragments;


import static android.content.Context.MODE_PRIVATE;

import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.a_ghosty_tn.FCMsend;
import com.example.a_ghosty_tn.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.IOException;
import okhttp3.Request;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FireGazFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FireGazFragment extends Fragment {
    TextView fire, gaz, mask;
    ImageView fireImage, gazImage, maskImage;
    DatabaseReference databaseReference;
    Handler blinkHandler = new Handler();
    SharedPreferences sharedPrefNotif;
    private static final String NOTIF_PREF = "NOTIFICATION_SETTINGS";
    private static final String NOTIF_KEY = "notification";
    private static final String FCM_TOKEN_PREF = "FCM_TOKEN";
    private static final String FCM_TOKEN_KEY = "fcm";
    private static final String FCM_SERVER_KEY = "AAAAyT-F44g:APA91bEuGVxCqlyDIkbVJ2ol4z63p8jDWWU71py6gDJ3kE-W7VdU3d_umMhzMMajO8V0Qn27KouLGOiaOTZO9TEZwPSE_EGCksTHN59FKhhdCbEtFTQor_8s1eXI9tFDHZdr5a86MnX5";
    private final String token = "cgWVtPkoRRW7Imul4eOXhO:APA91bH9eMQ3d4UuAhUlaGAO6hLtiHJcHcq_Sbbok82xh7RjZZl3-xyDv0B6DYM0IiMZoovodDfDWvSgiBFuAJDpEfSLohISIorKyvIJoeTt5eU80dkj89MR09PgrXdQ7C4UjQssirqv";
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String NOTIF_PREF_FOREGROUND = "NOTIFICATION_FOREGROUND";
    private static final String NOTIF_KEY_TITLE_FOREGROUND = "title_foreground";
    private static final String NOTIF_KEY_MESSAGE_FOREGROUND = "msg_foreground";
    private static final String NOTIF_KEY_STATUS_FOREGROUND = "Fstatus";
    SharedPreferences sharedPreferencesForeground;
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    String userID;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public FireGazFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FireGazFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static FireGazFragment newInstance(String param1, String param2) {
        FireGazFragment fragment = new FireGazFragment();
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
        View view = inflater.inflate(R.layout.fragment_fire_gaz, container, false);
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Sensor");
        firebaseAuth = FirebaseAuth.getInstance();
        Fstore = FirebaseFirestore.getInstance();
        userID = firebaseAuth.getCurrentUser().getUid();
        fire = view.findViewById(R.id.Text_fire_Status);
        gaz = view.findViewById(R.id.Text_gaz_Status);
        mask = view.findViewById(R.id.maskText);
        fireImage = view.findViewById(R.id.fireImage);
        gazImage = view.findViewById(R.id.GazImage);
        maskImage = view.findViewById(R.id.image_mask);
        SharedPreferences sharedPrefFCM = requireActivity().getSharedPreferences(FCM_TOKEN_PREF, MODE_PRIVATE);
        String fcmToken = sharedPrefFCM.getString(FCM_TOKEN_KEY, "");
        sharedPreferencesForeground = requireActivity().getSharedPreferences(NOTIF_PREF_FOREGROUND, MODE_PRIVATE);
        Runnable blinkRunnable = new Runnable() {
            boolean isVisible = true;

            @Override
            public void run() {

                if (isVisible) {
                    maskImage.setVisibility(View.VISIBLE);
                    mask.setVisibility(View.VISIBLE);
                } else {
                    maskImage.setVisibility(View.INVISIBLE);
                    mask.setVisibility(View.INVISIBLE);
                }
                isVisible = !isVisible;
                blinkHandler.postDelayed(this, 800); // Toggle every 500 milliseconds (adjust as needed)

            }
        };
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String fireStatus = snapshot.child("Flame").getValue(String.class);
                String gazStatus = snapshot.child("Gaz").getValue(String.class);

                if (fireStatus.equals("flame detected")) {
                    fireImage.setVisibility(View.VISIBLE);
                    fireImage.setAlpha(1.0f);
                    fire.setText(getString(R.string.FireD));
                    fire.setAllCaps(true);
                    fire.setTextColor(Color.RED);
                    if(fetchFromPref().equals("checked") && !userID.isEmpty()){
                        SharedPreferences.Editor editor = sharedPreferencesForeground.edit();
                        editor.putString(NOTIF_KEY_STATUS_FOREGROUND,"fire detected");
                        editor.putString(NOTIF_KEY_TITLE_FOREGROUND,"Fire Detected");
                        editor.putString(NOTIF_KEY_MESSAGE_FOREGROUND,"A fire has been detected!");
                        editor.apply();
                        FCMsend.callNotif( fcmToken,"Fire Detected", "A fire has been detected!");
                    }


                } else {
                    fireImage.setAlpha(0.4f);
                    fire.setText("No fire detected");
                    fire.setAllCaps(false);
                    fire.setTextColor(Color.GRAY);
                    SharedPreferences.Editor editor = sharedPreferencesForeground.edit();
                    editor.putString(NOTIF_KEY_STATUS_FOREGROUND,"not detected");
                    editor.apply();
                }
                if (gazStatus.equals("gaz detected") && !userID.isEmpty()) {
                    gazImage.setVisibility(View.VISIBLE);
                    gazImage.setAlpha(1.0f);
                    gaz.setText(getString(R.string.GazD));
                    gaz.setAllCaps(true);
                    gaz.setTextColor(Color.RED);
                    mask.setTextColor(Color.RED);
                    blinkHandler.post(blinkRunnable);
                    if(fetchFromPref().equals("checked")){
                        SharedPreferences.Editor editor = sharedPreferencesForeground.edit();
                        editor.putString(NOTIF_KEY_STATUS_FOREGROUND,"gas detected");
                        editor.putString(NOTIF_KEY_TITLE_FOREGROUND,"Gas Detected");
                        editor.putString(NOTIF_KEY_MESSAGE_FOREGROUND,"A gas has been detected!");
                        editor.apply();
                        FCMsend.callNotif(fcmToken ,"Gas Detected", "A Gas has been detected!");
                    }

                } else {
                    blinkHandler.removeCallbacks(blinkRunnable);
                    gazImage.setAlpha(0.4f);
                    gaz.setText("No gaz detected");
                    gaz.setAllCaps(false);
                    gaz.setTextColor(Color.GRAY);
                    maskImage.setVisibility(View.INVISIBLE);
                    mask.setVisibility(View.INVISIBLE);
                    SharedPreferences.Editor editor = sharedPreferencesForeground.edit();
                    editor.putString(NOTIF_KEY_STATUS_FOREGROUND,"not detected");
                    editor.apply();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Fire Activity::", "error: " + error.getDetails());
            }
        });

        return view;
    }



    public String fetchFromPref() {
        sharedPrefNotif = requireActivity().getSharedPreferences(NOTIF_PREF, MODE_PRIVATE);
        return sharedPrefNotif.getString(NOTIF_KEY, "");
    }
}