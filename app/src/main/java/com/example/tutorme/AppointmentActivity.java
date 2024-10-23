package com.example.tutorme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AppointmentActivity extends AppCompatActivity {

    private Button profilebutton, schedulebutton, appointmentbutton;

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

        schedulebutton = findViewById(R.id.schedulebutton);
        profilebutton = findViewById(R.id.profilebutton);

        schedulebutton.setOnClickListener(view ->{
            Intent intent = new Intent(AppointmentActivity.this, ScheduleActivity.class);
            startActivity(intent);
        });

        profilebutton.setOnClickListener(view -> {
            Intent intent = new Intent(AppointmentActivity.this, Home_page.class);
            startActivity(intent);
        });


    }
}