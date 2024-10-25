package com.example.tutorme.useraccount;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import java.util.Calendar;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.network.MailSender;


public class RegisterActivity extends AppCompatActivity {

    private EditText firstNameEdit, lastNameEdit, emailEdt, editTextRegisterBirth, passEdt, editTextRegisterConfirmPwd;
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
        firstNameEdit = findViewById(R.id.idEdtFirstName);
        lastNameEdit = findViewById(R.id.idEdtLastName);
        editTextRegisterBirth = findViewById(R.id.editText_register_birth);
        editTextRegisterConfirmPwd = findViewById(R.id.editText_register_password);

        Button addUserBtn = findViewById(R.id.idBtnAddUser);

        editTextRegisterBirth.setOnClickListener(v -> showDatePickerDialog());

        // creating a new DbHandler class
        // and passing our context to it.
        dbHandler = new DBHandler(RegisterActivity.this);

        addUserBtn.setOnClickListener(view -> {
            // below line is to get data from all edit text fields.
            String userEmail = emailEdt.getText().toString();
            String userPass = passEdt.getText().toString();
            String userFName = firstNameEdit.getText().toString();
            String userLName = lastNameEdit.getText().toString();
            String textBirth = editTextRegisterBirth.getText().toString();
            String textConfirmPwd = editTextRegisterConfirmPwd.getText().toString();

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
                // on below line we are calling a method to add new
                // user to sqlite data and pass all our values to it.
                boolean existing = dbHandler.addNewUser(this, userEmail, userPass, userFName, userLName, 0);
                // after adding the data we are displaying a toast message.
                emailEdt.setText("");
                passEdt.setText("");
                firstNameEdit.setText("");
                lastNameEdit.setText("");

                if (existing) {
                    Toast.makeText(RegisterActivity.this, "Account created successfully.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);

                    // Sends confirmation email
                    // Refer to MailSender.java for logistics
                    MailSender mailSender = new MailSender("tutorme59@gmail.com", "ktfu frkx sdcw ldlk");
                    mailSender.sendMail(userEmail, "Registration Confirmation",
                            "Welcome to Tutor Me, " + userFName + " " + userLName + ".\n\n" +
                                    "Thank you for registering!");
                }
                else {
                    Toast.makeText(this, "Email already exists!", Toast.LENGTH_SHORT).show();
                }
            }

        });
    }
    //Register Credentials
    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    editTextRegisterBirth.setText(date);
                },
                year, month, day);

        datePickerDialog.show();
    }
}
