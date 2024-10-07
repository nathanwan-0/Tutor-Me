package com.example.tutorme;

import android.os.Bundle;
import android.text.TextUtils;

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        // initializing all our variables.
        emailEnter = findViewById(R.id.editText_login_username);
        passEnter = findViewById(R.id.editText_login_password);

        Button loginButton = findViewById(R.id.button_login);

        // creating a new DBHandler class
        // and passing our context to it.
        dbHandler = new DBHandler(LoginActivity.this);


        loginButton.setOnClickListener(view -> {

            // below line is to get data from all edit text fields.
            String userEmail = emailEnter.getText().toString();
            String userPass = passEnter.getText().toString();


            if (TextUtils.isEmpty(userEmail)) {
                Toast.makeText(LoginActivity.this, "Please enter your email", Toast.LENGTH_LONG).show();
                emailEnter.setError("Email is required");
                emailEnter.requestFocus();
            } else if (TextUtils.isEmpty(userPass)) {
                Toast.makeText(LoginActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
                passEnter.setError("Password is required");
                passEnter.requestFocus();
            }

            // validating if the text fields are empty or not.
            if (userEmail.isEmpty() && userPass.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter all the data..", Toast.LENGTH_SHORT).show();
                return;
            }

            // on below line we are calling a method to check
            // user email and pass in our database
            if (dbHandler.checkUser(userEmail, userPass)) {
                // after checking the data we are displaying a toast message.
                Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                emailEnter.setText("");
                passEnter.setText("");
            } else {Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();}

        });
    }
}