package com.example.a_ghosty_tn.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a_ghosty_tn.R;
import com.example.a_ghosty_tn.UserFolder;

import java.util.List;

public class UserAdapterFolder extends RecyclerView.Adapter<UserAdapterFolder.UserViewHolder> {

    private List<UserFolder> userList;
    private UserAdapterFolder.OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(UserFolder user);
    }

    public UserAdapterFolder(List<UserFolder> userList, UserAdapterFolder.OnItemClickListener onItemClickListener) {
        this.userList = userList;
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_folder_name, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserFolder user = userList.get(position);
        holder.username.setText(user.getUsername());
        holder.itemView.setOnClickListener(v -> onItemClickListener.onItemClick(user));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView username;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.usernameFolder);
        }
    }

}




