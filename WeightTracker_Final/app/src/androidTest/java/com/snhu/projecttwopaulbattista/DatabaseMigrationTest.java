
package com.snhu.projecttwopaulbattista;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseMigrationTest {

    //---Test Variables---//
    private static final String TEST_DATABASE =
            "WeightTrackerMigrationTest.db";

    private Context context;
    private DataBase database;

    //---Test Setup---//
    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DATABASE);
    }

    //---Test Cleanup---//
    @After
    public void tearDown() {
        if (database != null) {
            database.close();
        }

        context.deleteDatabase(TEST_DATABASE);
    }

    //---Create Version 4 Database---//
    private void createVersion4Database(boolean missingHash) {

        SQLiteOpenHelper oldHelper = new SQLiteOpenHelper(
                context, TEST_DATABASE, null, 4) {

            @Override
            public void onCreate(SQLiteDatabase db) {

                db.execSQL(
                        "CREATE TABLE users (" +
                                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "username TEXT UNIQUE, " +
                                "password TEXT, " +
                                "password_hash TEXT, " +
                                "goal_weight FLOAT)"
                );

                db.execSQL(
                        "CREATE TABLE weights (" +
                                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "user_id INTEGER NOT NULL, " +
                                "date TEXT NOT NULL, " +
                                "weight REAL NOT NULL CHECK(weight > 0), " +
                                "FOREIGN KEY(user_id) REFERENCES users(_id))"
                );
            }

            @Override
            public void onUpgrade(SQLiteDatabase db,
                                  int oldVersion, int newVersion) {
                throw new IllegalStateException(
                        "Unexpected old database upgrade"
                );
            }
        };

        try {
            SQLiteDatabase db = oldHelper.getWritableDatabase();

            //---Create Existing User---//
            db.execSQL(
                    "INSERT INTO users " +
                            "(_id, username, password, password_hash, goal_weight) " +
                            "VALUES (7, 'testUser', 'oldPlaintext', " +
                            (missingHash ? "NULL" : "'testHash'") +
                            ", 175)"
            );

            //---Create Existing Weight Records---//
            db.execSQL(
                    "INSERT INTO weights " +
                            "(_id, user_id, date, weight) " +
                            "VALUES (21, 7, '11/1/2026', 200)"
            );

            db.execSQL(
                    "INSERT INTO weights " +
                            "(_id, user_id, date, weight) " +
                            "VALUES (22, 7, '11/8/2026', 198)"
            );

        } finally {
            oldHelper.close();
        }
    }

    //---Record Preservation Test---//
    @Test
    public void migrationPreservesExistingRecords() {

        createVersion4Database(false);

        database = new DataBase(context, TEST_DATABASE);
        SQLiteDatabase db = database.getWritableDatabase();

        assertEquals(5, db.getVersion());

        //---Verify User Data---//
        try (Cursor cursor = db.rawQuery(
                "SELECT _id, username, password_hash, goal_weight " +
                        "FROM users", null)) {

            assertTrue(cursor.moveToFirst());

            assertEquals(7, cursor.getInt(0));
            assertEquals("testUser", cursor.getString(1));
            assertEquals("testHash", cursor.getString(2));
            assertEquals(175f, cursor.getFloat(3), 0.001f);

            assertFalse(cursor.moveToNext());
        }

        //---Verify Weight Records---//
        try (Cursor cursor = db.rawQuery(
                "SELECT _id, user_id, date, weight " +
                        "FROM weights ORDER BY _id", null)) {

            assertTrue(cursor.moveToFirst());

            assertEquals(21, cursor.getInt(0));
            assertEquals(7, cursor.getInt(1));
            assertEquals("11/1/2026", cursor.getString(2));
            assertEquals(200f, cursor.getFloat(3), 0.001f);

            assertTrue(cursor.moveToNext());

            assertEquals(22, cursor.getInt(0));
            assertEquals(7, cursor.getInt(1));
            assertEquals("11/8/2026", cursor.getString(2));
            assertEquals(198f, cursor.getFloat(3), 0.001f);

            assertFalse(cursor.moveToNext());
        }
    }

    //---Legacy Column Removal Test---//
    @Test
    public void migrationRemovesPlaintextPasswordColumn() {

        createVersion4Database(false);

        database = new DataBase(context, TEST_DATABASE);
        SQLiteDatabase db = database.getWritableDatabase();

        boolean passwordColumnExists = false;
        boolean hashColumnExists = false;

        try (Cursor cursor = db.rawQuery(
                "PRAGMA table_info(users)", null)) {

            while (cursor.moveToNext()) {

                String columnName = cursor.getString(1);

                if (columnName.equals("password")) {
                    passwordColumnExists = true;
                }

                if (columnName.equals("password_hash")) {
                    hashColumnExists = true;
                }
            }
        }

        assertFalse(passwordColumnExists);
        assertTrue(hashColumnExists);
    }

    //---Failed Migration Rollback Test---//
    @Test
    public void missingHashPreventsMigration() {

        createVersion4Database(true);

        database = new DataBase(context, TEST_DATABASE);

        try {
            database.getWritableDatabase();
            fail("Migration should reject accounts without hashes");

        } catch (IllegalStateException expected) {
            //---Migration Rejected---//
        }

        database.close();
        database = null;

        SQLiteDatabase db = SQLiteDatabase.openDatabase(
                context.getDatabasePath(TEST_DATABASE).getPath(),
                null,
                SQLiteDatabase.OPEN_READONLY
        );

        try {
            assertEquals(4, db.getVersion());

            try (Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM weights", null)) {

                assertTrue(cursor.moveToFirst());
                assertEquals(2, cursor.getInt(0));
            }

            try (Cursor cursor = db.rawQuery(
                    "SELECT password FROM users WHERE _id = 7",
                    null)) {

                assertTrue(cursor.moveToFirst());
                assertEquals("oldPlaintext", cursor.getString(0));
            }

        } finally {
            db.close();
        }
    }

    //---Fresh Database Schema Test---//
    @Test
    public void freshDatabaseHasNoPlaintextPasswordColumn() {

        database = new DataBase(context, TEST_DATABASE);
        SQLiteDatabase db = database.getWritableDatabase();

        assertEquals(5, db.getVersion());

        boolean passwordColumnExists = false;

        try (Cursor cursor = db.rawQuery(
                "PRAGMA table_info(users)", null)) {

            while (cursor.moveToNext()) {

                if ("password".equals(cursor.getString(1))) {
                    passwordColumnExists = true;
                }
            }
        }

        assertFalse(passwordColumnExists);
    }
}
