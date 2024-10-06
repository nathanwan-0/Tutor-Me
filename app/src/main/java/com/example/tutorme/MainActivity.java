package com.example.tutorme;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

//import android.view.View;
import android.widget.Button;


import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    // creating variables for our edittext, button and dbhandler
    private EditText emailEdt, passEdt, fnameEdt, lnameEdt;
    private Button addUserBtn;
    private DBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // initializing all our variables.
        emailEdt = findViewById(R.id.idEdtEmail);
        passEdt = findViewById(R.id.idEdtPassword);
        fnameEdt = findViewById(R.id.idEdtFirstName);
        lnameEdt = findViewById(R.id.idEdtLastName);
        addUserBtn = findViewById(R.id.idBtnAddUser);

        // creating a new dbhandler class
        // and passing our context to it.
        dbHandler = new DBHandler(MainActivity.this);

        // below line is to add on click listener for our add course button.
        addUserBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // below line is to get data from all edit text fields.
                String userEmail = emailEdt.getText().toString();
                String userPass = passEdt.getText().toString();
                String userFName = fnameEdt.getText().toString();
                String userLName = lnameEdt.getText().toString();

                // validating if the text fields are empty or not.
                if (userEmail.isEmpty() && userPass.isEmpty() && userFName.isEmpty() && userLName.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter all the data..", Toast.LENGTH_SHORT).show();
                    return;
                }

                // on below line we are calling a method to add new
                // course to sqlite data and pass all our values to it.
                dbHandler.addNewUser(userEmail, userFName, userLName, userPass);

                // after adding the data we are displaying a toast message.
                Toast.makeText(MainActivity.this, "User has been added.", Toast.LENGTH_SHORT).show();
                emailEdt.setText("");
                passEdt.setText("");
                fnameEdt.setText("");
                lnameEdt.setText("");
            }


        Button b_register = findViewById(R.id.button_Register);
        b_register.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);

        });

    }
}
