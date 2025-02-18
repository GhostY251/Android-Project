package com.example.a_ghosty_tn;

import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class Update extends AppCompatActivity {
    ImageView imageUpdate,arrow;
    EditText editName,editEmail;
    private Uri imagePath;
    private Bitmap imageToStore;
    Button btn_updt;
    private static final int PICK_IMAGE_REQUEST = 99;
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    FirebaseUser Fuser;
    private static final String SHARED_PREF_PROFILE = "myprof";
    private static final String KEY_PROFILE_USER = "username";
    private static final String KEY_PROFILE_EMAIL = "email";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);
        imageUpdate = findViewById(R.id.image_update);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        btn_updt = findViewById(R.id.btn_update);
        arrow = findViewById(R.id.backUpdatee);
        firebaseAuth = FirebaseAuth.getInstance();
        Fstore = FirebaseFirestore.getInstance();
        Fuser = firebaseAuth.getCurrentUser();
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREF_PROFILE, MODE_PRIVATE);
        String user = sharedPreferences.getString(KEY_PROFILE_USER,"");
        String email = sharedPreferences.getString(KEY_PROFILE_EMAIL,"");
        editName.setText(user);
        editEmail.setText(email);
        StorageReference profileRef = storageRef.child("users/"+firebaseAuth.getCurrentUser().getUid()+"/profile.jpg");
        profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                Picasso.get().load(uri).into(imageUpdate);
            }
        });
        imageUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choseImage();

            }
        });
        btn_updt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(editName.getText().toString().isEmpty() || editEmail.getText().toString().isEmpty()){
                    Toast.makeText(Update.this, "One or many fields are empty", Toast.LENGTH_SHORT).show();
                }
                final  String email = editEmail.getText().toString();
                Fuser.updateEmail(email).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        DocumentReference docRef = Fstore.collection("users").document(Fuser.getUid());
                        Map<String,Object> edited = new HashMap<>();
                        edited.put("email",email);
                        edited.put("username",editName.getText().toString());
                        docRef.update(edited).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                onBackPressed();
                            }
                        });
                    }
                });
            }
        });
        back(arrow);

    }

    public void choseImage() {
        try {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        try {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
                imagePath = data.getData();
                imageToStore = MediaStore.Images.Media.getBitmap(getContentResolver(), imagePath);
                imageUpdate.setImageBitmap(imageToStore);
                loadImageFromFirebaseStorage(imagePath);
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }

    private void loadImageFromFirebaseStorage(Uri imageUri) {
        // Get the reference to the image in Firebase Storage
        StorageReference fileRef = storageRef.child("users/" + firebaseAuth.getCurrentUser().getUid() + "/profile.jpg");
        // Download the image and set it to the ImageView using Picasso
        fileRef.putFile(imageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        Picasso.get().load(uri).into(imageUpdate);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("LOAD_IMAGE_FAILURE", "Failed to load image: " + e.getMessage());
                    }
                });
            }
        });

    }

    public void back(ImageView arrow) {
        arrow.setOnTouchListener((view, motionEvent) -> {
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    arrow.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.background_arrow));
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    arrow.setBackground(null);
                    break;
            }
            return false;
        });
        arrow.setOnClickListener(view -> onBackPressed());
    }
}