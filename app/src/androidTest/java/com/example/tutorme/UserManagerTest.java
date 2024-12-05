package com.example.tutorme;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.example.tutorme.database.DBHandler;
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
public class UserManagerTest {

    @Before
    public void resetDb(){
    Context context =  ApplicationProvider.getApplicationContext();
    context.deleteDatabase("tutormedb");
    }

    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.tutorme", appContext.getPackageName());
    }

            @Test
            public void initialize() {
//            Context context = ApplicationProvider.getApplicationContext();
//            UserManager.initialize(context);
//            assertNotNull(UserManager);
            }

            @Test
            public void setProfPic() {
            }

            @Test
            public void isEmailExists() {
                Context context =  ApplicationProvider.getApplicationContext();
                Boolean emailExists;

                DBHandler dbHandler = null;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);

                emailExists = UserManager.isEmailExists("man@mail.com");
                assertTrue(emailExists);

                emailExists = UserManager.isEmailExists("test@gmail.com");
                assertFalse(emailExists);
            }


            @Test
            public void addNewUser() {
                Context context = ApplicationProvider.getApplicationContext();
                Boolean userAdded;

                UserManager.initialize(context);

                userAdded = UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);

                assertTrue(userAdded);

                String[] userString = UserManager.getProfInfoFromId("1");

                String[] actualProfile = {"man@mail.com", "Test", "me", "0", null};
                String[] fakeProfile = {"run", "away", "192465", "0", "sjos"};

                assertArrayEquals(userString, actualProfile);
                assertFalse(Arrays.equals(actualProfile, fakeProfile));

                userAdded = UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);
                assertFalse(userAdded);


            }

            @Test
            public void checkUser() {
                Context context = ApplicationProvider.getApplicationContext();
                Boolean UserResult;

                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);

                String[] userString = UserManager.getProfInfoFromId("1");

                UserResult = UserManager.checkUser("man@mail.com", "Password");

                assertTrue(UserResult);

                UserManager.deleteUser(1);

                UserResult = UserManager.checkUser("man@mail.com", "Password");

                assertFalse(UserResult);

            }

            @Test
            public void getProfInfo() {
                Context context = ApplicationProvider.getApplicationContext();

                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);

                String[] userString = UserManager.getProfInfo("man@mail.com");
                String[] actualString = {"1", "Test", "me", "0", null};
                String[] fakeString = {"this", "should", "return", "false", ":)"};

                assertArrayEquals(userString, actualString);
                assertFalse(Arrays.equals(userString, fakeString));

            }

            @Test
            public void getProfInfoFromId() {

                new UserManager();

                Context context = ApplicationProvider.getApplicationContext();
                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);



                String[] userString = UserManager.getProfInfoFromId("1");

                String[] actualProfile = {"man@mail.com", "Test", "me", "0", null};
                String[] fakeProfile = {"run", "away", "192465", "0", "sjos"};

                assertArrayEquals(userString, actualProfile);
                assertFalse(Arrays.equals(actualProfile, fakeProfile));


            }

            @Test
            public void getAllUsers() {
                Context context = ApplicationProvider.getApplicationContext();
                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test1", "me1", 0);
                UserManager.addNewUser("trial@mail.com", "Password123", "Test2", "me2", 1);
                UserManager.addNewUser("test@mail.com", "Testrun", "Test3", "me3", 2);
                UserManager.addNewUser("unit@mail.com", "Maybethis213", "Test4", "me4", 0);
                UserManager.addNewUser("works@mail.com", "MyCreditcardinfois", "Test5", "me5", 0);

                List<Integer> users;
                List<Integer> actualUsers = new ArrayList<Integer>();
                actualUsers.add(1);
                actualUsers.add(3);
                actualUsers.add(2);
                actualUsers.add(4);
                actualUsers.add(5);


                users = UserManager.getAllUsers();

                assertArrayEquals(users.toArray(), actualUsers.toArray());


            }

            @Test
            public void getUserById() {
                Context context = ApplicationProvider.getApplicationContext();
                UserManager.initialize(context);

                Map<String, String> user = new HashMap<>();
                user.put("userId", "1");
                user.put("firstName", "Test");
                user.put("lastName", "me");
                user.put("email", "man@mail.com");

                UserManager.addNewUser("man@mail.com", "Password", "Test", "me", 0);
                Map<String, String> dataUser = UserManager.getUserById(1);
                assertEquals(dataUser, user);

                UserManager.addNewUser("test@mail.com", "Testrun", "Test3", "me3", 2);
                Map<String, String> dataUser2 = UserManager.getUserById(2);
                assertNotSame(dataUser2, user);
            }

            @Test
            public void changePermissions() {
                Context context = ApplicationProvider.getApplicationContext();
                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test1", "me1", 0);
                UserManager.changePermissions(1,2);
                String[] profileInfo = UserManager.getProfInfo("man@mail.com");
                Integer role = Integer.parseInt(profileInfo[3]);
                assertEquals(Long.valueOf(role), Long.valueOf(2));

            }

            @Test
            public void deleteUser() {
                Boolean userExists;
                Context context = ApplicationProvider.getApplicationContext();
                DBHandler dbHandler;
                UserManager.initialize(context);

                UserManager.addNewUser("man@mail.com", "Password", "Test1", "me1", 0);
                userExists = UserManager.isEmailExists("man@mail.com");
                assertTrue(userExists);
                UserManager.deleteUser(1);
                userExists = UserManager.isEmailExists("man@mail.com");
                assertFalse(userExists);

            }
        }
