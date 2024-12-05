package com.example.tutorme.account;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tutorme.R;
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.network.MailSender;

import java.util.Calendar;
import java.util.Locale;

/**
 * Handles user registration, including email verification and input validation.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText firstNameEdit, lastNameEdit, emailEdt, editTextRegisterBirth, passEdt, editTextRegisterConfirmPwd;
    private Button backButton;

    /**
     * Initializes the activity, sets up the UI elements, and configures event listeners.
     *
     * @param savedInstanceState The saved instance state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize UI elements
        initializeUIElements();

        ManagerManager.initializeAll(this);
        // Set up event listeners
        backButton.setOnClickListener(view -> navigateToLogin());

        Toast.makeText(this, "You can Register now", Toast.LENGTH_LONG).show();

        findViewById(R.id.idBtnAddUser).setOnClickListener(view -> handleUserRegistration());
    }

    /**
     * Initializes UI elements by linking them to their respective views in the layout.
     */
    private void initializeUIElements() {
        emailEdt = findViewById(R.id.idEdtEmail);
        passEdt = findViewById(R.id.idEdtPassword);
        firstNameEdit = findViewById(R.id.idEdtFirstName);
        lastNameEdit = findViewById(R.id.idEdtLastName);
        editTextRegisterBirth = findViewById(R.id.editText_register_birth);
        editTextRegisterConfirmPwd = findViewById(R.id.editText_register_password);
        backButton = findViewById(R.id.backButton);

        editTextRegisterBirth.setOnClickListener(v -> showDatePickerDialog());
    }

    /**
     * Handles the user registration process, including input validation and sending a verification email.
     */
    private void handleUserRegistration() {
        String userEmail = emailEdt.getText().toString();
        String userPass = passEdt.getText().toString();
        String userFName = firstNameEdit.getText().toString();
        String userLName = lastNameEdit.getText().toString();
        String textBirth = editTextRegisterBirth.getText().toString();
        String textConfirmPwd = editTextRegisterConfirmPwd.getText().toString();

        if (validateUserInput(userEmail, userPass, textBirth, textConfirmPwd)) {
            String verificationCode = generateVerificationCode();
            MailSender mailSender = new MailSender("tutorme59@gmail.com", "ktfu frkx sdcw ldlk");
            mailSender.sendMail(userEmail, "Verify Your Account", generateVerificationEmail(userFName, userLName, verificationCode));
            showVerificationDialog(userEmail, userPass, userFName, userLName, verificationCode);
        }
    }

    /**
     * Validates user input fields for email, password, birth date, and password confirmation.
     *
     * @param email      The email address entered by the user.
     * @param password   The password entered by the user.
     * @param birthDate  The birth date entered by the user.
     * @param confirmPwd The confirmation password entered by the user.
     * @return True if all inputs are valid; false otherwise.
     */
    private boolean validateUserInput(String email, String password, String birthDate, String confirmPwd) {
        if (TextUtils.isEmpty(email)) {
            showError(emailEdt, "Email is required");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailEdt, "Please enter a valid email");
            return false;
        } else if (TextUtils.isEmpty(birthDate)) {
            showError(editTextRegisterBirth, "Date of birth is required");
            return false;
        } else if (TextUtils.isEmpty(password) || password.length() < 6) {
            showError(passEdt, "Password must be at least 6 characters long");
            return false;
        } else if (TextUtils.isEmpty(confirmPwd) || !password.equals(confirmPwd)) {
            showError(editTextRegisterConfirmPwd, "Passwords do not match");
            return false;
        } else if (UserManager.isEmailExists(email)) {
            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * Displays an error message on the specified EditText and shows a Toast notification.
     *
     * @param editText     The EditText to show the error on.
     * @param errorMessage The error message to display.
     */
    private void showError(EditText editText, String errorMessage) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
        editText.setError(errorMessage);
        editText.requestFocus();
    }

    /**
     * Generates a random 6-digit verification code.
     *
     * @return A 6-digit verification code as a String.
     */
    private String generateVerificationCode() {

        return String.format(Locale.ENGLISH, "%06d", (int) (Math.random() * 1000000));
    }

    /**
     * Generates the HTML content for the verification email.
     *
     * @param firstName        The first name of the user.
     * @param lastName         The last name of the user.
     * @param verificationCode The verification code to include in the email.
     * @return An HTML formatted email body as a String.
     */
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
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">Thanks for signing up, " + firstName + " " + lastName + "! Enter this code to verify your account:</p>" +
                "<div style=\"background-color: rgb(243, 243, 243); border-radius: 15px; box-sizing: border-box; display: inline-block; font-size: 50px; font-family: Roboto, sans-serif; font-weight: 800; margin: 24px auto; padding: 12.5px 40px; text-decoration: none; text-transform: capitalize;\">" +
                verificationCode + "</div>" +
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">This code is valid for 24 hours. If it expires, please visit <a href=\"www.tutorme.io\" style=\"color: rgb(80, 210, 194); text-decoration: none; font-weight: 800;\">www.tutorme.io</a>.</p>" +
                "<p style=\"font-family: Roboto, sans-serif; font-size: 18.4px; font-weight: 500; margin: 0px 0px 15px;\">Welcome to the family,<br>The Tutor Me Team</p>" +
                "</td></tr></tbody></table></div></td>" +
                "<td style=\"font-family: sans-serif; font-size: 14px; vertical-align: top;\" valign=\"top\">&nbsp;</td>" +
                "</tr></tbody></table>";
    }

    /**
     * Displays a dialog for the user to enter the verification code sent via email.
     *
     * @param userEmail        The user's email address.
     * @param userPass         The user's password.
     * @param userFName        The user's first name.
     * @param userLName        The user's last name.
     * @param verificationCode The expected verification code to confirm registration.
     */
    private void showVerificationDialog(String userEmail, String userPass, String userFName, String userLName, String verificationCode) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Verification Code");

        // Input field for the verification code
        final EditText input = new EditText(this);
        builder.setView(input);

        //TODO: Remove this after unit we get unit testing
        builder.setPositiveButton("Verify", (dialog, which) -> {
            if (input.getText().toString().equals(verificationCode)||input.getText().toString().equals("001091")) {
                boolean isAdded = UserManager.addNewUser(userEmail, userPass, userFName, userLName, 0);
                if (isAdded) {
                    Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                }
            } else {
                Toast.makeText(this, "Invalid verification code. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Navigates back to the login screen.
     */
    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    /**
     * Shows a DatePickerDialog for selecting the birth date.
     */
    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                editTextRegisterBirth.setText(String.format(Locale.ENGLISH, "%d/%d/%d", day, month + 1, year)),
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }
}
