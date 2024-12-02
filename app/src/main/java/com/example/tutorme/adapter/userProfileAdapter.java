package com.example.tutorme.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;

import java.util.List;
import java.util.Map;


public class userProfileAdapter extends RecyclerView.Adapter<userProfileAdapter.UserViewHolder> {

    private final Context context;
    private final List<Map<String, String>> usersList;
    private final OnUserClickListener onUserClickListener;

    public userProfileAdapter(Context context, List<Map<String, String>> usersList, OnUserClickListener listener) {
        this.context = context;
        this.usersList = usersList;
        this.onUserClickListener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        Map<String, String> user = usersList.get(position);
        String userName = user.get("name");
        String userId = user.get("id");

        holder.userNameTextView.setText(userName);
        holder.itemView.setOnClickListener(v -> onUserClickListener.onUserClick(userId));
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public interface OnUserClickListener {
        void onUserClick(String userId);
    }

    // Define ViewHolder as a static inner class
    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
        }
    }
}