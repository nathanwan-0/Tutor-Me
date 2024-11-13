package com.example.tutorme.schedule;

import android.icu.util.Calendar;
import android.os.Bundle;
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
import com.example.tutorme.profile.UserViewModel;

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

    /**
     * Initializes the fragment, sets up UI elements, spinners, and listeners.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_schedule, container, false);

        initializeViews(rootView);
        setupCalendar();
        setupUserInfo();
        setupSpinners(rootView);
        setupRadioGroupListener();
        configureScheduleButton();

        return rootView;
    }

    /**
     * Initializes view elements.
     *
     * @param rootView The root view of the fragment.
     */
    private void initializeViews(View rootView) {
        calendar = rootView.findViewById(R.id.scheduleCalendar);
        dateView = rootView.findViewById(R.id.textView3);
        scheduleButton = rootView.findViewById(R.id.setScheduleButton);
        radioGroup = rootView.findViewById(R.id.radioProfile);
        radioTutor = rootView.findViewById(R.id.radioTutor);
        radioStudent = rootView.findViewById(R.id.radioStudent);
        dbhandler = new DBHandler(getContext());
    }

    /**
     * Sets up the calendar and ensures past dates cannot be selected.
     */
    private void setupCalendar() {
        Calendar calendarInstance = Calendar.getInstance();
        long currentDateMillis = calendarInstance.getTimeInMillis();
        daydate = calendarInstance.get(Calendar.DAY_OF_MONTH);
        date = formatDate(calendarInstance);
        calendar.setMinDate(currentDateMillis);
        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            daydate = dayOfMonth;
            date = dayOfMonth + "-" + (month + 1) + "-" + year;
            dateView.setText(date);
        });
    }

    /**
     * Retrieves user information.
     */
    private void setupUserInfo() {
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        Email = userViewModel.getUserEmail();
        userId = dbhandler.getProfInfo(Email);

        // Hide radio group if user is a student
        if (Objects.equals(userId[3], "0")) {
            radioGroup.setVisibility(View.GONE);
        }
    }

    /**
     * Sets up spinners with respective data arrays and listeners.
     *
     * @param rootView The root view of the fragment.
     */
    private void setupSpinners(View rootView) {
        Spinner startDropdown = rootView.findViewById(R.id.startTimeSpinner);
        Spinner endDropdown = rootView.findViewById(R.id.endTimeSpinner);
        Spinner subjectSpinner = rootView.findViewById(R.id.subjectSpinner);
        Spinner gradeSpinner = rootView.findViewById(R.id.gradelevelSpinner);

        String[] timeSlots = new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
                "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"};
        String[] subjects = new String[]{"MATH", "ENGLISH", "SOCIALS", "SCIENCE"};
        String[] gradeLevels = new String[]{"ELEMENTARY", "MIDDLESCHOOL", "HIGHSCHOOL"};

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, timeSlots);
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, subjects);
        ArrayAdapter<String> gradeAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, gradeLevels);

        startDropdown.setAdapter(timeAdapter);
        endDropdown.setAdapter(timeAdapter);
        subjectSpinner.setAdapter(subjectAdapter);
        gradeSpinner.setAdapter(gradeAdapter);

        startDropdown.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                startTime = startDropdown.getSelectedItem().toString();
            }
        });

        endDropdown.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                endTime = endDropdown.getSelectedItem().toString();
            }
        });

        subjectSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                usersubject = subjectSpinner.getSelectedItem().toString();
            }
        });

        gradeSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                usergrade = gradeSpinner.getSelectedItem().toString();
            }
        });
    }

    /**
     * Sets up the listener for radio button changes.
     */
    private void setupRadioGroupListener() {
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                radioButton = radioGroup.findViewById(i);
                Toast.makeText(getContext(), "Selected Radio Button is : " + radioButton.getText(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Configures the schedule button with validation and submission logic.
     */
    private void configureScheduleButton() {
        Calendar calendarInstance = Calendar.getInstance();
        scheduleButton.setOnClickListener(view -> {
            intstarttime = Integer.valueOf(startTime.substring(0, 2));
            intendtime = Integer.valueOf(endTime.substring(0, 2));

            if (isTimeSelectionValid(intstarttime, intendtime, calendarInstance)) {
                persona = radioTutor.isChecked() ? "tutor" : "student";
                sessionId = dbhandler.addScheduleSession(userId[0], date, startTime, endTime, usergrade, usersubject, persona + "Schedules");
                Toast.makeText(getContext(), "Added " + persona + " schedule", Toast.LENGTH_SHORT).show();

                if (dbhandler.checkMatch(sessionId, persona)) {
                    Toast.makeText(getContext(), "Appointment created!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "No match found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Value is impossible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Validates if the selected time range is valid.
     *
     * @param startTime       The selected start time.
     * @param endTime         The selected end time.
     * @param calendarInstance The current calendar instance.
     * @return True if the time range is valid; otherwise, false.
     */
    private boolean isTimeSelectionValid(int startTime, int endTime, Calendar calendarInstance) {
        return startTime < endTime || (startTime > calendarInstance.get(Calendar.HOUR_OF_DAY) && daydate != calendarInstance.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * Formats the calendar instance date.
     *
     * @param calendarInstance The calendar instance to format.
     * @return The formatted date string.
     */
    private String formatDate(Calendar calendarInstance) {
        return calendarInstance.get(Calendar.DAY_OF_MONTH) + "-" + (calendarInstance.get(Calendar.MONTH) + 1) + "-" + calendarInstance.get(Calendar.YEAR);
    }

    /**
     * Custom listener class for handling spinner selections.
     */
    private abstract class SimpleItemSelectedListener implements AdapterView.OnItemSelectedListener {
        @Override
        public void onNothingSelected(AdapterView<?> parent) {}
    }
}
