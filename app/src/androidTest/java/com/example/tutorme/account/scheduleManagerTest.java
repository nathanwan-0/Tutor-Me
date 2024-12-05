package com.example.tutorme.account;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class scheduleManagerTest {

    @Before
    public void resetDb(){
        Context context =  ApplicationProvider.getApplicationContext();
        context.deleteDatabase("tutormedb");
    }


//    @Test
//    public void initialize() {
//
//    }

    @Test
    public void getSessionInfo() {
        Context context = ApplicationProvider.getApplicationContext();
        ScheduleManager.initialize(context);

        Long sessionId = ScheduleManager.addScheduleSession("1","111224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        Long sessionId2 = ScheduleManager.addScheduleSession("2","111224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");
        Long sessionId3 = ScheduleManager.addScheduleSession("3","141224", "13:00","15:00","ElEMENTARY", "CHEMISTRY","studentSchedules");

        String[] session1 = ScheduleManager.getSessionInfo(sessionId, "studentSchedules");
        String[] session2 = ScheduleManager.getSessionInfo(sessionId2, "tutorSchedules");
        String[] session3 = ScheduleManager.getSessionInfo(sessionId3, "studentSchedules");

        String[] actualSession1 = {"1","111224", "8:00","10:00","HIGHSCHOOL", "MATH", null};
        String[] actualSession2 = {"2","111224", "8:00","10:00","HIGHSCHOOL", "MATH",null};
        String[] actualSession3 = {"3","141224", "13:00","15:00","ElEMENTARY", "CHEMISTRY",null};
        String[] fakeSession = {"false number", "999999", "24:00", "24:00", "MIDDLESCHOOL", "ART",null};

        assertArrayEquals(session1, actualSession1);
        assertArrayEquals(session2, actualSession2);
        assertArrayEquals(session3, actualSession3);
        assertFalse(Arrays.equals(session1, fakeSession));

    }

//    @Test
//    public void setUnavailable() {
//    }

    @Test
    public void splitSession() {
    }

//    @Test
//    public void updateSession() {
//    }

    @Test
    public void addScheduleSession() {
        Context context = ApplicationProvider.getApplicationContext();
        ScheduleManager.initialize(context);

        Long sessionId = ScheduleManager.addScheduleSession("1","011224", "8:00","10:00","HIGHSCHOOL", "MATH","studentSchedules");
        Long sessionId2 = ScheduleManager.addScheduleSession("2","011224", "8:00","10:00","HIGHSCHOOL", "MATH","tutorSchedules");
        Long sessionId3 = ScheduleManager.addScheduleSession("3","141224", "13:00","15:00","ElEMENTARY", "CHEMISTRY","studentSchedules");
        assertEquals(Long.valueOf(sessionId), Long.valueOf(1));
        assertEquals(Long.valueOf(sessionId3), Long.valueOf(2));
        // different database so should expect same value
        assertEquals(Long.valueOf(sessionId2), Long.valueOf(1));
    }

}