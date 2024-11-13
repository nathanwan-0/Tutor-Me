package com.example.tutorme.account;

import android.app.ActionBar;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import java.util.Calendar;
import java.util.Objects;

import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.network.MailSender;
import com.example.tutorme.database.UserManager;



public class RegisterActivity extends AppCompatActivity {

    private EditText firstNameEdit, lastNameEdit, emailEdt, editTextRegisterBirth, passEdt, editTextRegisterConfirmPwd;
    private Button backButton;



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

        backButton = findViewById(R.id.backButton);

        Toast.makeText(RegisterActivity.this, "You can Register now", Toast.LENGTH_LONG).show();
        // initializing all our variables.
        emailEdt = findViewById(R.id.idEdtEmail);
        passEdt = findViewById(R.id.idEdtPassword);
        firstNameEdit = findViewById(R.id.idEdtFirstName);
        lastNameEdit = findViewById(R.id.idEdtLastName);
        editTextRegisterBirth = findViewById(R.id.editText_register_birth);
        editTextRegisterConfirmPwd = findViewById(R.id.editText_register_password);

        Button addUserBtn = findViewById(R.id.idBtnAddUser);
        backtologin();

        editTextRegisterBirth.setOnClickListener(v -> showDatePickerDialog());

        // creating a new DbHandler class
        // and passing our context to it.
        ManagerManager.initializeAll(this);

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
            } else if (UserManager.isEmailExists(userEmail)) {
                Toast.makeText(RegisterActivity.this, "Email already exists", Toast.LENGTH_SHORT).show();
            } else {

                //Toast.makeText(RegisterActivity.this, "Account created successfully.", Toast.LENGTH_SHORT).show();

                // Generate a random 6 digit verification code
                String verificationCode = String.format("%06d", (int)(Math.random() * 1000000));

                // Sends confirmation email
                // Refer to MailSender.java for logistics
                MailSender mailSender = new MailSender("tutorme59@gmail.com", "ktfu frkx sdcw ldlk");
                String emailBody = generateVerificationEmail(userFName, userLName, verificationCode);
                mailSender.sendMail(userEmail, "Verify Your Account", emailBody);
                showVerificationDialog(userEmail, userPass, userFName, userLName, verificationCode);
            }

        });
    }

    // Method to generate the verification email
    private String generateVerificationEmail(String firstName, String lastName, String verificationCode) {
        return "<table role=\"presentation\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" style=\"border-collapse: separate; background-color: white; width: 100%; height: 100%;\" width=\"100%\" height=\"100%\" bgcolor=\"white\">" +
                "<tbody><tr>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top;\" valign=\"top\">&nbsp;</td>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top; display: block; padding: 10px; box-shadow: rgb(204, 204, 204) 1px 1px 40px 1px; border-radius: 15px; margin: 20px auto;\" width=\"calc(100% - 50)\" height=\"calc(100% - 32)\" valign=\"top\">" +
                "<div style=\"padding: 20px 0px; color: rgb(80, 210, 194);\">" +
                "<table role=\"presentation\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" style=\"border-collapse: separate; width: 100%;\" width=\"100%\">" +
                "<tbody><tr>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top; text-align: left;\" valign=\"top\" align=\"left\">" +
                "<h1 style=\"font-family: Roboto, sans-serif; line-height: 1.4; margin: 10px 0px 0px 30px; width: 100%; font-size: 40px; color: rgb(80, 210, 194); font-weight: 500; text-align: left;\">Welcome to Tutor Me</h1>" +
                "</td>" +
                "</tr></tbody></table></div>" +
                "<div style=\"box-sizing: border-box; display: block; margin: 0px auto; padding: 10px; width: 100%;\">" +
                "<table role=\"presentation\" style=\"border-collapse: separate; background: rgb(255, 255, 255); border-radius: 3px; width: 100%;\" width=\"100%\">" +
                "<tbody><tr>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top; box-sizing: border-box; padding: 0px 20px;\" valign=\"top\">" +
                "<h2 style=\"color: rgb(6, 9, 15); font-family: Roboto, sans-serif; line-height: 1.4; margin: 0px 0px 16px; vertical-align: baseline; font-size: 30px; font-weight: 800;\">" +
                "Verify your account</h2>" +
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">Thanks for signing up, " + firstName + "! Enter this code to verify your account:</p>" +
                "<div style=\"background-color: rgb(243, 243, 243); border-radius: 15px; box-sizing: border-box; display: inline-block; font-size: 50px; font-family: Roboto, sans-serif; font-weight: 800; margin: 24px auto; padding: 12.5px 40px; text-decoration: none; text-transform: capitalize;\">" +
                verificationCode + "</div>" +
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">This code is valid for 24 hours. If it expires, please visit <a href=\"www.tutorme.io\" style=\"color: rgb(80, 210, 194); text-decoration: none; font-weight: 800;\">www.tutorme.io</a>.</p>" +
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">Welcome to the family,<br>The Tutor Me Team</p>" +
                "</td></tr></tbody></table></div></td>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top;\" valign=\"top\">&nbsp;</td>" +
                "</tr></tbody></table>";
    }

    //method for the back button
    private void backtologin(){
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    // Method to show verification dialog
    private void showVerificationDialog(String userEmail, String userPass, String userFName, String userLName, String verificationCode) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Verification Code");

        // Set up the input
        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Verify", (dialog, which) -> {
            String userInputCode = input.getText().toString();
            if (userInputCode.equals(verificationCode)) {
                // on below line we are calling a method to add new
                // user to sqlite data and pass all our values to it.
                boolean existing = UserManager.addNewUser(userEmail, userPass, userFName, userLName, 0);
                if (existing) {
                    // after adding the data we are displaying a toast message.
                    emailEdt.setText("");
                    passEdt.setText("");
                    firstNameEdit.setText("");
                    lastNameEdit.setText("");
                    Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }
            } else {
                Toast.makeText(RegisterActivity.this, "Invalid verification code. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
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
