package com.example.a_ghosty_tn;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.ImageView;

import com.example.a_ghosty_tn.adapter.UserAdapterFolder;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class FoldeImage extends AppCompatActivity {
    ImageView arrow;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folde_image);
        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();
        arrow = findViewById(R.id.backFolder);
        back(arrow);
        showUsers();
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


    public void showUsers() {

        RecyclerView recyclerView = findViewById(R.id.recycler_folder);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            mFirestore.collection("users").get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                List<UserFolder> userList = new ArrayList<>();
                                for (QueryDocumentSnapshot documentSnapshot : task.getResult()) {
                                    String name = documentSnapshot.getString("username");
                                    userList.add(new UserFolder(name));
                                }

                                UserAdapterFolder adapter = new UserAdapterFolder(userList, user -> {
                                    startActivity(new Intent(FoldeImage.this,DataFolder.class));
                                });

                                recyclerView.setAdapter(adapter);
                            }
                        }
                    });
        }


    }
}