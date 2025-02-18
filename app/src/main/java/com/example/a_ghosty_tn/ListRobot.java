package com.example.a_ghosty_tn;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.a_ghosty_tn.adapter.RobotAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListRobot extends AppCompatActivity implements RobotAdapter.OnRobotClickListener {
    private RecyclerView recyclerView;
    private RobotAdapter robotAdapter;
    private List<Robot> robotList = new ArrayList<>();
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String userEmail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_robot);
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        userEmail = auth.getCurrentUser().getEmail();
        recyclerView = findViewById(R.id.recycler_robot);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        robotAdapter = new RobotAdapter(this, robotList, R.drawable.robot, this);
        recyclerView.setAdapter(robotAdapter);


        loadRobotsFromFirestore(userEmail);
    }

    private void loadRobotsFromFirestore(String userEmail) {
        DocumentReference robotDocRef = firestore.collection("robots").document(userEmail);
        robotDocRef.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot doc, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e("error::", error.getMessage());
                    return;
                }
                if (doc != null && doc.exists()) {
                    List<Robot> robots = new ArrayList<>();
                    // Assuming the document contains a list of robots, e.g., a map or an array
                    // Adjust the below line to match your data structure
                    robots.add(new Robot(doc.getString("ID"), doc.getString("name"), doc.getString("status")));
                    robotAdapter.updateRobotList(robots);
                } else {
                    Log.e("error::", "No robots found for this user");
                }
            }
        });
    }



    @Override
    public void onRobotClick(Robot robot) {
        if ("offline".equals(robot.getStatus()) || "in maintenance".equals(robot.getStatus())) {
            Toast.makeText(this, getString(R.string.toastAccessRobot), Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, Page2.class);
            startActivity(intent);
        }
    }
}