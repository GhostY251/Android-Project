package com.example.a_ghosty_tn;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a_ghosty_tn.adapter.UserAdapterList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class Lists extends AppCompatActivity implements UserAdapterList.OnUserDeleteClickListener {
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    private RecyclerView recyclerView;
    private UserAdapterList userAdapter;
    private List<UserList> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lists);
        mAuth = FirebaseAuth.getInstance();

        // Initialize Firestore
        mFirestore = FirebaseFirestore.getInstance();
        ImageView arrow = findViewById(R.id.backSett);
        recyclerView = findViewById(R.id.recycler_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userList = new ArrayList<>();
        userAdapter = new UserAdapterList(this, userList, this);
        recyclerView.setAdapter(userAdapter);
        fetchUsers();
        back(arrow);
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

    private void fetchUsers() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            mFirestore.collection("users")
                    .whereEqualTo("role", "Normal user")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot document : task.getResult()) {
                                UserList user = document.toObject(UserList.class);
                                if (user != null) {
                                    user.setUid(document.getId());
                                    fetchUserProfileImage(user);
                                }
                            }
                        } else {
                            Log.w("FirestoreError", "Error getting documents.", task.getException());
                        }
                    });
        }
    }

    private void fetchUserProfileImage(UserList user) {
        StorageReference profileRef = FirebaseStorage.getInstance().getReference()
                .child("users/" + user.getUid() + "/profile.jpg");

        profileRef.getDownloadUrl().addOnSuccessListener(uri -> {
            user.setImageUrl(uri.toString());
            userList.add(user);
            userAdapter.notifyDataSetChanged();
        }).addOnFailureListener(exception -> {
            Log.w("StorageError", "Error getting profile image URL.", exception);
            userList.add(user);
            userAdapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onUserDeleteClick(UserList user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete this user?")
                .setPositiveButton("Yes", (dialog, which) -> deleteUser(user))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteUser(UserList user) {
        String userId = user.getUid();
        String imageUrl = user.getImageUrl();

        // Delete user from Firestore
        mFirestore.collection("users").document(userId).delete()
                .addOnSuccessListener(aVoid -> {
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        // Delete user profile image from Firebase Storage
                        StorageReference profileRef = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);
                        profileRef.delete().addOnSuccessListener(aVoid1 -> {
                            // Notify user deletion success
                            Toast.makeText(Lists.this, "User deleted successfully.", Toast.LENGTH_SHORT).show();
                            userList.removeIf(u -> u.getUid().equals(userId));
                            userAdapter.notifyDataSetChanged();
                        }).addOnFailureListener(e -> {
                            Log.e("StorageError", "Error deleting profile image from Firebase Storage", e);
                            Toast.makeText(Lists.this, "Error deleting profile image. User document deleted.", Toast.LENGTH_SHORT).show();
                            userList.removeIf(u -> u.getUid().equals(userId));
                            userAdapter.notifyDataSetChanged();
                        });
                    } else {
                        // Notify user deletion success
                        Toast.makeText(Lists.this, "User deleted successfully.", Toast.LENGTH_SHORT).show();
                        userList.removeIf(u -> u.getUid().equals(userId));
                        userAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Log.e("FirestoreError", "Error deleting user from Firestore", e));
    }


   /* private void deleteUserFromAuth(String userId) {
        FirebaseAuth.getInstance().getApp().
                .addOnCompleteListener(deleteTask -> {
                    if (deleteTask.isSuccessful()) {
                        Toast.makeText(Lists.this, "User deleted successfully.", Toast.LENGTH_SHORT).show();
                        userList.removeIf(user -> user.getUid().equals(userId));
                        userAdapter.notifyDataSetChanged();
                    } else {
                        Log.e("AuthError", "Error deleting user from authentication", deleteTask.getException());
                    }
                });
    }*/
}
