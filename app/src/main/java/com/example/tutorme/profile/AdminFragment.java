package com.example.tutorme.profile;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.adapter.UserProfileAdapter;
import com.example.tutorme.database.ApplicationManager;
import com.example.tutorme.database.UserManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminFragment extends Fragment {

    private RecyclerView recyclerView;
    private View userDetailView;
    private View userListView;
    private TextView nameText, emailText, roleText, subjectsText;
    private UserProfileAdapter userAdapter;
    private List<Map<String, String>> usersList = new ArrayList<>();
    private ImageView profileImageView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_users_list, container, false);
        initializeViews(view);
        toggleViews(false);
        setupRecyclerView();
        return view;
    }

    /**
     * Initialize views and UI elements.
     *
     * @param view The root view for the fragment.
     */
    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.user_list_viewer);
        userDetailView = view.findViewById(R.id.user_detail_view);
        userListView = recyclerView;

        nameText = userDetailView.findViewById(R.id.nameText);
        emailText = userDetailView.findViewById(R.id.userEmail);
        roleText = userDetailView.findViewById(R.id.user_role_label);
        subjectsText = userDetailView.findViewById(R.id.user_subjects);
        profileImageView = view.findViewById(R.id.profilePicture);

    }

    /**
     * Setup RecyclerView with a linear layout manager and adapter.
     */
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        userAdapter = new UserProfileAdapter(usersList, this::showUserDetails);
        recyclerView.setAdapter(userAdapter);
        loadAllUsers();
    }

    /**
     * Loads all users from the database and updates the user adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadAllUsers() {
        List<Integer> allUsers = UserManager.getAllUsers();
        for (Integer userId : allUsers) {
            Map<String, String> user = UserManager.getUserById(userId);
            usersList.add(user);
        }
        if (userAdapter != null) {
            userAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Displays the user details in the detail view and hides the list view.
     *
     * @param user The user details to display.
     */
    private void showUserDetails(Map<String, String> user) {
        if (user == null) return;

        String fullName = user.get("firstName") + " " + user.get("lastName");
        String role = user.getOrDefault("role", "Unknown Role");
        String subject = "N/a";
        if (role.equals("1") || role.equals("2")) {
            String userId = user.getOrDefault("userId", null);
            subject = ApplicationManager.getQualifications(Integer.parseInt(userId))[1];
            subject = "Subjects: " + subject;
            subjectsText.setText(subject);
        }
        String profPic = user.getOrDefault("profPic", null);

        // Convert integer role to role name
        if (role.equals("1")) {
            role = "Tutor";
        } else if (role.equals("2")) {
            role = "Admin";
        } else {role = "Student";}
        role = "Role: " + role;

        // Populate user details
        nameText.setText(fullName);
        emailText.setText(user.getOrDefault("email", "Unknown Email"));
        roleText.setText(role);

        if (profPic != null) {
            profileImageView.setImageURI(Uri.parse(profPic));
        }

        // Toggle visibility
        toggleViews(true);

        // Set up the back button to return to the list view
        setupBackButton();
    }

    /**
     * Toggles between the user list view and the detail view.
     *
     * @param showDetail If true, shows the detail view; otherwise, shows the list view.
     */
    private void toggleViews(boolean showDetail) {
        userListView.setVisibility(showDetail ? View.GONE : View.VISIBLE);
        userDetailView.setVisibility(showDetail ? View.VISIBLE : View.GONE);
    }

    /**
     * Configures the back button to return to the user list view.
     */
    private void setupBackButton() {
        View backButton = userDetailView.findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> toggleViews(false));
    }
}
