package com.example.tutorme.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;

import java.util.List;
import java.util.Map;

public class UserProfileAdapter extends RecyclerView.Adapter<UserProfileAdapter.UserViewHolder> {

    private final List<Map<String, String>> usersList;
    private final OnUserClickListener onUserClickListener;

    public UserProfileAdapter(List<Map<String, String>> usersList, OnUserClickListener listener) {
        this.usersList = usersList;
        this.onUserClickListener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        Map<String, String> user = usersList.get(position);

        String fullName = user.get("firstName") + " " + user.get("lastName");

        holder.userNameTextView.setText(fullName);
        String profileImageUrl = user.get("profileImageUrl");


        holder.tutor_notification_button.setVisibility(View.GONE);

//        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
//            Picasso.get().load(profileImageUrl).into(holder.userProfileImage);
//        }
//        holder.ivMessageTutor.setOnClickListener(v -> onUserClickListener.onUserClick(user));

        holder.tutor_notification_button.setOnClickListener(v -> onUserClickListener.onUserClick(user));
        holder.itemView.setOnClickListener(v -> onUserClickListener.onUserClick(user));
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public interface OnUserClickListener {
        void onUserClick(Map<String, String> user);
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;
        ImageButton userProfileImage, tutor_notification_button, ivMessageTutor;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
            userProfileImage = itemView.findViewById(R.id.userProfileImage);
            tutor_notification_button = itemView.findViewById(R.id.tutor_notification_button);
            ivMessageTutor = itemView.findViewById(R.id.ivMessageTutor);
        }
    }
}
