package com.example.tutorme.appactivities;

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

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;

import java.sql.Date;


public class ScheduleActivity extends AppCompatActivity {


    private Button profilebutton, appointmentbutton, confirmbutton;
    public static String userId;
    private String date;
    public String startTime, endTime;
    CalendarView calendar;
    TextView date_view, user_view;
    private DBHandler dbHandler;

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

        if (userId == null){
            Bundle bundle = getIntent().getExtras();
            userId = bundle.getString("userId");
        }

        DBHandler dbHandler = new DBHandler(ScheduleActivity.this);

        calendar = (CalendarView) findViewById(R.id.scheduleCalendar);
        date_view = (TextView) findViewById(R.id.textView3);
        user_view = (TextView) findViewById(R.id.userid);
        profilebutton = findViewById(R.id.profilebutton);
        appointmentbutton = findViewById(R.id.appointmentbutton);
        confirmbutton = findViewById(R.id.confirm_button);

        user_view.setText(userId);
        profilebutton.setOnClickListener(view ->{
            Intent intent = new Intent(ScheduleActivity.this, UserProfile.class);
            startActivity(intent);
        });

        appointmentbutton.setOnClickListener(view -> {
            Intent intent = new Intent(ScheduleActivity.this, AppointmentActivity.class);
            intent.putExtra("userId", userId);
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
                                date
                                        = year  + "-"
                                        + (month + 1) + "-" + dayOfMonth;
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

        startDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                try {
                    startTime = adapterView.getItemAtPosition(i).toString();
                }catch (Exception e)
                {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        endDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                try {
                    endTime = adapterView.getItemAtPosition(i).toString();
                }catch (Exception e)
                {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }


        });
        confirmbutton.setOnClickListener(view -> {
            dbHandler.addScheduleSession(userId, date, startTime, endTime);

        });

    }
}