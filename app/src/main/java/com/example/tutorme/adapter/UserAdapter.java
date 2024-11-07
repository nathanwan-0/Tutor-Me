package com.example.tutorme.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;

import java.util.List;
import java.util.Map;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<Map<String, String>> usersList;
    private OnUserClickListener onUserClickListener;

    public UserAdapter(Context context, List<Map<String, String>> usersList, OnUserClickListener onUserClickListener) {
        this.context = context;
        this.usersList = usersList;
        this.onUserClickListener = onUserClickListener;
    }

    @Override
    public UserViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(UserViewHolder holder, int position) {
        Map<String, String> user = usersList.get(position);

        // Bind the user's first and last name
        String fullName = user.get("firstName") + " " + user.get("lastName");
        holder.userNameTextView.setText(fullName);

        // Handle item click
        holder.itemView.setOnClickListener(v -> {
            onUserClickListener.onUserClick(user.get("userId"));
        });
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public interface OnUserClickListener {
        void onUserClick(String userId);
    }

    public class UserViewHolder extends RecyclerView.ViewHolder {

        TextView userNameTextView;

        public UserViewHolder(View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
        }
    }
}
