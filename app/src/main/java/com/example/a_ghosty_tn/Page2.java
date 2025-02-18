package com.example.a_ghosty_tn;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.android.volley.Header;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

public class Page2 extends AppCompatActivity {
    TextView emailProfile, userProfile, stateProfile;
    RoundedImageView imageuser;
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    String userID;
    ImageButton imageFolder;
    SharedPreferences sharedPreferences;
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();
    private static final String SHARED_PREF_PROFILE = "myprof";
    private static final String KEY_PROFILE_USER = "username";
    private static final String KEY_PROFILE_EMAIL = "email";
    private static final String KEY_PROFILE_ROLE = "role";
    private static final String KEY_IMAGE_URL = "imageUrl";
    @SuppressLint({"MissingInflatedId", "Range"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page2);
        firebaseAuth = FirebaseAuth.getInstance();
        Fstore = FirebaseFirestore.getInstance();
        userID = firebaseAuth.getCurrentUser().getUid();
        sharedPreferences = getSharedPreferences(SHARED_PREF_PROFILE, MODE_PRIVATE);
        final DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);
        findViewById(R.id.img_menu).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        NavigationView navigationView = findViewById(R.id.nav_layout);
        navigationView.setItemIconTintList(null);
        NavController navController = Navigation.findNavController(this, R.id.navHostFragment);
        NavigationUI.setupWithNavController(navigationView, navController);
        View headerView = navigationView.getHeaderView(0);
        emailProfile = headerView.findViewById(R.id.emailProfile);
        userProfile = headerView.findViewById(R.id.userProfile);
        imageuser = headerView.findViewById(R.id.imageProfile);

        imageFolder = findViewById(R.id.folderImage);
        DocumentReference documentReference = Fstore.collection("users").document(userID);
        documentReference.addSnapshotListener(this, new EventListener<DocumentSnapshot>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {

                if (value != null && value.exists()) {
                    userProfile.setText(value.getString("username"));
                    emailProfile.setText(value.getString("email"));
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(KEY_PROFILE_USER,userProfile.getText().toString()); // Storing both username and email separated by a comma
                    editor.putString(KEY_PROFILE_EMAIL,emailProfile.getText().toString());
                    editor.apply();
                    StorageReference profileRef = storageRef.child("users/"+firebaseAuth.getCurrentUser().getUid()+"/profile.jpg");
                    if(profileRef != null){
                        profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(Uri uri) {
                                Picasso.get().load(uri).into(imageuser);
                            }
                        });
                    }else {
                        Log.d("HomeActivity", "No such an image");
                    }


                } else {
                    Log.d("HomeActivity", "No such document");
                }
            }
        });

        imageFolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Page2.this,FoldeImage.class));
            }
        });



    }




    /*

    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(KEY_PROFILE_USER,userProfile.getText().toString()); // Storing both username and email separated by a comma
                    editor.putString(KEY_PROFILE_EMAIL,emailProfile.getText().toString());
                    editor.putString(KEY_PROFILE_STATE,stateProfile.getText().toString());

                    editor.apply();
     */
}
