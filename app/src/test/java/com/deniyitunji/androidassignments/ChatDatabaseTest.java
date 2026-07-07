package com.deniyitunji.androidassignments;

import org.junit.Test;
import static org.junit.Assert.*;

public class ChatDatabaseTest {

    @Test
    public void databaseNameIsCorrect() {
        assertEquals("Messages.db", ChatDatabaseHelper.DATABASE_NAME);
    }

    @Test
    public void versionNumberIsPositive() {
        assertTrue(ChatDatabaseHelper.VERSION_NUM > 0);
    }

    @Test
    public void tableNameIsNotEmpty() {
        assertNotNull(ChatDatabaseHelper.TABLE_NAME);
        assertFalse(ChatDatabaseHelper.TABLE_NAME.isEmpty());
    }

    @Test
    public void keyIdIsUnderscoreId() {
        assertEquals("_id", ChatDatabaseHelper.KEY_ID);
    }

    @Test
    public void keyMessageIsDefined() {
        assertNotNull(ChatDatabaseHelper.KEY_MESSAGE);
        assertEquals("MESSAGE", ChatDatabaseHelper.KEY_MESSAGE);
    }

    @Test
    public void activityNameConstantIsSet() {
        assertEquals("ChatDatabaseHelper", ChatDatabaseHelper.ACTIVITY_NAME);
    }
}