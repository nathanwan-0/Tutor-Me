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
import com.example.tutorme.database.DBHandler;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEnter, passEnter;
    private DBHandler dbHandler;
    private ConstraintLayout loginLayout;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        loginLayout = findViewById(R.id.login);
        initializeUI();
        setupWindowInsets();
        checkFirstLaunchAndAddAdmin();
        setButtonListeners();
    }

    private void initializeUI() {
        dbHandler = new DBHandler(LoginActivity.this);
        emailEnter = findViewById(R.id.editText_login_username);
        passEnter = findViewById(R.id.editText_login_password);
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            boolean keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
            ObjectAnimator animator = keyboardVisible
                    ? ObjectAnimator.ofFloat(loginLayout, "translationY", -400)
                    : ObjectAnimator.ofFloat(loginLayout, "translationY", 0);
            animator.setDuration(300);
            animator.start();
            return insets;
        });
    }

    private void checkFirstLaunchAndAddAdmin() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isFirstLaunch = prefs.getBoolean("isFirstLaunch", true);

        if (isFirstLaunch) {
            dbHandler.addNewUser(this, "funkb22@mymacewan.ca", "123456", "TestFName", "TestLName", 2);
            prefs.edit().putBoolean("isFirstLaunch", false).apply();
        }
    }

    private void setButtonListeners() {
        Button registerButton = findViewById(R.id.button_Register);
        Button loginButton = findViewById(R.id.button_login);

        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        loginButton.setOnClickListener(view -> handleLogin());
    }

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
                navigateToUserProfile(userEmail); // Pass email to next activity
            } else {
                createToast("Login Failed");
            }
        }
    }

    private void showError(EditText editText, String message, String errorText) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
        editText.setError(errorText);
        editText.requestFocus();
    }

    private void createToast(String output) {
        Toast.makeText(LoginActivity.this, output, Toast.LENGTH_SHORT).show();
    }

    private void clearInputs() {
        emailEnter.setText("");
        passEnter.setText("");
    }

    private void navigateToUserProfile(String userEmail) {
        Intent intent = new Intent(LoginActivity.this, FragmentActivity.class);
        intent.putExtra("userEmail", userEmail); // Pass email to FragmentActivity
        startActivity(intent);
    }
}
