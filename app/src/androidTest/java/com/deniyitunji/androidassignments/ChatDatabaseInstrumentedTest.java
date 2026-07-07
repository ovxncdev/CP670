package com.deniyitunji.androidassignments;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ChatDatabaseInstrumentedTest {

    private ChatDatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        // Delete any existing test database to start fresh
        context.deleteDatabase(ChatDatabaseHelper.DATABASE_NAME);
        dbHelper = new ChatDatabaseHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    @After
    public void tearDown() {
        if (database != null && database.isOpen()) database.close();
        if (dbHelper != null) dbHelper.close();
        context.deleteDatabase(ChatDatabaseHelper.DATABASE_NAME);
    }

    @Test
    public void databaseCreatesSuccessfully() {
        assertNotNull(database);
        assertTrue(database.isOpen());
    }

    @Test
    public void insertMessageIncreasesRowCount() {
        ContentValues values = new ContentValues();
        values.put(ChatDatabaseHelper.KEY_MESSAGE, "Test message");
        long id = database.insert(ChatDatabaseHelper.TABLE_NAME, null, values);
        assertTrue(id > 0);

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        assertEquals(1, cursor.getCount());
        cursor.close();
    }

    @Test
    public void insertedMessageMatchesRetrievedMessage() {
        String expected = "Hello, world!";
        ContentValues values = new ContentValues();
        values.put(ChatDatabaseHelper.KEY_MESSAGE, expected);
        database.insert(ChatDatabaseHelper.TABLE_NAME, null, values);

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(ChatDatabaseHelper.KEY_MESSAGE);
        String actual = cursor.getString(idx);
        cursor.close();

        assertEquals(expected, actual);
    }

    @Test
    public void cursorHasTwoColumns() {
        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        assertEquals(2, cursor.getColumnCount());
        cursor.close();
    }

    @Test
    public void multipleMessagesArePersisted() {
        String[] messages = {"first", "second", "third"};
        for (String m : messages) {
            ContentValues v = new ContentValues();
            v.put(ChatDatabaseHelper.KEY_MESSAGE, m);
            database.insert(ChatDatabaseHelper.TABLE_NAME, null, v);
        }

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        assertEquals(3, cursor.getCount());
        cursor.close();
    }
}