package com.example.tutorme.schedule;

import android.icu.util.Calendar;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.profile.UserViewModel;


import java.util.Arrays;
import java.util.Objects;

public class SchedulesFragment extends Fragment {

    private CalendarView calendar;
    private TextView dateView;
    private Button scheduleButton;
    private String startTime, endTime, date, Email, usersubject, usergrade, persona;
    private String[] userId;
    private Integer intstarttime, intendtime, daydate;
    private long sessionId;
    private DBHandler dbhandler;
    private RadioGroup radioGroup;
    private RadioButton radioButton, radioTutor, radioStudent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_schedule, container, false);

        calendar = rootView.findViewById(R.id.scheduleCalendar);
        dateView = rootView.findViewById(R.id.textView3);
        scheduleButton = rootView.findViewById(R.id.setScheduleButton);
        radioGroup = rootView.findViewById(R.id.radioProfile);
        radioTutor = rootView.findViewById(R.id.radioTutor);
        radioStudent = rootView.findViewById(R.id.radioStudent);

        dbhandler = new DBHandler(getContext());
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        Email = userViewModel.getUserEmail();
        userId = UserManager.getProfInfo(Email);

        //date = calendar.get(java.util.Calendar.M)
        //sets up calendar and makes it so nothing before the current day can be selected
        Calendar calendarInstance = Calendar.getInstance();
        long currentDateMillis = calendarInstance.getTimeInMillis();

        //Used to make sure if the user does not interact with the calendar a value is given
        daydate = calendarInstance.get(calendarInstance.DAY_OF_MONTH);
        date = String.valueOf(calendarInstance.get(calendarInstance.DAY_OF_MONTH)) + "-" + String.valueOf(calendarInstance.get(calendarInstance.MONTH)+1) + "-" + String.valueOf(calendarInstance.get(calendarInstance.YEAR));
        calendar.setMinDate(currentDateMillis);
        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            daydate = dayOfMonth;
            date = dayOfMonth + "-" + (month + 1) + "-" + year;
            dateView.setText(date);
        });

        //Initializing spinners
        Spinner startDropdown = rootView.findViewById(R.id.startTimeSpinner);
        Spinner endDropdown = rootView.findViewById(R.id.endTimeSpinner);
        Spinner subject = rootView.findViewById(R.id.subjectSpinner);
        Spinner grade = rootView.findViewById(R.id.gradelevelSpinner);

        //The arrays the spinners use
        String[] items = new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
                "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"};

        String[] subjects = new String[]{"MATH", "ENGLISH", "SOCIALS", "SCIENCE"};

        String[] gradelevel = new String[]{"ELEMENTARY", "MIDDLESCHOOL", "HIGHSCHOOL"};

        //Initializing array adapters
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, items);
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, items);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, subjects);
        ArrayAdapter<String> adapter3 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, gradelevel);

        //Starting Spinners
        startDropdown.setAdapter(adapter);
        endDropdown.setAdapter(adapter1);
        subject.setAdapter(adapter2);
        grade.setAdapter(adapter3);

        //These are for saving whatever is selected to a string, can be refactored
        startDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                startTime = startDropdown.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        endDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                 endTime = endDropdown.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                usersubject = subject.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        grade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                usergrade = grade.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        
        
        // Don't remember if I need this, try removing and if it doesn't break then perfect
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                radioButton = rootView.findViewById(i);

                Toast.makeText(getContext(), "Selected Radio Button is : " + radioButton.getText(), Toast.LENGTH_SHORT).show();
            }
        });

        // Looks at user role and hides information if so
        if (Objects.equals(userId[3], "0")) {
            //if role student
            radioGroup.setVisibility(View.GONE);
        }

        // checks if tutor or student is submitting a session and has some constraint to make sure no impossible values are chosen.
        scheduleButton.setOnClickListener(view ->{
            intstarttime = Integer.valueOf(startTime.substring(0,2));
            intendtime = Integer.valueOf(endTime.substring(0,2));
            //added so user can't select before the hour of the current date
           if (intstarttime >= intendtime || (intstarttime <= calendarInstance.get(calendarInstance.HOUR_OF_DAY) && daydate == calendarInstance.get(calendarInstance.DAY_OF_MONTH)) ){

               Toast.makeText(getContext(), "Value is impossible", Toast.LENGTH_SHORT).show();
           }else{

               if (radioTutor.isChecked()){
                   persona = "tutor";
              } else{
                   persona = "student";
               }

               // add to appropriate schedule based on persona
               sessionId = ScheduleManager.addScheduleSession(userId[0], date,startTime,endTime,usergrade, usersubject, persona+"Schedules");
               Toast.makeText(getContext(), "Added " + persona + " schedule", Toast.LENGTH_SHORT).show();

               if(AppointmentManager.checkMatch(sessionId, persona)){
                   // tries to make a match for the newly made appointment
                   Toast.makeText(getContext(), "Appointment created!", Toast.LENGTH_SHORT).show();
               } else {
                   Toast.makeText(getContext(), "No match found.", Toast.LENGTH_SHORT).show();
               }

           }
       });

        return rootView;
    }

}
