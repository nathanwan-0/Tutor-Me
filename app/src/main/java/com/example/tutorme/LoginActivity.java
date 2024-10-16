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

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;


public class LoginActivity extends AppCompatActivity {

    private EditText emailEnter, passEnter;
    private DBHandler dbHandler;
    private RemoteDBHandler remotedbHandler = new RemoteDBHandler();

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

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
            firstLaunch(prefs);
        }

        // initializing all our variables.
        emailEnter = findViewById(R.id.editText_login_username);
        passEnter = findViewById(R.id.editText_login_password);

        Button loginButton = findViewById(R.id.button_login);

        loginButton.setOnClickListener(view -> {

            // below line is to get data from all edit text fields.
            String userEmail = emailEnter.getText().toString();
            String userPass = passEnter.getText().toString();

//            localLogin(userEmail, userPass);
            performLogin(userEmail, userPass);

        });
    }

    private void firstLaunch(SharedPreferences prefs) {
        // Add admin user to the database
        dbHandler.addNewUser(this,"funkb22@mymacewan.ca", "123456", "TestFName", "TestLName", 2);
        // Update SharedPreferences to indicate that the app has been launched
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isFirstLaunch", false);
        editor.apply();
    }

    public void localLogin(String email, String pass) {
        // Prints an error message if the client has left email or pass fields empty
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(LoginActivity.this, "Please enter your email", Toast.LENGTH_LONG).show();
            emailEnter.setError("Email is required");
            emailEnter.requestFocus();
        } else if (TextUtils.isEmpty(pass)) {
            Toast.makeText(LoginActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
            passEnter.setError("Password is required");
            passEnter.requestFocus();
        }

        else {
            // check user email and pass in our database
            if (dbHandler.checkUser(email, pass)) {
                // display login message and reset text fields
                Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                emailEnter.setText("");
                passEnter.setText("");

                // Send the user and userEmail to the home_page activity
                Intent intent = new Intent(LoginActivity.this, Home_page.class);
                intent.putExtra("userEmail", email);
                startActivity(intent);
            }

            else {Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();}
        }
    }

    // Call this method when the login button is clicked
    private void performLogin(String userEmail, String userPass) {
        remotedbHandler.remoteLogin(userEmail, userPass, new RemoteDBHandler.DataCallback() {
            @Override
            public void onSuccess(String data) {
                try {
                    JSONObject jsonResponse = new JSONObject(data);
                    boolean success = jsonResponse.getBoolean("success");

                    runOnUiThread(() -> {
                        if (success) {
                            Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, Home_page.class);
                            intent.putExtra("userEmail", userEmail);
                            startActivity(intent);
                        } else {
                            Toast.makeText(LoginActivity.this, "Invalid Email or Password", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onFailure(IOException e) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }
}
