package com.example.tutorme.appactivities;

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
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.useraccount.UserViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ProfileFragment extends Fragment {

    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    private String Phone, Email;
    private ImageView imageView;
    private DBHandler dbHandler;
    private Button applyButton, viewApplicationsButton, approveApplication, denyApplication, closeApplications;
    private Button changeRole, closeUsers, confirmChange, deleteUser;
    private List<Integer> applicationsList, usersList, roleList;
    private Spinner tutorApplications, usersSpinner, roleSpinner;
    private Integer applicantId, changedUser, roleChosen;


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
        applyButton = view.findViewById(R.id.applyButton);
        viewApplicationsButton = view.findViewById(R.id.viewApplicationsButton);
        dbHandler = new DBHandler(requireContext()); // Initialize dbHandler

        tutorApplications = view.findViewById(R.id.applicationsSpinner);
        closeApplications = view.findViewById(R.id.closeApplications);
        approveApplication = view.findViewById(R.id.approveApplicationButton);
        denyApplication = view.findViewById(R.id.denyApplicationButton);

        changeRole = view.findViewById(R.id.changeRole);
        confirmChange = view.findViewById(R.id.confirmChange);
        usersSpinner = view.findViewById(R.id.usersSpinner);
        roleSpinner = view.findViewById(R.id.roleSpinner);
        closeUsers = view.findViewById(R.id.closeUsers);
        deleteUser = view.findViewById(R.id.deleteUser);



        showUserProfile();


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

            applyButton.setOnClickListener(view ->{
                dbHandler.addNewApplication(userid);
                Toast.makeText(getContext(), "Applied Successfully", Toast.LENGTH_SHORT).show();
            });
        } else if (numRole == 2) {
            applicationsHandler();
            permissionsHandler();
        }
        else {
            applyButton.setVisibility(View.GONE);
            viewApplicationsButton.setVisibility(View.GONE);
        }


        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(Email);
        textViewPhone.setText("No number on record");
    }

    private void applicationsHandler(){
        viewApplicationsButton.setVisibility(View.VISIBLE);

        viewApplicationsButton.setOnClickListener(view ->{
            closeApplications.setVisibility(View.VISIBLE);
            tutorApplications.setVisibility(View.VISIBLE);
            viewApplicationsButton.setVisibility(View.GONE);

            AtomicReference<List<Integer>> applicationsList = new AtomicReference<>(dbHandler.getApplications());

            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, applicationsList.get());

            tutorApplications.setAdapter(adapter);

            tutorApplications.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    approveApplication.setVisibility(View.VISIBLE);
                    denyApplication.setVisibility(View.VISIBLE);

                    applicantId = Integer.parseInt(tutorApplications.getSelectedItem().toString());

                    approveApplication.setOnClickListener(View ->{
                        dbHandler.handleApplications(applicantId, true);

                        approveApplication.setVisibility(View.GONE);
                        denyApplication.setVisibility(View.GONE);
                        applicationsList.set(dbHandler.getApplications());

                        Toast.makeText(getContext(), "Application Approved", Toast.LENGTH_SHORT).show();
                    });

                    denyApplication.setOnClickListener(View ->{
                        dbHandler.handleApplications(applicantId, false);

                        approveApplication.setVisibility(View.GONE);
                        denyApplication.setVisibility(View.GONE);
                        applicationsList.set(dbHandler.getApplications());

                        Toast.makeText(getContext(), "Application Denied", Toast.LENGTH_SHORT).show();
                    });

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });

        });

        closeApplications.setOnClickListener(View -> {
            tutorApplications.setVisibility(View.GONE);
            closeApplications.setVisibility(View.GONE);
            tutorApplications.setVisibility(View.GONE);
            approveApplication.setVisibility(View.GONE);
            denyApplication.setVisibility(View.GONE);
            viewApplicationsButton.setVisibility(View.VISIBLE);
        });
    }

    private void permissionsHandler(){
        changeRole.setVisibility(View.VISIBLE);
        AtomicReference<List<Integer>> roleList = new AtomicReference<>(Arrays.asList(0, 1, 2));

        changeRole.setOnClickListener(view ->{
            closeUsers.setVisibility(View.VISIBLE);
            usersSpinner.setVisibility(View.VISIBLE);
            roleSpinner.setVisibility(View.VISIBLE);
            changeRole.setVisibility(View.GONE);

            AtomicReference<List<Integer>> usersList = new AtomicReference<>(dbHandler.getAllUsers());

            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, usersList.get());

            usersSpinner.setAdapter(adapter);

            usersSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    confirmChange.setVisibility(View.VISIBLE);
                    deleteUser.setVisibility(View.VISIBLE);

                    changedUser = Integer.parseInt(usersSpinner.getSelectedItem().toString());

                    ArrayAdapter<Integer> adapter1 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, roleList.get());
                    roleSpinner.setAdapter(adapter1);

                    roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            roleChosen = Integer.parseInt(roleSpinner.getSelectedItem().toString());
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                        }
                    });

                    confirmChange.setOnClickListener(View ->{
                        dbHandler.changePermissions(changedUser, roleChosen);

                        deleteUser.setVisibility(View.GONE);
                        confirmChange.setVisibility(View.GONE);
                        usersSpinner.setVisibility(View.GONE);
                        roleSpinner.setVisibility(View.GONE);
                        closeUsers.setVisibility(View.GONE);
                        changeRole.setVisibility(View.VISIBLE);


                        Toast.makeText(getContext(), "Permissions Changed", Toast.LENGTH_SHORT).show();
                    });

                    deleteUser.setOnClickListener(View ->{
                        dbHandler.deleteUser(changedUser);
                        usersList.set(dbHandler.getAllUsers());

                        deleteUser.setVisibility(View.GONE);
                        confirmChange.setVisibility(View.GONE);
                        usersSpinner.setVisibility(View.GONE);
                        roleSpinner.setVisibility(View.GONE);
                        closeUsers.setVisibility(View.GONE);
                        changeRole.setVisibility(View.VISIBLE);


                        Toast.makeText(getContext(), "Permissions Changed", Toast.LENGTH_SHORT).show();
                    });

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });

        });

        closeUsers.setOnClickListener(View -> {
            closeUsers.setVisibility(View.GONE);
            usersSpinner.setVisibility(View.GONE);
            roleSpinner.setVisibility(View.GONE);
            confirmChange.setVisibility(View.GONE);
            deleteUser.setVisibility(View.GONE);
            changeRole.setVisibility(View.VISIBLE);
        });
    }
}
