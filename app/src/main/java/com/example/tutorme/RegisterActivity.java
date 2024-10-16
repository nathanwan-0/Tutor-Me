package com.example.tutorme;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private EditText fnameEdt, lnameEdt, emailEdt, editTextRegisterBirth, passEdt, editTextRegisterConfirmPwd;
    private DBHandler dbHandler;
    private RemoteDBHandler remotedbHandler = new RemoteDBHandler();
    private Spinner spinnerDay, spinnerMonth, spinnerYear;
    private final AdapterView.OnItemSelectedListener dateSelectedListener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            updateBirthDate();
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {
            // No action needed
        }
    };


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
        editTextRegisterBirth = findViewById(R.id.editText_register_birth);
        editTextRegisterBirth.setEnabled(false);
        editTextRegisterConfirmPwd = findViewById(R.id.editText_register_password);

        Button addUserBtn = findViewById(R.id.idBtnAddUser);

        // Initialize spinners
        spinnerDay = findViewById(R.id.spinner_day);
        spinnerMonth = findViewById(R.id.spinner_month);
        spinnerYear = findViewById(R.id.spinner_year);

        setupSpinners();

        String birthDate = getSelectedDate();
        editTextRegisterBirth.setText(birthDate);

        // creating a new dbhandler class
        // and passing our context to it.
        dbHandler = new DBHandler(RegisterActivity.this);

        addUserBtn.setOnClickListener(view -> {
//            localAdd();
            remoteAdd();
        });
    }
    //Register Credentials
        private void setupSpinners() {
            ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, generateDays());
            dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerDay.setAdapter(dayAdapter);
            spinnerDay.setOnItemSelectedListener(dateSelectedListener);

            ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, generateMonths());
            monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerMonth.setAdapter(monthAdapter);
            spinnerMonth.setOnItemSelectedListener(dateSelectedListener);

            ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, generateYears());
            yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerYear.setAdapter(yearAdapter);
            spinnerYear.setOnItemSelectedListener(dateSelectedListener);
        }

        private String[] generateDays() {
            String[] days = new String[31];
            for (int i = 0; i < 31; i++) {
                days[i] = String.format(Locale.US, "%02d", i + 1); // format to two digits
            }
            return days;
        }

        private String[] generateMonths() {
            String[] months = new String[12];
            for (int i = 0; i < 12; i++) {
                months[i] = String.format(Locale.US, "%02d", i + 1); // format to two digits
            }
            return months;
        }

        private String[] generateYears() {
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            String[] years = new String[100];
            for (int i = 0; i < 100; i++) {
                years[i] = String.valueOf(currentYear - i);
            }
            return years;
        }
        private void updateBirthDate() {
            String birthDate = getSelectedDate();
            editTextRegisterBirth.setText(birthDate);
        }

        private String getSelectedDate() {
            String day = spinnerDay.getSelectedItem().toString();
            String month = spinnerMonth.getSelectedItem().toString();
            String year = spinnerYear.getSelectedItem().toString();
            return day + "/" + month + "/" + year;
        }

    private void localAdd() {
        // below line is to get data from all edit text fields.
        String userEmail = emailEdt.getText().toString();
        String userPass = passEdt.getText().toString();
        String userFName = fnameEdt.getText().toString();
        String userLName = lnameEdt.getText().toString();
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
            fnameEdt.setText("");
            lnameEdt.setText("");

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
    }

    private void remoteAdd() {
        String userEmail = emailEdt.getText().toString();
        String userPass = passEdt.getText().toString();
        String userFName = fnameEdt.getText().toString();
        String userLName = lnameEdt.getText().toString();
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
            passEdt.clearComposingText();
            editTextRegisterConfirmPwd.clearComposingText();
        } else {
            // Call the remote registration method
            RemoteDBHandler dbHandler = new RemoteDBHandler();
            dbHandler.registerUser(userEmail, userPass, userFName, userLName, new RemoteDBHandler.DataCallback() {
                @Override
                public void onSuccess(String data) {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onFailure(IOException e) {
                    runOnUiThread(() -> Toast.makeText(RegisterActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            });
        }
    }
}
