
package com.snhu.projecttwopaulbattista;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseSecurityTest {

    //---Test Variables---//
    private static final String TEST_DATABASE =
            "WeightTrackerSecurityTest.db";

    private Context context;
    private DataBase database;

    private int userOneId;
    private int userTwoId;
    private int weightId;


    //---Test Setup---//
    @Before
    public void setUp() {

        context = ApplicationProvider.getApplicationContext();

        // Remove any database left by an earlier test run
        context.deleteDatabase(TEST_DATABASE);

        database = new DataBase(context, TEST_DATABASE);

        // Create two independent users
        userOneId = database.loginUser(
                "testUserOne", "Password123"
        );

        userTwoId = database.loginUser(
                "testUserTwo", "Password456"
        );

        assertTrue(userOneId > 0);
        assertTrue(userTwoId > 0);
        assertNotEquals(userOneId, userTwoId);

        // Create a record belonging to user one
        assertTrue(database.addWeight(
                userOneId, "11/1/2026", 200f
        ));

        ArrayList<WeightEntry> entries =
                database.getWeightsForUser(userOneId);

        assertEquals(1, entries.size());

        weightId = entries.get(0).getId();
    }


    //---Test Cleanup---//
    @After
    public void tearDown() {

        if (database != null) {
            database.close();
        }

        if (context != null) {
            context.deleteDatabase(TEST_DATABASE);
        }
    }


    //---Authorized Update Test---//
    @Test
    public void ownerCanUpdateWeight() {

        boolean updated = database.updateWeight(
                userOneId, weightId, "11/2/2026", 195f
        );

        assertTrue(updated);

        ArrayList<WeightEntry> entries =
                database.getWeightsForUser(userOneId);

        assertEquals(1, entries.size());
        assertEquals("11/2/2026", entries.get(0).getDate());
        assertEquals(195f, entries.get(0).getWeight(), 0.001f);
    }


    //---Unauthorized Update Test---//
    @Test
    public void anotherUserCannotUpdateWeight() {

        boolean updated = database.updateWeight(
                userTwoId, weightId, "11/2/2026", 150f
        );

        assertFalse(updated);

        ArrayList<WeightEntry> entries =
                database.getWeightsForUser(userOneId);

        assertEquals(1, entries.size());
        assertEquals("11/1/2026", entries.get(0).getDate());
        assertEquals(200f, entries.get(0).getWeight(), 0.001f);
    }


    //---Authorized Delete Test---//
    @Test
    public void ownerCanDeleteWeight() {

        boolean deleted = database.deleteWeight(
                userOneId, weightId
        );

        assertTrue(deleted);
        assertTrue(
                database.getWeightsForUser(userOneId).isEmpty()
        );
    }


    //---Unauthorized Delete Test---//
    @Test
    public void anotherUserCannotDeleteWeight() {

        boolean deleted = database.deleteWeight(
                userTwoId, weightId
        );

        assertFalse(deleted);

        ArrayList<WeightEntry> entries =
                database.getWeightsForUser(userOneId);

        assertEquals(1, entries.size());
        assertEquals(weightId, entries.get(0).getId());
        assertEquals(200f, entries.get(0).getWeight(), 0.001f);
    }


    //---User Data Isolation Test---//
    @Test
    public void usersOnlyRetrieveTheirOwnWeights() {

        assertEquals(
                1,
                database.getWeightsForUser(userOneId).size()
        );

        assertTrue(
                database.getWeightsForUser(userTwoId).isEmpty()
        );
    }
}
