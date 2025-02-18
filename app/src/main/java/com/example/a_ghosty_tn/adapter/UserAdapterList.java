package com.example.a_ghosty_tn.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a_ghosty_tn.R;
import com.example.a_ghosty_tn.UserList;
import com.google.firebase.Timestamp;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class UserAdapterList extends RecyclerView.Adapter<UserAdapterList.UserListViewHolder> {

    private List<UserList> userList;
    private Context context;
    private OnUserDeleteClickListener onUserDeleteClickListener;

    public interface OnUserDeleteClickListener {
        void onUserDeleteClick(UserList user);
    }

    public UserAdapterList(Context context, List<UserList> userList, OnUserDeleteClickListener onUserDeleteClickListener) {
        this.context = context;
        this.userList = userList;
        this.onUserDeleteClickListener = onUserDeleteClickListener;
    }

    @NonNull
    @Override
    public UserListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item, parent, false);
        return new UserListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserListViewHolder holder, int position) {
        UserList user = userList.get(position);
        holder.username.setText(user.getUsername());
        holder.email.setText(user.getEmail());
        holder.phoneNumber.setText(user.getPhone());
        Timestamp lastLoginTimestamp = user.getLastLoginTime();
        if (lastLoginTimestamp != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm:ss", Locale.getDefault());
            String lastLoginTimeString = sdf.format(lastLoginTimestamp.toDate());
            holder.lastLogin.setText(lastLoginTimeString);
        } else {
            holder.lastLogin.setText("N/A");
        }

        if ("online".equals(user.getStatus())) {
            holder.container.setBackground(ContextCompat.getDrawable(context, R.drawable.rounder_list_item_active));
        } else {
            holder.container.setBackground(ContextCompat.getDrawable(context, R.drawable.rounder_list_item_offline));
        }

        if (user.getImageUrl() != null && !user.getImageUrl().isEmpty()) {
            Picasso.get().load(user.getImageUrl()).into(holder.imageProfile);
        } else {
            holder.imageProfile.setImageResource(R.drawable.no_profile_pic); // Default image
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (holder.deleteButton.getVisibility() == View.GONE) {
                holder.deleteButton.setVisibility(View.VISIBLE);
            } else {
                holder.deleteButton.setVisibility(View.GONE);
            }
            return true;
        });

        holder.deleteButton.setOnClickListener(v -> onUserDeleteClickListener.onUserDeleteClick(user));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserListViewHolder extends RecyclerView.ViewHolder {
        TextView username, email, phoneNumber, lastLogin;
        RoundedImageView imageProfile;
        LinearLayout container;
        Button deleteButton;

        public UserListViewHolder(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.item_text_username);
            email = itemView.findViewById(R.id.item_text_email);
            phoneNumber = itemView.findViewById(R.id.item_text_phoneNumber);
            lastLogin = itemView.findViewById(R.id.item_text_lastLogin);
            imageProfile = itemView.findViewById(R.id.item_imageProfile);
            container = itemView.findViewById(R.id.user_item_container);
            deleteButton = itemView.findViewById(R.id.btn_delete_user);
        }
    }
}
