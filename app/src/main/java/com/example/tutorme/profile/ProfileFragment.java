package com.example.tutorme.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.account.LoginActivity;
import com.example.tutorme.account.adminActivity;
import com.example.tutorme.database.DBHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ProfileFragment extends Fragment {

    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    public String Phone, Email;
    private ImageView imageView;
    private DBHandler dbHandler;
    private Button applyButton, logoutButton, adminButton;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        if (Email == null) {
            UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
            Log.d("ProfileFragment", "OKI");
            Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        }
        Log.d("ProfileFragment", "User Email: " + Email); // Log for debugging

        // Link the TextViews to their corresponding IDs
        textViewRole = view.findViewById(R.id.textView_Role);
        textViewName = view.findViewById(R.id.textView_show_full_name);
        textViewEmail = view.findViewById(R.id.textView_show_email);
        textViewPhone = view.findViewById(R.id.textView_show_mobile);

        logoutButton = view.findViewById(R.id.logoutButton);
        adminButton = view.findViewById(R.id.view_admin);

        applyButton = view.findViewById(R.id.applyButton);

        dbHandler = new DBHandler(getContext());


        showUserProfile();
        logoutbutton();
        adminactivity();


        return view;
    }

    private void showUserProfile() {
        String[] userInfo = dbHandler.getProfInfo(Email);
        int userid = Integer.parseInt(userInfo[0]);
        String strUserid = userInfo[0];
        String name = userInfo[1] + " " + userInfo[2];
        String role = userInfo[3];
        int numRole = Integer.parseInt(role);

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

        if (numRole == 0) {
            applyButton.setVisibility(View.VISIBLE);
            adminButton.setVisibility(View.GONE);

            applyButton.setOnClickListener(view ->{
                dbHandler.addNewApplication(userid);
                Toast.makeText(getContext(), "Applied Successfully", Toast.LENGTH_SHORT).show();
            });
        } else if (numRole == 2) {
            //applicationsHandler();
            //permissionsHandler();
        }
        else {
            adminButton.setVisibility(View.GONE);
            applyButton.setVisibility(View.GONE);

        }


        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(Email);
        textViewPhone.setText("No number on record");
    }

    private void logoutbutton(){
        logoutButton.setOnClickListener(view ->{
            Intent intent = new Intent(getContext(), LoginActivity.class );
            startActivity(intent);
        });

    }

    private void adminactivity(){
        adminButton.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), adminActivity.class);
            intent.putExtra("Email", Email);
            startActivity(intent);
        });

    }

}
