package com.example.tutorme.adapter;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.database.ApplicationManager;
import com.example.tutorme.profile.ChatFragment;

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
        String profileImageUrl = user.getOrDefault("profilePicturePath", null);


        holder.tutor_notification_button.setVisibility(View.GONE);

        if (profileImageUrl != null) {
            holder.userProfileImage.setImageURI(Uri.parse(profileImageUrl));
        }
        holder.ivMessageTutor.setOnClickListener(v -> {
            // Create a new ChatFragment
            ChatFragment chatFragment = new ChatFragment();

            // Pass the selected userId to ChatFragment
            Bundle bundle = new Bundle();
            String userId = user.get("userId"); // Get userId from the map
            bundle.putString("receiverUserId", userId); // Put userId as an argument
            chatFragment.setArguments(bundle);

            // Load ChatFragment using the context's support fragment manager
            Context context = holder.itemView.getContext();
            if (context instanceof AppCompatActivity) {
                AppCompatActivity activity = (AppCompatActivity) context;
                activity.getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, chatFragment)  // Replace the current fragment
                        .addToBackStack(null) // Optional, so we can go back to previous fragment
                        .commit();
            }
        });

        List<Integer> allAplications = ApplicationManager.getApplications();
        if (allAplications.contains(Integer.parseInt(user.get("userId")))) {
            holder.tutor_notification_button.setVisibility(View.VISIBLE);
        }
        holder.tutor_notification_button.setOnClickListener(v -> onUserClickListener.onUserClick(user));
        holder.userProfileImage.setOnClickListener(v -> onUserClickListener.onUserClick(user));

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
        ImageButton tutor_notification_button, ivMessageTutor, userProfileImage;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
            userProfileImage = itemView.findViewById(R.id.userProfileImage);
            tutor_notification_button = itemView.findViewById(R.id.tutor_notification_button);
            ivMessageTutor = itemView.findViewById(R.id.ivMessageTutor);
        }
    }
}
