package com.example.tutorme.appactivities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;

public class AppointmentActivity extends AppCompatActivity {

    private Button profilebutton, schedulebutton, appointmentbutton;
    public static String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_appointment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (userId == null){
            Bundle bundle = getIntent().getExtras();
            userId = bundle.getString("userId");
        }

        schedulebutton = findViewById(R.id.schedulebutton);
        profilebutton = findViewById(R.id.profilebutton);

        schedulebutton.setOnClickListener(view ->{
            Intent intent = new Intent(AppointmentActivity.this, ScheduleActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        profilebutton.setOnClickListener(view -> {
            Intent intent = new Intent(AppointmentActivity.this, UserProfile.class);
            startActivity(intent);
        });


    }
}