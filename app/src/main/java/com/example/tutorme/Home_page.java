package com.example.tutorme;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

public class Home_page extends AppCompatActivity {

    // Getting textview variables to switch the data for each user
    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    private String Name, Email, Role, Phone;
    private ImageView imageview;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Linking the textviews to there corresponding ID
        textViewRole = findViewById(R.id.textView_Role);
        textViewName = findViewById(R.id.textView_show_full_name);
        textViewEmail = findViewById(R.id.textView_show_email);
        textViewPhone = findViewById(R.id.textView_show_mobile);

        //#TODO check if the user exists

    }

    private void showUserProfile() {
        //checking the database and extracting goes here
/*


        DBHandler.getvalues

        textViewRole.setText();
        textViewName.setText();
        textViewEmail.setText();
        textViewPhone.setText();
*/
    }
}