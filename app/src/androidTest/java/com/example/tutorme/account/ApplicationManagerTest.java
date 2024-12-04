package com.example.tutorme.account;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.example.tutorme.database.ApplicationManager;
import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.ChatManager;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class ApplicationManagerTest {

    @Before
    public void resetDb(){
        Context context =  ApplicationProvider.getApplicationContext();
        context.deleteDatabase("tutormedb");
    }

    @Test
    public void initialize() {
    }

    @Test
    public void addNewApplication() {
        Context context = ApplicationProvider.getApplicationContext();
        ApplicationManager.initialize(context);

        String gradeLevel;
        ApplicationManager.addNewApplication(1, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}), gradeLevel = "HIGHSCHOOL" );
    }

    @Test
    public void getSubjects() {
        Context context = ApplicationProvider.getApplicationContext();
        ApplicationManager.initialize(context);

        String gradeLevel;
        ApplicationManager.addNewApplication(1, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}), gradeLevel = "HIGHSCHOOL" );
        String subjects = ApplicationManager.getSubjects(1);

        System.out.println(subjects);

        String ActualSubjects = "MATH,ENGLISH,SCIENCE";

        assertEquals(subjects, ActualSubjects);

    }

    @Test
    public void getGradeLevel() {
        Context context = ApplicationProvider.getApplicationContext();
        ApplicationManager.initialize(context);

        String gradeLevelGetter;
        ApplicationManager.addNewApplication(1, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}), "HIGHSCHOOL" );
        String subjects = ApplicationManager.getSubjects(1);

        gradeLevelGetter = ApplicationManager.getGradeLevel(1);

        assertEquals("HIGHSCHOOL",gradeLevelGetter);


    }

//    @Test
//    public void handleApplications() {
//    }

    @Test
    public void getApplications() {
        Context context = ApplicationProvider.getApplicationContext();
        ApplicationManager.initialize(context);

        ApplicationManager.addNewApplication(1, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}),  "HIGHSCHOOL" );
        ApplicationManager.addNewApplication(2, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}),  "HIGHSCHOOL" );
        ApplicationManager.addNewApplication(3, Arrays.asList(new String[]{"MATH", "ENGLISH", "SCIENCE"}),  "HIGHSCHOOL" );

        List<Integer> applications = new ArrayList<>();
        applications.add(1);
        applications.add(2);
        applications.add(3);
        List<Integer> actualApplications = ApplicationManager.getApplications();

        assertEquals(applications, actualApplications);


    }

//    @Test
//    public void deleteApplication() {
//    }
}