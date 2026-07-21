package com.deniyitunji.androidassignments;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ChatWindow extends AppCompatActivity {

    private static final String ACTIVITY_NAME = "ChatWindow";
    private static final int REQUEST_CODE_MESSAGE_DETAILS = 20;

    private ListView listView;
    private EditText textInput;
    private Button sendButton;
    private ArrayList<String> chatMessages;
    private ArrayList<Long> chatMessageIds;
    private ChatAdapter messageAdapter;

    private ChatDatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private Cursor cursor;   // class variable so ChatAdapter.getItemId() can use it

    // True when the tablet layout (layout-sw600dp) is loaded, i.e. FrameLayout is present
    private boolean isTablet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_window);

        listView = findViewById(R.id.chatListView);
        textInput = findViewById(R.id.chatEditText);
        sendButton = findViewById(R.id.sendButton);
        chatMessages = new ArrayList<>();
        chatMessageIds = new ArrayList<>();

        // Detect tablet vs phone by checking if FrameLayout was loaded
        FrameLayout fragmentContainer = findViewById(R.id.fragmentContainer);
        isTablet = (fragmentContainer != null);
        Log.i(ACTIVITY_NAME, "isTablet = " + isTablet);

        messageAdapter = new ChatAdapter(this);
        listView.setAdapter(messageAdapter);

        // Open the database (writeable)
        dbHelper = new ChatDatabaseHelper(this);
        database = dbHelper.getWritableDatabase();

        // Query existing messages — cursor is now a class variable
        cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);

        Log.i(ACTIVITY_NAME, "Cursor's column count = " + cursor.getColumnCount());
        for (int i = 0; i < cursor.getColumnCount(); i++) {
            Log.i(ACTIVITY_NAME, "Column name " + i + " = " + cursor.getColumnName(i));
        }

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            int messageColumnIndex = cursor.getColumnIndex(ChatDatabaseHelper.KEY_MESSAGE);
            int idColumnIndex = cursor.getColumnIndex(ChatDatabaseHelper.KEY_ID);
            String message = cursor.getString(messageColumnIndex);
            long id = cursor.getLong(idColumnIndex);
            Log.i(ACTIVITY_NAME, "SQL MESSAGE: " + message + " (id=" + id + ")");
            chatMessages.add(message);
            chatMessageIds.add(id);
            cursor.moveToNext();
        }
        // Note: cursor stays open — do NOT close it, adapter uses it
        messageAdapter.notifyDataSetChanged();

        sendButton.setOnClickListener(v -> {
            String message = textInput.getText().toString().trim();
            if (!message.isEmpty()) {
                ContentValues values = new ContentValues();
                values.put(ChatDatabaseHelper.KEY_MESSAGE, message);
                long newId = database.insert(ChatDatabaseHelper.TABLE_NAME, null, values);

                chatMessages.add(message);
                chatMessageIds.add(newId);
                refreshCursor();

                messageAdapter.notifyDataSetChanged();
                textInput.setText("");
                Log.i(ACTIVITY_NAME, "User sent message: " + message + " (id=" + newId + ")");
            }
        });

        // Handle clicks on a message
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String messageText = chatMessages.get(position);
            Log.i(ACTIVITY_NAME, "Clicked position=" + position + " id=" + id);

            Bundle bundle = new Bundle();
            bundle.putString(MessageFragment.MESSAGE_KEY, messageText);
            bundle.putLong(MessageFragment.ID_KEY, id);

            if (isTablet) {
                // Load fragment into the frame layout, pass ChatWindow reference
                MessageFragment fragment = new MessageFragment(ChatWindow.this);
                fragment.setArguments(bundle);
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, fragment)
                        .commit();
            } else {
                // Launch MessageDetails activity for the phone
                Intent intent = new Intent(ChatWindow.this, MessageDetails.class);
                intent.putExtra("dataBundle", bundle);
                startActivityForResult(intent, REQUEST_CODE_MESSAGE_DETAILS);
            }
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_MESSAGE_DETAILS
                && resultCode == MessageFragment.DELETE_RESULT_CODE
                && data != null) {
            long idToDelete = data.getLongExtra(MessageFragment.ID_KEY, -1);
            if (idToDelete != -1) {
                deleteMessageById(idToDelete);
            }
        }
    }

    /** Called by MessageFragment (tablet case) OR by onActivityResult (phone case). */
    public void deleteMessageById(long id) {
        int rowsDeleted = database.delete(
                ChatDatabaseHelper.TABLE_NAME,
                ChatDatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(id)});
        Log.i(ACTIVITY_NAME, "Deleted " + rowsDeleted + " row(s) with id=" + id);

        // Remove from in-memory lists
        int idx = chatMessageIds.indexOf(id);
        if (idx != -1) {
            chatMessageIds.remove(idx);
            chatMessages.remove(idx);
        }

        refreshCursor();
        messageAdapter.notifyDataSetChanged();
    }

    private void refreshCursor() {
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        cursor = database.rawQuery(
                "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        if (database != null && database.isOpen()) {
            database.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
        Log.i(ACTIVITY_NAME, "In onDestroy: database closed");
    }

    private class ChatAdapter extends ArrayAdapter<String> {

        public ChatAdapter(Context ctx) {
            super(ctx, 0);
        }

        @Override
        public int getCount() {
            return chatMessages.size();
        }

        @Nullable
        @Override
        public String getItem(int position) {
            return chatMessages.get(position);
        }

        /** Returns the real database row id for the item at this position. */
        @Override
        public long getItemId(int position) {
            if (cursor != null && cursor.moveToPosition(position)) {
                int idColumnIndex = cursor.getColumnIndex(ChatDatabaseHelper.KEY_ID);
                return cursor.getLong(idColumnIndex);
            }
            // Fallback to our in-memory list
            if (position < chatMessageIds.size()) {
                return chatMessageIds.get(position);
            }
            return -1;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            LayoutInflater inflater = ChatWindow.this.getLayoutInflater();
            View result;

            if (position % 2 == 0) {
                result = inflater.inflate(R.layout.chat_row_incoming, parent, false);
            } else {
                result = inflater.inflate(R.layout.chat_row_outgoing, parent, false);
            }

            TextView message = result.findViewById(R.id.message_text);
            message.setText(getItem(position));
            return result;
        }
    }
}