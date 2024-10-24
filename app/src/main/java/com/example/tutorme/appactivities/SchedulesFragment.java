package com.example.tutorme.appactivities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tutorme.R;

public class SchedulesFragment extends Fragment {

    private CalendarView calendar;
    private TextView dateView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.activity_schedule, container, false);

        calendar = rootView.findViewById(R.id.scheduleCalendar);
        dateView = rootView.findViewById(R.id.textView3);

        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String date = dayOfMonth + "-" + (month + 1) + "-" + year;
            dateView.setText(date);
        });

        Spinner startDropdown = rootView.findViewById(R.id.startTimeSpinner);
        Spinner endDropdown = rootView.findViewById(R.id.endTimeSpinner);

        String[] items = new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00",
                "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, items);
        startDropdown.setAdapter(adapter);
        endDropdown.setAdapter(adapter);

        startDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                dateView.setText(adapterView.getItemAtPosition(i).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        return rootView;
    }
}
