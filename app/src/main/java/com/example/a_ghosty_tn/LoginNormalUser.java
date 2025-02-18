package com.example.a_ghosty_tn;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LoginNormalUser extends AppCompatActivity {

    EditText Lemail,Lpass;
    Button btn_log;
    ProgressBar progressBar;
    FirebaseAuth firebaseAuth;
    TextView reg_link,forgotPassLink;
    SharedPreferences sharedPreferences,sharedLangPref,sharedPrefFcm,sharedPrefLangName;
    String token;
    String rolefetch;
    private ImageView imageViewShowHidePwd;
    private boolean isPasswordVisible = false;
    private static final String SHARED_PREF_NAME = "mypref";
    private static final String KEY_NAME = "name";
    private static final String LANGUAGE_PREF = "LANGUAGE_SETTINGS";
    private static final String LANGUAGE_KEY = "language";
    private static final String FCM_TOKEN_PREF = "FCM_TOKEN";
    private static final String FCM_TOKEN_KEY = "fcm";
    private static final String SHARED_PREF_LANG_NAME = "LANG_pref";
    private static final String KEY_LANG_NAME = "LANG_name";
    private static final String PREF_FOREGROUND = "SERVICE_FOREGROUND";
    private static final String KEY_STATE_FOREGROUND = "state_foreground";
    private FirebaseDatabase database;
    private DatabaseReference databaseRef;
    String userID;
    FirebaseFirestore fStore;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_normal_user);
        FirebaseApp.initializeApp(this);
        firebaseAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME,MODE_PRIVATE);
        sharedLangPref = getSharedPreferences(LANGUAGE_PREF, MODE_PRIVATE);
        sharedPrefFcm = getSharedPreferences(FCM_TOKEN_PREF,MODE_PRIVATE);
        Lemail = (EditText) findViewById(R.id.user_editText_login_email);
        Lpass = (EditText) findViewById(R.id.user_editText_login_password);
        btn_log = (Button) findViewById(R.id.user_button_login);
        progressBar = findViewById(R.id.progressBar);
        imageViewShowHidePwd = findViewById(R.id.imageView_show_hide_pwd);
        String name = sharedPreferences.getString(KEY_NAME,null);
        String lang = sharedLangPref.getString(LANGUAGE_KEY,"en");
        Intent intent = getIntent();
        if (firebaseAuth.getCurrentUser() != null) {
            userID = firebaseAuth.getCurrentUser().getUid();
            DocumentReference documentReference = fStore.collection("users").document(userID);

            documentReference.get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                   /* DocumentSnapshot document = task.getResult();
                    rolefetch = document.getString("role");*/

                    documentReference.update("lastLoginTime", FieldValue.serverTimestamp(), "status", "online")
                                .addOnSuccessListener(unused -> checkState(userID));


                    if (!foregroundServiceRunning()) {
                        Intent serviceIntent = new Intent(getApplicationContext(), MyForegroundService.class);
                        startForegroundService(serviceIntent);
                        SharedPreferences.Editor editor = getSharedPreferences(PREF_FOREGROUND, MODE_PRIVATE).edit();
                        editor.putString(KEY_STATE_FOREGROUND, "true");
                        editor.apply();
                    }

                    navigateToNextActivity();
                    loadLang();
                }
            });
        }

        btn_log.setOnClickListener(v -> {
            String email = Lemail.getText().toString().trim();
            String pass = Lpass.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                Lemail.setError("Email is Required !");
                return;
            }

            if (TextUtils.isEmpty(pass)) {
                Lpass.setError("Password is Required !");
                return;
            }
            if (Lpass.length() < 6) {
                Lpass.setError("Password must be >= 6 Characters");
                return;
            }
            progressBar.setVisibility(View.VISIBLE);
            firebaseAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {

                    userID = firebaseAuth.getCurrentUser().getUid();
                    checkIfNormalUser(userID);
                } else {
                    View view2 = LayoutInflater.from(getApplicationContext()).inflate(R.layout.custom_toast2, null, false);
                    Toast toast2 = new Toast(getApplicationContext());
                    toast2.setView(view2);
                    toast2.setDuration(Toast.LENGTH_SHORT);
                    toast2.show();
                    progressBar.setVisibility(View.GONE);
                }
            });
        });
        btn_log.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        btn_log.setBackground(ContextCompat.getDrawable(getApplicationContext(),R.drawable.btn_reg_log_after_touch));
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        btn_log.setBackground(ContextCompat.getDrawable(getApplicationContext(),R.drawable.btn_reg_log));
                        break;

                }

                return false;
            }
        });

        database = FirebaseDatabase.getInstance();
        databaseRef = database.getReference("fcmToken");

        showHidePass();
    }

    private void checkIfNormalUser(String userID) {
        DocumentReference documentReference = fStore.collection("users").document(userID);
        documentReference.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String token = getDeviceToken();
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("DeviceToken", token);
                    updates.put("lastLoginTime", FieldValue.serverTimestamp());
                    updates.put("status", "online");
                    documentReference.update(updates).addOnSuccessListener(unused -> navigateToNextActivity())
                            .addOnFailureListener(e -> Log.e("Failed to update user info: ", e.getMessage()));
                    navigateToNextActivity();
                } else {
                    // User is not an admin
                    Toast.makeText(getApplicationContext(), "Access Denied. Normal users only.", Toast.LENGTH_SHORT).show();
                    firebaseAuth.signOut();
                }
                progressBar.setVisibility(View.GONE);
            } else {
                Toast.makeText(getApplicationContext(), "Failed to verify user role.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }


    private void navigateToNextActivity() {
        Intent intent = new Intent(getApplicationContext(), ListRobot.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        if (!foregroundServiceRunning()) {
            Intent serviceIntent = new Intent(getApplicationContext(), MyForegroundService.class);
            startForegroundService(serviceIntent);
            SharedPreferences.Editor editor = getSharedPreferences(PREF_FOREGROUND, MODE_PRIVATE).edit();
            editor.putString(KEY_STATE_FOREGROUND, "true");
            editor.apply();
        }
    }

    public void setLanguage(String lang,String name){
        sharedPrefLangName = getSharedPreferences(SHARED_PREF_LANG_NAME,MODE_PRIVATE);
        String user = sharedPrefLangName.getString(KEY_LANG_NAME,null);
        if(name.equals(user))
        {
            Locale locale = new Locale(lang);
            Locale.setDefault(locale);
            Configuration config = new Configuration();
            config.locale = locale;
            getBaseContext().getResources().updateConfiguration(config,getBaseContext().getResources().getDisplayMetrics());
        }
        else{
            Locale locale = new Locale("en");
            Locale.setDefault(locale);
            Configuration config = new Configuration();
            config.locale = locale;
            getBaseContext().getResources().updateConfiguration(config,getBaseContext().getResources().getDisplayMetrics());
        }


    }

    public void loadLang(){
        SharedPreferences sharedPreferences = getSharedPreferences(LANGUAGE_PREF,MODE_PRIVATE);
        String language = sharedPreferences.getString(LANGUAGE_KEY,"en");
        setLanguage(language);
    }

    public void setLanguage(String lang){

        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        getBaseContext().getResources().updateConfiguration(config,getBaseContext().getResources().getDisplayMetrics());

    }
    public boolean foregroundServiceRunning(){
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for(ActivityManager.RunningServiceInfo serviceInfo: activityManager.getRunningServices(Integer.MAX_VALUE)){
            if(MyForegroundService.class.getName().equals(serviceInfo.service.getClassName())){
                return true;
            }
        }
        return false;
    }

    public void resetPass() {
        forgotPassLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final EditText resetMail = new EditText(view.getContext());
                resetMail.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.edit_text_outline));

                final AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(view.getContext());
                passwordResetDialog.setTitle(getString(R.string.forgotPassDialogTitle));
                passwordResetDialog.setMessage(getString(R.string.forgotPassDialogMsg));
                passwordResetDialog.setView(resetMail);

                int desiredWidth = 200;
                ViewGroup.LayoutParams params = resetMail.getLayoutParams();
                if (params != null) {
                    params.width = desiredWidth;
                    resetMail.setLayoutParams(params);
                }

                passwordResetDialog.setPositiveButton(getString(R.string.QuitAppYes), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String mail = resetMail.getText().toString();
                        firebaseAuth.sendPasswordResetEmail(mail).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(getApplicationContext(), getString(R.string.forgotPassDialogToastSuccess), Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(getApplicationContext(), getString(R.string.forgotPassDialogToastFailed), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }).setNegativeButton(getString(R.string.QuitAppNo), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                });
                passwordResetDialog.create().show();
            }
        });
    }

    public String getDeviceToken(){
        SharedPreferences sharedPrefFCM = getSharedPreferences(FCM_TOKEN_PREF, MODE_PRIVATE);
        token = sharedPrefFCM.getString(FCM_TOKEN_KEY,"");
        return token;
    }

    public void checkState(String userID){
        DocumentReference documentReference = fStore.collection("users").document(userID);
        documentReference.update("status","online");
    }

    public void showHidePass(){
        imageViewShowHidePwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPasswordVisible) {
                    // Hide password
                    Lpass.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    imageViewShowHidePwd.setImageResource(R.drawable.ic_show_pwd); // Change to show icon
                } else {
                    // Show password
                    Lpass.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    imageViewShowHidePwd.setImageResource(R.drawable.ic_hide_pwd); // Change to hide icon
                }
                isPasswordVisible = !isPasswordVisible;
                // Move the cursor to the end of the text
                Lpass.setSelection(Lpass.getText().length());
            }
        });
    }
}