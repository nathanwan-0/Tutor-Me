package com.example.tutorme.account;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.ChatManager;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class AppointmentManagerTest {

    @Before
    public void resetDb(){
        Context context =  ApplicationProvider.getApplicationContext();
        context.deleteDatabase("tutormedb");
    }

    @Test
    public void initialize() {
    }

    @Test
    public void getAppointments() {
        Context context = ApplicationProvider.getApplicationContext();
        ScheduleManager.initialize(context);
        AppointmentManager.initialize(context);

        ScheduleManager.addScheduleSession("1","011224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        ScheduleManager.addScheduleSession("2","011224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");

        AppointmentManager.addAppointment(1,2,1,1);

        List<Map<String, Object>> appointments = AppointmentManager.getAppointments("1", "student");

        List<Map<String, String>> actualAppointments = new ArrayList<>();

        Map<String, String > appointment = new HashMap<>();
        appointment.put("appointmentId", "1");
        appointment.put("studentId", "1");
        appointment.put("tutorId", "2");
        appointment.put("studentSession", "1");
        appointment.put("tutorSession", "1");
        actualAppointments.add(appointment);

        assertEquals(appointments, actualAppointments);




    }

    @Test
    public void deleteAppointment() {
        Context context = ApplicationProvider.getApplicationContext();
        ScheduleManager.initialize(context);
        AppointmentManager.initialize(context);

        ScheduleManager.addScheduleSession("1","011224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        ScheduleManager.addScheduleSession("2","011224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");
        AppointmentManager.addAppointment(1,2,1,1);

        Boolean appointmentDeleted;

        appointmentDeleted = AppointmentManager.deleteAppointment(1);
        assertTrue(appointmentDeleted);


    }

    @Test
    public void checkMatch() {
        Context context = ApplicationProvider.getApplicationContext();
        ScheduleManager.initialize(context);
        AppointmentManager.initialize(context);

        Long sessionId = ScheduleManager.addScheduleSession("1","111224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        Long sessionId2 = ScheduleManager.addScheduleSession("2","111224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");

        Boolean isMatched = AppointmentManager.checkMatch(sessionId, "student");
        assertTrue(isMatched);

        isMatched = AppointmentManager.checkMatch(sessionId2, "tutor");
        assertFalse(isMatched);


    }

    @Test
    public void addAppointment() {

        ScheduleManager.addScheduleSession("1","011224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        ScheduleManager.addScheduleSession("2","011224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");

        AppointmentManager.addAppointment(1,2,1,1);

    }
}