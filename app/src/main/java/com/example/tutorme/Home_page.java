package com.example.tutorme;

import static java.lang.Integer.parseInt;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;


public class Home_page extends AppCompatActivity {

    // Getting textview variables to switch the data for each user
    private TextView textViewRole, textViewName, textViewEmail, textViewPhone;
    public static String Phone, Email;
    private ImageView imageview;
    private DBHandler dbHandler;
    private final RemoteDBHandler remoteDBHandler = new RemoteDBHandler();
    private Button profilebutton, schedulebutton, appointmentbutton;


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

        // Get the e-mail from the login activity
        if (Email == null){
            Bundle bundle = getIntent().getExtras();
            //I think this is crashing when rtying to use button
            Email = bundle.getString("userEmail");
        }
//
        //Linking the textviews to there corresponding ID
        textViewRole = findViewById(R.id.textView_Role);
        textViewName = findViewById(R.id.textView_show_full_name);
        textViewEmail = findViewById(R.id.textView_show_email);
        textViewPhone = findViewById(R.id.textView_show_mobile);
        dbHandler = new DBHandler(Home_page.this); // Initialize dbHandler

        this.showUserProfile();
        this.fetchUserProfile();

        schedulebutton = findViewById(R.id.schedulebutton);
        appointmentbutton = findViewById(R.id.appointmentbutton);

       schedulebutton.setOnClickListener(view ->{
            Intent intent = new Intent(Home_page.this, ScheduleActivity.class);
            startActivity(intent);
        });

        appointmentbutton.setOnClickListener(view -> {
            Intent intent = new Intent(Home_page.this, AppointmentActivity.class);
            startActivity(intent);
        });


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

    private void fetchUserProfile() {
        remoteDBHandler.getUserProfile(Email, new RemoteDBHandler.DataCallback() {
            @Override
            public void onSuccess(String data) {
                try {
                    JSONObject jsonResponse = new JSONObject(data);
                    String firstName = jsonResponse.getString("fname");
                    String lastName = jsonResponse.getString("lname");
                    String role = jsonResponse.getString("role");
                    Integer intRole = Integer.parseInt(role);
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
                    runOnUiThread(() -> Toast.makeText(Home_page.this, "Error parsing user data", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(Home_page.this, error, Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onFailure(IOException e) {
                runOnUiThread(() -> Toast.makeText(Home_page.this, e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

}