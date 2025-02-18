package com.example.a_ghosty_tn.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a_ghosty_tn.R;
import com.example.a_ghosty_tn.Robot;
import com.example.a_ghosty_tn.UserList;
import com.makeramen.roundedimageview.RoundedImageView;
import java.util.List;

public class RobotAdapter extends RecyclerView.Adapter<RobotAdapter.RobotViewHolder> {
    private Context context;
    private List<Robot> robotList;
    private int imageResource; // Added image resource field
    private OnRobotClickListener onRobotClickListener;
    public interface OnRobotClickListener {
        void onRobotClick(Robot robot);
    }

    public RobotAdapter(Context context, List<Robot> robotList, int imageResource,RobotAdapter.OnRobotClickListener onRobotClickListener) {
        this.context = context;
        this.robotList = robotList;
        this.imageResource = imageResource;
        this.onRobotClickListener = onRobotClickListener;
    }

    @NonNull
    @Override
    public RobotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_robot, parent, false);
        return new RobotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RobotViewHolder holder, int position) {
        Robot robot = robotList.get(position);
        holder.robotId.setText(robot.getID());
        holder.robotName.setText(robot.getName());
        holder.robotStatus.setText(robot.getStatus());
        holder.itemView.setOnClickListener(view -> onRobotClickListener.onRobotClick(robot));
        holder.imgRobot.setImageResource(imageResource); // Set fixed image resource
        String Srobot = robot.getStatus();
        if (Srobot != null) {
            switch (Srobot) {
                case "offline":
                    holder.robotStatus.setTextColor(Color.RED);
                    break;
                case "online":
                    holder.robotStatus.setTextColor(Color.GREEN);
                    break;
                case "maintenance":
                    holder.robotStatus.setTextColor(Color.YELLOW);
                    break;
                default:
                    holder.robotStatus.setTextColor(Color.BLACK);
                    break;
            }
        } else {
            holder.robotStatus.setTextColor(Color.BLACK);
        }
    }

    @Override
    public int getItemCount() {
        return robotList.size();
    }

    public void updateRobotList(List<Robot> newRobotList) {
        this.robotList = newRobotList;
        notifyDataSetChanged();
    }

    public static class RobotViewHolder extends RecyclerView.ViewHolder {
        TextView robotId,robotName, robotStatus;
        RoundedImageView imgRobot;

        public RobotViewHolder(@NonNull View itemView) {
            super(itemView);
            robotId = itemView.findViewById(R.id.robot_id);
            robotName = itemView.findViewById(R.id.robot_name);
            robotStatus = itemView.findViewById(R.id.robot_status);
            imgRobot = itemView.findViewById(R.id.imgRobot);
        }
    }
}
