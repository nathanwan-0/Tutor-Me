package com.example.tutorme.account;

import static android.app.ProgressDialog.show;

import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.appactivities.MainPage;
import com.example.tutorme.database.ApplicationManager;
import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.database.UserManager;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class adminActivity extends AppCompatActivity {

    private Button viewApplicationsButton, approveApplication, denyApplication, closeApplications;
    private Button changeRole, closeUsers, confirmChange, deleteUser, backButton;
    private Spinner tutorApplications, usersSpinner, roleSpinner;
    private Integer applicantId, changedUser, roleChosen;
    public String Email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewApplicationsButton = findViewById(R.id.viewApplicationsButton);
        ManagerManager.initializeAll(this);

        tutorApplications = findViewById(R.id.applicationsSpinner);
        closeApplications = findViewById(R.id.closeApplications);
        approveApplication = findViewById(R.id.approveApplicationButton);
        denyApplication = findViewById(R.id.denyApplicationButton);
        backButton = findViewById(R.id.backButton);

        changeRole = findViewById(R.id.changeRole);
        confirmChange = findViewById(R.id.confirmChange);
        usersSpinner = findViewById(R.id.usersSpinner);
        roleSpinner = findViewById(R.id.roleSpinner);
        closeUsers = findViewById(R.id.closeUsers);
        deleteUser = findViewById(R.id.deleteUser);

        Email = getIntent().getStringExtra("Email");

        applicationsHandler();
        permissionsHandler();
        backtoprofile();

    }

    //method for back button
    private void backtoprofile(){
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(adminActivity.this, MainPage.class);
            intent.putExtra("userEmail", Email);
            startActivity(intent);
        });
    }

    private void applicationsHandler(){
        viewApplicationsButton.setVisibility(View.VISIBLE);

        viewApplicationsButton.setOnClickListener(view ->{
            closeApplications.setVisibility(View.VISIBLE);
            tutorApplications.setVisibility(View.VISIBLE);
            viewApplicationsButton.setVisibility(View.GONE);

            AtomicReference<List<Integer>> applicationsList = new AtomicReference<>(ApplicationManager.getApplications());

            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, applicationsList.get());

            tutorApplications.setAdapter(adapter);

            tutorApplications.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    approveApplication.setVisibility(View.VISIBLE);
                    denyApplication.setVisibility(View.VISIBLE);

                    applicantId = Integer.parseInt(tutorApplications.getSelectedItem().toString());

                    approveApplication.setOnClickListener(View ->{
                        ApplicationManager.handleApplications(applicantId, true);

                        approveApplication.setVisibility(android.view.View.GONE);
                        denyApplication.setVisibility(android.view.View.GONE);
                        applicationsList.set(ApplicationManager.getApplications());

                        Toast.makeText(adminActivity.this, "Application Approved", Toast.LENGTH_SHORT).show();
                    });

                    denyApplication.setOnClickListener(View ->{
                        ApplicationManager.handleApplications(applicantId, false);

                        approveApplication.setVisibility(android.view.View.GONE);
                        denyApplication.setVisibility(android.view.View.GONE);
                        applicationsList.set(ApplicationManager.getApplications());

                        Toast.makeText(adminActivity.this, "Application Denied", Toast.LENGTH_SHORT).show();
                    });

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });

        });

        closeApplications.setOnClickListener(View -> {
            tutorApplications.setVisibility(android.view.View.GONE);
            closeApplications.setVisibility(android.view.View.GONE);
            tutorApplications.setVisibility(android.view.View.GONE);
            approveApplication.setVisibility(android.view.View.GONE);
            denyApplication.setVisibility(android.view.View.GONE);
            viewApplicationsButton.setVisibility(android.view.View.VISIBLE);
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

            AtomicReference<List<Integer>> usersList = new AtomicReference<>(UserManager.getAllUsers());

            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, usersList.get());

            usersSpinner.setAdapter(adapter);

            usersSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    confirmChange.setVisibility(View.VISIBLE);
                    deleteUser.setVisibility(View.VISIBLE);

                    changedUser = Integer.parseInt(usersSpinner.getSelectedItem().toString());

                    ArrayAdapter<Integer> adapter1 = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, roleList.get());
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
                        UserManager.changePermissions(changedUser, roleChosen);

                        deleteUser.setVisibility(android.view.View.GONE);
                        confirmChange.setVisibility(android.view.View.GONE);
                        usersSpinner.setVisibility(android.view.View.GONE);
                        roleSpinner.setVisibility(android.view.View.GONE);
                        closeUsers.setVisibility(android.view.View.GONE);
                        changeRole.setVisibility(android.view.View.VISIBLE);


                        Toast.makeText(adminActivity.this, "Permissions Changed", Toast.LENGTH_SHORT).show();
                    });

                    deleteUser.setOnClickListener(View ->{
                        UserManager.deleteUser(changedUser);
                        usersList.set(UserManager.getAllUsers());

                        deleteUser.setVisibility(android.view.View.GONE);
                        confirmChange.setVisibility(android.view.View.GONE);
                        usersSpinner.setVisibility(android.view.View.GONE);
                        roleSpinner.setVisibility(android.view.View.GONE);
                        closeUsers.setVisibility(android.view.View.GONE);
                        changeRole.setVisibility(android.view.View.VISIBLE);


                        Toast.makeText(adminActivity.this, "Permissions Changed", Toast.LENGTH_SHORT).show();
                    });

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });

        });

        closeUsers.setOnClickListener(View -> {
            closeUsers.setVisibility(android.view.View.GONE);
            usersSpinner.setVisibility(android.view.View.GONE);
            roleSpinner.setVisibility(android.view.View.GONE);
            confirmChange.setVisibility(android.view.View.GONE);
            deleteUser.setVisibility(android.view.View.GONE);
            changeRole.setVisibility(android.view.View.VISIBLE);
        });
    }
}