package com.example.a_ghosty_tn;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyForegroundService extends Service {
    DatabaseReference databaseReference;
    private static final String PREF_FOREGROUND = "SERVICE_FOREGROUND";
    private static final String KEY_STATE_FOREGROUND = "state_foreground";
    private static final String FCM_TOKEN_PREF = "FCM_TOKEN";
    private static final String FCM_TOKEN_KEY = "fcm";
    private static final String NOTIF_PREF = "NOTIFICATION_SETTINGS";
    private static final String NOTIF_KEY = "notification";
    static boolean shouldRunService = true;
    Thread thread;
    private volatile boolean stopThread = false;
    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    FirebaseFirestore fstore = FirebaseFirestore.getInstance();
    String userID;
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        SharedPreferences sharedForeground = getSharedPreferences(PREF_FOREGROUND,MODE_PRIVATE);
        shouldRunService = Boolean.parseBoolean(sharedForeground.getString(KEY_STATE_FOREGROUND,""));
        SharedPreferences sharedPrefFCM = getSharedPreferences(FCM_TOKEN_PREF, MODE_PRIVATE);
        String fcmToken = sharedPrefFCM.getString(FCM_TOKEN_KEY, "");
        Log.e("shouldRunService::", String.valueOf(shouldRunService));
        if(shouldRunService){
            stopThread = false;
             thread = new Thread(new Runnable() {

                @Override
                public void run() {
                    while (!stopThread){
                        Log.e("shouldRunService::", String.valueOf(shouldRunService));
                        Log.e("Service ::","service is running");
                        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                        databaseReference = firebaseDatabase.getReference("Sensor");
                        gasTempAlert(fcmToken);
                        bodyAlert(fcmToken);
                        try{
                            thread.sleep(15000);
                        }catch (InterruptedException e){
                            e.printStackTrace();
                        }
                    }
                }
            }){

            };
             thread.start();


        final String channelID ="foreground service ID";
        NotificationChannel notificationChannel = new NotificationChannel(channelID,channelID, NotificationManager.IMPORTANCE_HIGH);
        getSystemService(NotificationManager.class).createNotificationChannel(notificationChannel);
        Notification.Builder notification = new Notification.Builder(this,channelID)
                .setContentText("Service is running")
                .setContentTitle("Service enabled")
                .setSmallIcon(R.drawable.ic_launcher_foreground);
        startForeground(1001,notification.build());
        }else {
            stopSelf();
            stopThread = true;
            if (thread != null) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public String fetchFromPref() {
        SharedPreferences sharedPrefNotif;
        sharedPrefNotif = getSharedPreferences(NOTIF_PREF, MODE_PRIVATE);
        return sharedPrefNotif.getString(NOTIF_KEY, "");
    }

    public void gasTempAlert(String fcmToken){
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String fireStatus = snapshot.child("flame").getValue(String.class);
                String gazStatus = snapshot.child("Gaz").getValue(String.class);
                if(fetchFromPref().equals("checked") && fireStatus.equals("flame detected")){
                    FCMsend.callNotif( fcmToken,"Fire Detected", "A fire has been detected!");
                }
                if(fetchFromPref().equals("checked") && gazStatus.equals("gaz detected")){
                    FCMsend.callNotif(fcmToken,"Gas Detected", "A Gas has been detected!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public void bodyAlert(String fcmToken){
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer currentBody = snapshot.child("CurrentBodyDetected").getValue(Integer.class);

                if(fetchFromPref().equals("checked") && currentBody == 1){
                    FCMsend.callNotif( fcmToken,"Body Detected", "A Body has been detected!");
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }




   /* public boolean isNetworkAvailable(){
        try{
            ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = null;
            if(manager != null){
                networkInfo = manager.getActiveNetworkInfo();
            }
            return networkInfo != null && networkInfo.isConnected();

        }catch (NullPointerException e){
            return false;
        }
    }*/

   /* public void checkState(){
        userID = firebaseAuth.getCurrentUser().getUid();
        if(!isNetworkAvailable()){
            DocumentReference documentReference = fstore.collection("users").document(userID);
            documentReference.update("status","offline");
        }

    }*/


}
