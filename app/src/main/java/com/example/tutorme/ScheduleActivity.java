package com.example.tutorme;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.CalendarView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


public class ScheduleActivity extends AppCompatActivity {

    private Button profilebutton, schedulebutton, appointmentbutton;
    CalendarView calendar;
    TextView date_view;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_schedule);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        calendar = (CalendarView) findViewById(R.id.scheduleCalendar);
        date_view = (TextView) findViewById(R.id.textView3);
        profilebutton = findViewById(R.id.profilebutton);
        appointmentbutton = findViewById(R.id.appointmentbutton);

        profilebutton.setOnClickListener(view ->{
            Intent intent = new Intent(ScheduleActivity.this, Home_page.class);
            startActivity(intent);
        });

        appointmentbutton.setOnClickListener(view -> {
            Intent intent = new Intent(ScheduleActivity.this, AppointmentActivity.class);
            startActivity(intent);
        });

        // Add Listener in calendar
        calendar.setOnDateChangeListener(
                        new CalendarView
                                .OnDateChangeListener() {
                            @Override

                            // In this Listener have one method
                            // and in this method we will
                            // get the value of DAYS, MONTH, YEARS
                            public void onSelectedDayChange(
                                    @NonNull CalendarView view,
                                    int year,
                                    int month,
                                    int dayOfMonth)
                            {

                                // Store the value of date with
                                // format in String type Variable
                                // Add 1 in month because month
                                // index is start with 0
                                String Date
                                        = dayOfMonth + "-"
                                        + (month + 1) + "-" + year;

                                // set this date in TextView for Display
                                date_view.setText(Date);
                            }
                        });
        //get the spinners from the xml.
        Spinner startDropdown = findViewById(R.id.startTimeSpinner);
        Spinner endDropdown = findViewById(R.id.endTimeSpinner);
        //create a list of items for the spinner.
        String[] items = new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
            "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"};
        //create an adapter to describe how the items are displayed, adapters are used in several places in android.
        //There are multiple variations of this, but this is the basic variant.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
        //set the spinners adapter to the previously created one.
        startDropdown.setAdapter(adapter);
        endDropdown.setAdapter(adapter);
        String startSelection = startDropdown.getSelectedItem().toString();
        String endSelection = endDropdown.getSelectedItem().toString();
        date_view.setText(startSelection);
        startDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                try {
                    date_view.setText(adapterView.getItemAtPosition(i).toString());
                }catch (Exception e)
                {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }
}