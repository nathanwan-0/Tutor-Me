package com.example.tutorme.appactivities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.RemoteDBHandler;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import com.example.tutorme.R;
import com.example.tutorme.useraccount.LoginActivity;


public class UserProfile extends AppCompatActivity {

    // Getting textview variables to switch the data for each user
    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    public static String Phone, Email, userId;
    private ImageView imageview;
    private com.example.tutorme.database.DBHandler dbHandler;
    private final RemoteDBHandler remoteDBHandler = new RemoteDBHandler();
    private Button profilebutton, schedulebutton, appointmentbutton;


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
        if (Email == null){
            Bundle bundle = getIntent().getExtras();
            Email = bundle.getString("userEmail");
        }
//
        //Linking the textviews to there corresponding ID
        textViewRole = findViewById(R.id.textView_Role);
        textViewName = findViewById(R.id.textView_show_full_name);
        textViewEmail = findViewById(R.id.textView_show_email);
        textViewPhone = findViewById(R.id.textView_show_mobile);
        dbHandler = new com.example.tutorme.database.DBHandler(UserProfile.this); // Initialize dbHandler

        this.showUserProfile();
//        this.fetchUserProfile();

        schedulebutton = findViewById(R.id.schedulebutton);
        appointmentbutton = findViewById(R.id.appointmentbutton);

        schedulebutton.setOnClickListener(view ->{
            Intent intent = new Intent(UserProfile.this, ScheduleActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        appointmentbutton.setOnClickListener(view -> {
            Intent intent = new Intent(UserProfile.this, AppointmentActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });


    }

    private void showUserProfile() {
        String[] userInfo = dbHandler.getProfInfo(Email);
        String name = userInfo[1] + " " + userInfo[2];
        String role = userInfo[3];
        userId = userInfo[0];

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

    private void fetchUserProfile() {
        remoteDBHandler.getUserProfile(Email, new RemoteDBHandler.DataCallback() {
            @Override
            public void onSuccess(String data) {
                try {
                    JSONObject jsonResponse = new JSONObject(data);
                    String firstName = jsonResponse.getString("fname");
                    String lastName = jsonResponse.getString("lname");
                    String role = jsonResponse.getString("role");
                    int intRole = Integer.parseInt(role);
                    String fullRole;
                    switch (intRole) {
                        case 0:
                            fullRole = "Student";
                            break;
                        case 1:
                            fullRole = "Tutor";
                            break;
                        case 2:
                            fullRole = "Admin";
                            break;
                        default:
                            fullRole = "No Role Assigned";
                            break;
                    }

                    String fullName = firstName + " " + lastName;
                    runOnUiThread(() -> {
                        textViewRole.setText(fullRole);
                        textViewName.setText(fullName);
                        textViewEmail.setText(Email);
                        textViewPhone.setText("No number on record");
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(UserProfile.this, "Error parsing user data", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(UserProfile.this, error, Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onFailure(IOException e) {
                runOnUiThread(() -> Toast.makeText(UserProfile.this, e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

}