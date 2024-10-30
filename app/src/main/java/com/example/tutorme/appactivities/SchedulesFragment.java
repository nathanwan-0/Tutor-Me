package com.example.tutorme.appactivities;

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
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.useraccount.UserViewModel;

import java.util.Arrays;

public class SchedulesFragment extends Fragment {

    private CalendarView calendar;
    private TextView dateView;
    private Button scheduleButton;
    private String startTime, endTime, date, Email;
    private String[] userId;
    private Integer intstarttime, intendtime;
    private DBHandler dbhandler;
    private RadioGroup radioGroup;
    private RadioButton radioButton, radioTutor, radioStudent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.activity_schedule, container, false);

        calendar = rootView.findViewById(R.id.scheduleCalendar);
        dateView = rootView.findViewById(R.id.textView3);
        scheduleButton = rootView.findViewById(R.id.setScheduleButton);
        radioGroup = rootView.findViewById(R.id.radioProfile);
        radioTutor = rootView.findViewById(R.id.radioTutor);
        radioStudent = rootView.findViewById(R.id.radioStudent);

        dbhandler = new DBHandler(getContext());
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        Email = userViewModel.getUserEmail();
        userId = dbhandler.getProfInfo(Email);

        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            date = dayOfMonth + "-" + (month + 1) + "-" + year;
            dateView.setText(date);
        });

        Spinner startDropdown = rootView.findViewById(R.id.startTimeSpinner);
        Spinner endDropdown = rootView.findViewById(R.id.endTimeSpinner);

        String[] items = new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
                "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, items);
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, items);
        startDropdown.setAdapter(adapter);
        endDropdown.setAdapter(adapter1);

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

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                radioButton = rootView.findViewById(i);

                Toast.makeText(getContext(), "Selected Radio Button is : " + radioButton.getText(), Toast.LENGTH_SHORT).show();
            }
        });

        //if role student
        //radioGroup.setVisibility(View.GONE);

        scheduleButton.setOnClickListener(view ->{
            //Todo need to add constraint for choosing a date before current day

            intstarttime = Integer.valueOf(startTime.substring(0,2));
            intendtime = Integer.valueOf(endTime.substring(0,2));
           if (intstarttime >= intendtime){
               Toast.makeText(getContext(), "Value is impossible", Toast.LENGTH_SHORT).show();
           }else{
               if (radioTutor.isChecked()){
                   dbhandler.addScheduleSession(userId[0],date,startTime,endTime,"grade","math","tutorSchedules");
                   Toast.makeText(getContext(), "added", Toast.LENGTH_SHORT).show();
              } else if (radioStudent.isChecked()) {
                    //also check what id the user is if student we bypass this
                   //TODO need to add this as student session
                   dbhandler.addScheduleSession(userId[0],date,startTime,endTime,"grade2", "math", "studentSchedules");
                   Toast.makeText(getContext(), "added student schedule", Toast.LENGTH_SHORT).show();

               }else{
                   Toast.makeText(getContext(), "Please select an option", Toast.LENGTH_SHORT).show();
               }
           }


       });

        return rootView;
    }

}
