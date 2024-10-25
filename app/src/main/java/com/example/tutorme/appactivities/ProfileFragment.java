package com.example.tutorme.appactivities;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.useraccount.UserViewModel;

public class ProfileFragment extends Fragment {

    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    private String Phone, Email;
    private ImageView imageView;
    private DBHandler dbHandler;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_user_profile, container, false);

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        Log.d("ProfileFragment", "User Email: " + Email); // Log for debugging

        // Link the TextViews to their corresponding IDs
        textViewRole = view.findViewById(R.id.textView_Role);
        textViewName = view.findViewById(R.id.textView_show_full_name);
        textViewEmail = view.findViewById(R.id.textView_show_email);
        textViewPhone = view.findViewById(R.id.textView_show_mobile);
        dbHandler = new DBHandler(requireContext()); // Initialize dbHandler

        showUserProfile();

        return view;
    }

    private void showUserProfile() {
        String[] userInfo = dbHandler.getProfInfo(Email);
        String name = userInfo[0] + " " + userInfo[1];
        String role = userInfo[2];

        if (role == null) {
            role = "No Role Found";
        }
        if (name.trim().isEmpty()) {
            name = "No Name Found";
        }

        switch (role) {
            case "0":
                role = "Student";
                break;
            case "1":
                role = "Tutor";
                break;
            case "2":
                role = "Admin";
                break;
            default:
                role = "No Role Assigned";
                break;
        }

        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(Email);
        textViewPhone.setText("No number on record");
    }
}
