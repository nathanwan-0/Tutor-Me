package com.example.tutorme;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    private EditText fnameEdt, lnameEdt, emailEdt, editTextRegisterBirth, passEdt, editTextRegisterConfirmPwd;
    private ProgressBar progressBar;
    private DBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        Toast.makeText(RegisterActivity.this, "You can Register now", Toast.LENGTH_LONG).show();

        // initializing all our variables.
        emailEdt = findViewById(R.id.idEdtEmail);
        passEdt = findViewById(R.id.idEdtPassword);
        fnameEdt = findViewById(R.id.idEdtFirstName);
        lnameEdt = findViewById(R.id.idEdtLastName);

        Button addUserBtn = findViewById(R.id.idBtnAddUser);

        // creating a new dbhandler class
        // and passing our context to it.
        dbHandler = new DBHandler(RegisterActivity.this);

        addUserBtn.setOnClickListener(view -> {

            // below line is to get data from all edit text fields.
            String userEmail = emailEdt.getText().toString();
            String userPass = passEdt.getText().toString();
            String userFName = fnameEdt.getText().toString();
            String userLName = lnameEdt.getText().toString();


            String textBirth = editTextRegisterBirth.getText().toString();

            String textConfirmPwd = editTextRegisterConfirmPwd.getText().toString();

            //#TODO
//            if (TextUtils.isEmpty(textFullName)) {
//
//                Toast.makeText(RegisterActivity.this, "Please enter your full name", Toast.LENGTH_LONG).show();
//                editTextRegisterFullName.setError("Full Name is required");
//                editTextRegisterFullName.requestFocus();
//            } else

            if (TextUtils.isEmpty(userEmail)) {
                Toast.makeText(RegisterActivity.this, "Please enter your email", Toast.LENGTH_LONG).show();
                emailEdt.setError("Email is required");
                emailEdt.requestFocus();
            } else if (!Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
                Toast.makeText(RegisterActivity.this, "Please re-enter your email", Toast.LENGTH_LONG).show();
                emailEdt.setError("valid Email is required");
                emailEdt.requestFocus();
            } else if (TextUtils.isEmpty(textBirth)) {
                Toast.makeText(RegisterActivity.this, "Please enter your date of birth", Toast.LENGTH_LONG).show();
                editTextRegisterBirth.setError("date of birth is required");
                editTextRegisterBirth.requestFocus();
            } else if (TextUtils.isEmpty(userPass)) {
                Toast.makeText(RegisterActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
                passEdt.setError("Password is required");
                passEdt.requestFocus();
            } else if (userPass.length() < 6) {
                Toast.makeText(RegisterActivity.this, "Password should be at least 6 digits", Toast.LENGTH_LONG).show();
                passEdt.setError("Password is too weak");
                passEdt.requestFocus();
            } else if (TextUtils.isEmpty(textConfirmPwd)) {
                Toast.makeText(RegisterActivity.this, "Please confirm your password", Toast.LENGTH_LONG).show();
                editTextRegisterConfirmPwd.setError("Password Confirmation is required");
                editTextRegisterConfirmPwd.requestFocus();
            } else if (!userPass.equals(textConfirmPwd)) {
                Toast.makeText(RegisterActivity.this, "Please enter the same password", Toast.LENGTH_LONG).show();
                editTextRegisterConfirmPwd.setError("Password Confirmation is required");
                editTextRegisterConfirmPwd.requestFocus();
                // clearing entered pass
                passEdt.clearComposingText();
                editTextRegisterConfirmPwd.clearComposingText();
            } else {
                progressBar.setVisibility(View.VISIBLE);

            }


            // validating if the text fields are empty or not.
            if (userEmail.isEmpty() && userPass.isEmpty() && userFName.isEmpty() && userLName.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Please enter all the data..", Toast.LENGTH_SHORT).show();
                return;
            }

            // on below line we are calling a method to add new
            // course to sqlite data and pass all our values to it.
            dbHandler.addNewUser(userEmail, userFName, userLName, userPass);

            // after adding the data we are displaying a toast message.
            Toast.makeText(RegisterActivity.this, "User has been added.", Toast.LENGTH_SHORT).show();
            emailEdt.setText("");
            passEdt.setText("");
            fnameEdt.setText("");
            lnameEdt.setText("");

        });


    }
    //Register Credentials

}