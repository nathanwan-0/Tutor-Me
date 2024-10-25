package com.example.tutorme.useraccount;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.appactivities.UserProfile;
import com.example.tutorme.database.DBHandler;

/**
 * LoginActivity class handles the user login functionality.
 * It manages the UI components, user authentication, and navigation to the user profile.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailEnter, passEnter;
    private DBHandler dbHandler;
    private ConstraintLayout loginLayout;

    /**
     * Called when the activity is first created.
     * Initializes the UI elements, database handler, and sets up necessary configurations.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down, this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        loginLayout = findViewById(R.id.login);

        // Initialize database handler and user interface elements.
        initializeUI();

        // Setup the window insets for edge-to-edge display.
        setupWindowInsets();

        // Check if it's the first launch of the app and set up the admin user.
        checkFirstLaunchAndAddAdmin();

        // Set click listeners for buttons.
        setButtonListeners();
    }


    /**
     * Initializes the user interface components and the database handler.
     */
    private void initializeUI() {
        dbHandler = new DBHandler(LoginActivity.this);
        emailEnter = findViewById(R.id.editText_login_username);
        passEnter = findViewById(R.id.editText_login_password);
    }


    /**
     * Configures the window insets to adjust for edge-to-edge display.
     * Adjusts the padding of the view to account for system bars like the status and navigation bars.
     */
    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            boolean keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
            ObjectAnimator animator;// duration in milliseconds
            if (keyboardVisible) {
                // Animate moving the layout up when the keyboard is shown
                animator = ObjectAnimator.ofFloat(loginLayout, "translationY", -400);
            } else {
                // Animate resetting position when the keyboard is hidden
                animator = ObjectAnimator.ofFloat(loginLayout, "translationY", 0);
            }
            animator.setDuration(300); // duration in milliseconds
            animator.start();
            return insets;
        });
    }


    /**
     * Checks if it's the first launch of the app.
     * If true, adds an admin user to the database.
     * Updates the shared preferences to indicate that the first launch has passed.
     */
    private void checkFirstLaunchAndAddAdmin() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isFirstLaunch = prefs.getBoolean("isFirstLaunch", true);

        if (isFirstLaunch) {
            dbHandler.addNewUser(this,"funkb22@mymacewan.ca", "123456", "TestFName", "TestLName", 2);

            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isFirstLaunch", false);
            editor.apply();
        }
    }


    /**
     * Sets click listeners for the login and register buttons.
     * Handles the navigation to the registration activity and login functionality.
     */
    private void setButtonListeners() {
        Button registerButton = findViewById(R.id.button_Register);
        Button loginButton = findViewById(R.id.button_login);

        // Handle register button click.
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Handle login button click.
        loginButton.setOnClickListener(view -> handleLogin());
    }


    /**
     * Handles the login process.
     * Validates the email and password input fields, and attempts to authenticate the user using the database handler.
     */
    private void handleLogin() {
        String userEmail = emailEnter.getText().toString();
        String userPass = passEnter.getText().toString();

        if (TextUtils.isEmpty(userEmail)) {
            showError(emailEnter, "Please enter your email", "Email is required");
        } else if (TextUtils.isEmpty(userPass)) {
            showError(passEnter, "Please enter your password", "Password is required");
        } else {
            if (dbHandler.checkUser(userEmail, userPass)) {
                createToast("Login Successful");
                clearInputs();
                navigateToUserProfile(userEmail);
            } else {
                createToast("Login Failed");
            }
        }
    }

    /**
     * Shows an error message for the provided EditText and sets the error text.
     */
    private void showError(EditText editText, String message, String errorText) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
        editText.setError(errorText);
        editText.requestFocus();
    }

    /**
     * Creates a toast message with the provided output.
     *
     * @param output The message to display in the toast.
     */
    private void createToast(String output) {
        Toast toast = Toast.makeText(LoginActivity.this, output, Toast.LENGTH_SHORT);
        toast.show();
    }

    /**
     * Clears the email and password input fields.
     */
    private void clearInputs() {
        emailEnter.setText("");
        passEnter.setText("");
    }

    /**
     * Navigates to the user profile activity and passes the user email.
     *
     * @param userEmail The email of the logged-in user.
     */
    private void navigateToUserProfile(String userEmail) {
        Intent intent = new Intent(LoginActivity.this, UserProfile.class);
        intent.putExtra("userEmail", userEmail);
        startActivity(intent);
    }
}