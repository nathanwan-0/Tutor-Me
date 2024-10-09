package com.example.tutorme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEnter, passEnter;
    private DBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Button registerButton = findViewById(R.id.button_Register);

        dbHandler = new DBHandler(LoginActivity.this);

        registerButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isFirstLaunch = prefs.getBoolean("isFirstLaunch", true);

        if (isFirstLaunch) {
            // Add admin user to the database
            dbHandler.addNewUser(this,"funkb22@mymacewan.ca", "123456", "TestFName", "TestLName", 2);
            // Update SharedPreferences to indicate that the app has been launched
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isFirstLaunch", false);
            editor.apply();
        }

        // initializing all our variables.
        emailEnter = findViewById(R.id.editText_login_username);
        passEnter = findViewById(R.id.editText_login_password);

        Button loginButton = findViewById(R.id.button_login);

        // creating a new DBHandler class
        // and passing our context to it.

        loginButton.setOnClickListener(view -> {

            // below line is to get data from all edit text fields.
            String userEmail = emailEnter.getText().toString();
            String userPass = passEnter.getText().toString();

            // Prints an error message if the client has left email or pass fields empty
            if (TextUtils.isEmpty(userEmail)) {
                Toast.makeText(LoginActivity.this, "Please enter your email", Toast.LENGTH_LONG).show();
                emailEnter.setError("Email is required");
                emailEnter.requestFocus();
            } else if (TextUtils.isEmpty(userPass)) {
                Toast.makeText(LoginActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
                passEnter.setError("Password is required");
                passEnter.requestFocus();
            }
            else {
                // on below line we are calling a method to check
                // user email and pass in our database
                if (dbHandler.checkUser(userEmail, userPass)) {
                    // after checking the data we are displaying a toast message.
                    Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    emailEnter.setText("");
                    passEnter.setText("");
                    Intent intent = new Intent(LoginActivity.this, Home_page.class);
                    // Send the email to the home_page activity
                    intent.putExtra("userEmail", userEmail);
                    startActivity(intent);
                }
                else {Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();}
            }

        });
    }
}