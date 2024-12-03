package com.example.tutorme.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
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
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.database.UserManager;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Activity class that handles admin operations, including viewing tutor applications,
 * managing user permissions, and deleting users.
 */
public class adminActivity extends AppCompatActivity {

    private Button viewApplicationsButton, approveApplication, denyApplication, closeApplications;
    private Button changeRole, closeUsers, confirmChange, deleteUser, backButton, monthlyMatch;
    private Spinner tutorApplications, usersSpinner, roleSpinner;
    private Integer applicantId, changedUser, roleChosen;
    private TextView subjectsText, gradeLevelText;
    private String Email;

    /**
     * Initializes the activity, sets up the view, and configures UI elements for admin actions.
     *
     * @param savedInstanceState The saved instance state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ManagerManager.initializeAll(this);

        // Configure window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views and buttons
        viewApplicationsButton = findViewById(R.id.viewApplicationsButton);

        tutorApplications = findViewById(R.id.applicationsSpinner);
        closeApplications = findViewById(R.id.closeApplications);
        approveApplication = findViewById(R.id.approveApplicationButton);
        denyApplication = findViewById(R.id.denyApplicationButton);
        backButton = findViewById(R.id.backButton);
        monthlyMatch = findViewById(R.id.monthlyMatch);

        subjectsText = findViewById(R.id.subjectsText);
        gradeLevelText = findViewById(R.id.gradeLevelText);

        changeRole = findViewById(R.id.changeRole);
        confirmChange = findViewById(R.id.confirmChange);
        usersSpinner = findViewById(R.id.usersSpinner);
        roleSpinner = findViewById(R.id.roleSpinner);
        closeUsers = findViewById(R.id.closeUsers);
        deleteUser = findViewById(R.id.deleteUser);

        // Get email from intent extras
        Email = getIntent().getStringExtra("Email");

        // Set up handlers for various admin operations
        monthlyMatchHandler();
        applicationsHandler();
        permissionsHandler();
        backToProfile();
    }

    /**
     * Configures the back button to navigate back to the main profile page.
     */
    private void backToProfile(){
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(adminActivity.this, MainPage.class);
            intent.putExtra("userEmail", Email);
            startActivity(intent);
        });
    }

    private void monthlyMatchHandler(){
        monthlyMatch.setOnClickListener(view -> {
            AppointmentManager.monthlyMatch();
        });
    }

    /**
     * Handles the viewing, approving, and denying of tutor applications.
     */
    private void applicationsHandler(){
        viewApplicationsButton.setVisibility(View.VISIBLE);

        viewApplicationsButton.setOnClickListener(view ->{
            // Set up application viewing UI elements
            closeApplications.setVisibility(View.VISIBLE);
            tutorApplications.setVisibility(View.VISIBLE);
            viewApplicationsButton.setVisibility(View.GONE);

            // Retrieve applications and set up the spinner adapter
            AtomicReference<List<Integer>> applicationsList = new AtomicReference<>(ApplicationManager.getApplications());
            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, applicationsList.get());
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            tutorApplications.setAdapter(adapter);
            tutorApplications.setSelection(0);

            // Handle application selection
            tutorApplications.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    approveApplication.setVisibility(View.VISIBLE);
                    denyApplication.setVisibility(View.VISIBLE);
                    subjectsText.setVisibility(View.VISIBLE);
                    gradeLevelText.setVisibility(View.VISIBLE);

                    applicantId = Integer.parseInt(tutorApplications.getSelectedItem().toString());

                    subjectsText.setText(ApplicationManager.getSubjects(applicantId));
                    gradeLevelText.setText(ApplicationManager.getGradeLevel(applicantId));

                    // Approve application
                    approveApplication.setOnClickListener(View ->{
                        ApplicationManager.handleApplications(applicantId, true);
                        refreshApplications(applicationsList);
                        Toast.makeText(adminActivity.this, "Application Approved", Toast.LENGTH_SHORT).show();
                    });

                    // Deny application
                    denyApplication.setOnClickListener(View ->{
                        ApplicationManager.handleApplications(applicantId, false);
                        refreshApplications(applicationsList);
                        Toast.makeText(adminActivity.this, "Application Denied", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });
        });

        // Close applications view
        closeApplications.setOnClickListener(View -> resetApplicationsView());
    }

    /**
     * Refreshes the applications list after an approval or denial action.
     *
     * @param applicationsList The AtomicReference to the applications list.
     */
    private void refreshApplications(AtomicReference<List<Integer>> applicationsList) {
        approveApplication.setVisibility(View.GONE);
        denyApplication.setVisibility(View.GONE);
        applicationsList.set(ApplicationManager.getApplications());
    }

    /**
     * Resets the applications view UI elements to their default visibility.
     */
    private void resetApplicationsView() {
        tutorApplications.setVisibility(View.GONE);
        closeApplications.setVisibility(View.GONE);
        approveApplication.setVisibility(View.GONE);
        denyApplication.setVisibility(View.GONE);
        subjectsText.setVisibility(View.GONE);
        gradeLevelText.setVisibility(View.GONE);
        viewApplicationsButton.setVisibility(View.VISIBLE);
    }

    /**
     * Handles role assignment and user deletion actions for managing user permissions.
     */
    private void permissionsHandler(){
        changeRole.setVisibility(View.VISIBLE);
        AtomicReference<List<Integer>> roleList = new AtomicReference<>(Arrays.asList(0, 1, 2));

        changeRole.setOnClickListener(view ->{
            // Set up user and role management UI elements
            closeUsers.setVisibility(View.VISIBLE);
            usersSpinner.setVisibility(View.VISIBLE);
            roleSpinner.setVisibility(View.VISIBLE);
            changeRole.setVisibility(View.GONE);

            // Retrieve users and set up the users spinner adapter
            AtomicReference<List<Integer>> usersList = new AtomicReference<>(UserManager.getAllUsers());
            ArrayAdapter<Integer> adapter = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, usersList.get());
            usersSpinner.setAdapter(adapter);

            // Handle user selection for role change or deletion
            usersSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    confirmChange.setVisibility(View.VISIBLE);
                    deleteUser.setVisibility(View.VISIBLE);

                    changedUser = Integer.parseInt(usersSpinner.getSelectedItem().toString());
                    setupRoleSpinner(roleList);

                    // Confirm role change
                    confirmChange.setOnClickListener(View ->{
                        UserManager.changePermissions(changedUser, roleChosen);
                        resetUserManagementView(usersList);
                        Toast.makeText(adminActivity.this, "Permissions Changed", Toast.LENGTH_SHORT).show();
                    });

                    // Delete user
                    deleteUser.setOnClickListener(View ->{
                        UserManager.deleteUser(changedUser);
                        resetUserManagementView(usersList);
                        Toast.makeText(adminActivity.this, "User Deleted", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });
        });

        // Close user management view
        closeUsers.setOnClickListener(View -> resetUserManagementView(null));
    }

    /**
     * Sets up the role spinner with available roles.
     *
     * @param roleList The list of roles to display.
     */
    private void setupRoleSpinner(AtomicReference<List<Integer>> roleList) {
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(adminActivity.this, android.R.layout.simple_spinner_dropdown_item, roleList.get());
        roleSpinner.setAdapter(adapter);

        roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                roleChosen = Integer.parseInt(roleSpinner.getSelectedItem().toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
    }

    /**
     * Resets the user management view UI elements to their default visibility.
     *
     * @param usersList The AtomicReference to the users list, refreshed if not null.
     */
    private void resetUserManagementView(AtomicReference<List<Integer>> usersList) {
        if (usersList != null) {
            usersList.set(UserManager.getAllUsers());
        }
        deleteUser.setVisibility(View.GONE);
        confirmChange.setVisibility(View.GONE);
        usersSpinner.setVisibility(View.GONE);
        roleSpinner.setVisibility(View.GONE);
        closeUsers.setVisibility(View.GONE);
        changeRole.setVisibility(View.VISIBLE);
        subjectsText.setVisibility(View.GONE);
        gradeLevelText.setVisibility(View.GONE);
    }
}
