package com.example.a_ghosty_tn;


import static android.app.Activity.RESULT_OK;
import static android.content.ContentValues.TAG;
import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SettingsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SettingsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    LinearLayout btn_close, btn_lang;
    ImageView imageSettings, imageUpdate;
    TextView textSettings, textEmail;
    EditText editName, editEmail;
    AppCompatButton btn_edit;
    SwitchCompat snotif,snight;
    private Uri imagePath;
    private Bitmap imageToStore;
    private static final int PICK_IMAGE_REQUEST = 99;
    DBHelper db;
    Button btn_upd;
    SharedPreferences sharedPreferences,sharedPrefNotif;
    private static final String SHARED_PREF_PROFILE = "myprof";
    private static final String KEY_PROFILE_USER = "username";
    private static final String KEY_PROFILE_EMAIL = "email";
    private static final String KEY_PROFILE_ROLE = "role";
    private static final String KEY_IMAGE_URL = "imageUrl";
    private static final String SHARED_PREF_LANG_NAME = "LANG_pref";
    private static final String KEY_LANG_NAME = "LANG_name";
    private static final String LANGUAGE_PREF = "LANGUAGE_SETTINGS";
    private static final String LANGUAGE_KEY = "language";
    private static final String LANGUAGE_ITEM = "item";
    private static final String NOTIF_PREF = "NOTIFICATION_SETTINGS";
    private static final String NOTIF_KEY = "notification";
    private static final String PREF_FOREGROUND = "SERVICE_FOREGROUND";
    private static final String KEY_STATE_FOREGROUND = "state_foreground";
    private static final String SHARED_PREF_SPROFILE = "myprofS";
    private static final String KEY_SIMAGE_URL = "SimageUrl";
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();
    //private ActivityResultLauncher<Intent> imagePickerLauncher;
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    String userID;
    public SettingsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SettingsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SettingsFragment newInstance(String param1, String param2) {
        SettingsFragment fragment = new SettingsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    /*public static SettingsFragment newInstance(String receiveUser) {
        SettingsFragment fragment = new SettingsFragment();
        Bundle args = new Bundle();
        args.putString("receiveUser",receiveUser);
        fragment.setArguments(args);
        return fragment;
    }*/

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);

        }
        /*imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        imagePath = data.getData();
                        uploadImageToFirebase();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imagePath);
                            // Set the selected image to the ImageView in the dialog
                            imageSettings.setImageBitmap(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });*/



    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        imageSettings = view.findViewById(R.id.profileSettings);
        textSettings = view.findViewById(R.id.textSettings);
        textEmail = view.findViewById(R.id.textEmail);
        btn_close = view.findViewById(R.id.btnClose);
        btn_lang = view.findViewById(R.id.btn_lang);
        btn_edit = view.findViewById(R.id.edit_button);
        snotif = view.findViewById(R.id.switch_notif);
        firebaseAuth = FirebaseAuth.getInstance();
        Fstore = FirebaseFirestore.getInstance();
        userID = firebaseAuth.getCurrentUser().getUid();
        setProfileSettings();
        loadImageFromFirebaseStorage();
        snotif.setChecked(true);
        snotif.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(b){
                    String state = "checked";
                    SharedPreferences.Editor editor = requireActivity().getSharedPreferences(NOTIF_PREF,MODE_PRIVATE).edit();
                    editor.putString(NOTIF_KEY,state);
                    editor.apply();
                }else{
                    String state = "not checked";
                    SharedPreferences.Editor editor = requireActivity().getSharedPreferences(NOTIF_PREF,MODE_PRIVATE).edit();
                    editor.putString(NOTIF_KEY,state);
                    editor.apply();
                }
            }
        });

        btn_close.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        btn_close.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_back_white_focus));
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        btn_close.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_back_white10_20));
                        break;
                }
                return false;
            }


        });

        btn_lang.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        btn_lang.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_back_white_lang_after_touch));
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        btn_lang.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.round_back_white_lang));
                        break;
                }
                return false;
            }
        });
        btn_lang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLanguageDialog();
            }
        });

        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setTitle(getString(R.string.QuitAppTitle));
                builder.setMessage(getString(R.string.QuitAppContent));
                builder.setPositiveButton(getString(R.string.QuitAppYes), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        close();
                    }
                });
                builder.setNegativeButton(getString(R.string.QuitAppNo), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                AlertDialog alertDialog = builder.create();
                alertDialog.show();

            }
        });
        btn_edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getContext(),Update.class));

            }
        });
        String nameText = textSettings.getText().toString();
        SharedPreferences.Editor editor = requireActivity().getSharedPreferences(SHARED_PREF_LANG_NAME,MODE_PRIVATE).edit();
        editor.putString(KEY_LANG_NAME,nameText);
        editor.apply();
        Log.e("TESTTTT:::",nameText);
        /*imageSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choseImage();


            }
        });*/

        return view;
    }

    public void close() {
        sharedPreferences = requireActivity().getSharedPreferences(SHARED_PREF_PROFILE, MODE_PRIVATE);
        String state = sharedPreferences.getString(KEY_PROFILE_ROLE,"");
        // Ensure Firestore and FirebaseAuth are initialized
        if (firebaseAuth == null || Fstore == null) {
            Log.e("ERROR", "FirebaseAuth or Firestore not initialized");
            return;
        }

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e("ERROR", "No authenticated user");
            return;
        }
        Log.e("FETCHED STATE",state);
        userID = currentUser.getUid();
        DocumentReference documentReference = Fstore.collection("users").document(userID);
        Log.e("OPERATION", "Attempting to set status to offline for userID: " + userID);
            documentReference.update("status", "offline")
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Log.e("OPERATION", "Status set to offline successfully for userID: " + userID);
                            firebaseAuth.signOut();
                            stopForegroundService();

                            // Start MainActivity
                            Intent intent = new Intent(getContext(), LoginNormalUser.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);


                            Log.e("OPERATION", "User signed out and MainActivity started");
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("ERROR", "Failed to set status to offline for userID: " + userID + ". Error: " + e.getMessage());
                        }
                    });
            clearSpecificPreference(LANGUAGE_KEY);


    }


    private void stopForegroundService() {
        if(foregroundServiceRunning()){
            SharedPreferences.Editor editor = requireActivity().getSharedPreferences(PREF_FOREGROUND,MODE_PRIVATE).edit();
            editor.putString(KEY_STATE_FOREGROUND,"false");
            editor.apply();
            // Stop the foreground service
            NotificationManager notificationManager = (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.cancel(1001); // Replace 1001 with the notification ID used in the service
            Intent serviceIntent = new Intent(requireContext(),MyForegroundService.class);
            requireActivity().startForegroundService(serviceIntent);
            // Stop the service
            Intent stopServiceIntent = new Intent(requireContext(), MyForegroundService.class);
            requireActivity().stopService(stopServiceIntent);
        }

    }
    public boolean foregroundServiceRunning(){
        ActivityManager activityManager = (ActivityManager) requireActivity().getSystemService(Context.ACTIVITY_SERVICE);
        for(ActivityManager.RunningServiceInfo serviceInfo: activityManager.getRunningServices(Integer.MAX_VALUE)){
            if(MyForegroundService.class.getName().equals(serviceInfo.service.getClassName())){
                return true;
            }
        }
        return false;
    }


    @SuppressLint("Range")
    public void setProfileSettings() {

        // Retrieve data
        sharedPreferences = requireActivity().getSharedPreferences(SHARED_PREF_PROFILE, MODE_PRIVATE);
        String user =sharedPreferences.getString(KEY_PROFILE_USER,"");
        String email = sharedPreferences.getString(KEY_PROFILE_EMAIL,"");
        //String imageUrl = sharedPreferences.getString("imageUrl", "");

        textSettings.setText(user);
        textEmail.setText(email);
        //Glide.with(this).load(imageUrl).into(imageSettings);
        /*byte[] imageByte = cursor.getBlob(cursor.getColumnIndex(DBHelper.Table_Column_4_Photo));
        Bitmap bitmap = BitmapFactory.decodeByteArray(imageByte, 0, imageByte.length);
        imageSettings.setImageBitmap(bitmap);*/




    }

    /*@SuppressLint("Range")
    public void showUpdateCustomDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_update);


        dialog.show();
    }*/

    private void clearSpecificPreference(String key) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(LANGUAGE_PREF, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(key);
        editor.apply(); // or editor.commit();
    }

    public void showLanguageDialog() {
        final String[] listsItems = {"English","French"};
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(LANGUAGE_PREF,MODE_PRIVATE);
        int item = sharedPreferences.getInt("item",0);
        AlertDialog.Builder mBuilder = new AlertDialog.Builder(getContext());
        mBuilder.setTitle(getString(R.string.AlertLang));
        mBuilder.setSingleChoiceItems(listsItems, item, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if(i==0) {
                    setLanguage("en", 0);
                    requireActivity().recreate();
                }
                if(i==1) {
                    setLanguage("fr", 1);
                    requireActivity().recreate();
                }
                dialogInterface.dismiss();
            }
        });
        mBuilder.setNegativeButton(getString(R.string.LangClose), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        AlertDialog mDialog = mBuilder.create();
        mDialog.show();

    }
    public void setLanguage(String lang,int item){
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        requireActivity().getBaseContext().getResources().updateConfiguration(config,requireActivity().getBaseContext().getResources().getDisplayMetrics());
        //store lang
        SharedPreferences.Editor editor = requireActivity().getSharedPreferences(LANGUAGE_PREF,MODE_PRIVATE).edit();
        editor.putString(LANGUAGE_KEY,lang);
        editor.putInt(LANGUAGE_ITEM,item);
        editor.apply();
    }
    public void loadLang(){
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(LANGUAGE_PREF,MODE_PRIVATE);
        String language = sharedPreferences.getString(LANGUAGE_KEY,"en");
        int item = sharedPreferences.getInt(LANGUAGE_ITEM,0);
        setLanguage(language,item);
    }

   /* public void choseImage() {
        try {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            imagePickerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }*/


    private void uploadImageToFirebase() {
        if (imagePath != null) {
            final StorageReference fileRef = storageRef.child("users/" + firebaseAuth.getCurrentUser().getUid() + "/profile.jpg");
            fileRef.putFile(imagePath)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    Picasso.get().load(uri).into(imageSettings);

                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Log.e("UPLOAD_IMAGE_FAILURE", "Failed to get download URL: " + e.getMessage());
                                }
                            });
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("UPLOAD_IMAGE_FAILURE", "Failed to upload image: " + e.getMessage());
                        }
                    });
        }
    }




  private void loadImageFromFirebaseStorage() {
      StorageReference profileRef = storageRef.child("users/"+firebaseAuth.getCurrentUser().getUid()+"/profile.jpg");
      if(profileRef != null){
          profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
              @Override
              public void onSuccess(Uri uri) {
                  Picasso.get().load(uri).into(imageSettings);
              }
          });
      }
}






}


