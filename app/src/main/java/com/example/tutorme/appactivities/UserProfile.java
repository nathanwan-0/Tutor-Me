package com.example.tutorme.appactivities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;

public class UserProfile extends AppCompatActivity {

    // Getting textview variables to switch the data for each user
    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    private String Phone, Email;
    private ImageView imageview;
    private DBHandler dbHandler;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Get the e-mail from the login activity
        Bundle bundle = getIntent().getExtras();
        Email = bundle.getString("userEmail");

        //Linking the textviews to there corresponding ID
        textViewRole = findViewById(R.id.textView_Role);
        textViewName = findViewById(R.id.textView_show_full_name);
        textViewEmail = findViewById(R.id.textView_show_email);
        textViewPhone = findViewById(R.id.textView_show_mobile);
        dbHandler = new DBHandler(UserProfile.this); // Initialize dbHandler

        this.showUserProfile();
    }

    private void showUserProfile() {
        String[] userInfo = dbHandler.getProfInfo(Email);
        String name = userInfo[0] + " " + userInfo[1];
        String role = userInfo[2];
        if (role == null) {
            role = "No Name Found";
        }
        if (name.equals(" ")) {
            name = "No Name Found";
        }


        switch (role) {
            case "0":
                role = "Student";
                break;
            case "1":
                role = "Tutor";
                break;
            case "2":
                role = "Admin";
                break;
            default:
                role = "No Role Assigned";
                break;
        }

        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(Email);
        textViewPhone.setText("No number on record");
    }
}