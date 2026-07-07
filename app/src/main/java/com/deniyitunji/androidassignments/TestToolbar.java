package com.deniyitunji.androidassignments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class TestToolbar extends AppCompatActivity {

    private static final String TAG = "TestToolbar";
    private String snackbarMessage = "You selected item 1";
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_toolbar);

        Toolbar toolbar = findViewById(R.id.testToolbar);
        setSupportActionBar(toolbar);

        rootView = findViewById(R.id.testToolbarRoot);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view ->
                Snackbar.make(view, getString(R.string.fab_snackbar), Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Log.i(TAG, "onCreate complete");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_one) {
            Snackbar.make(rootView, snackbarMessage, Snackbar.LENGTH_LONG).show();
            Log.d(TAG, "Item 1 selected");
            return true;

        } else if (id == R.id.action_two) {
            // Builder pattern for AlertDialog
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(R.string.go_back_title);
            builder.setPositiveButton(R.string.yes, (dialog, which) -> {
                Log.d(TAG, "Item 2: user chose YES, finishing activity");
                finish();
            });
            builder.setNegativeButton(R.string.no, (dialog, which) -> {
                Log.d(TAG, "Item 2: user chose NO, doing nothing");
            });
            AlertDialog dialog = builder.create();
            dialog.show();
            return true;

        } else if (id == R.id.action_three) {
            // Custom dialog with EditText to update snackbar message
            LayoutInflater inflater = LayoutInflater.from(this);
            View customView = inflater.inflate(R.layout.custom_dialog, null);
            EditText input = customView.findViewById(R.id.newMessageInput);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(R.string.set_new_message_title);
            builder.setView(customView);
            builder.setPositiveButton(R.string.ok, (dialog, which) -> {
                String newMessage = input.getText().toString().trim();
                if (!newMessage.isEmpty()) {
                    snackbarMessage = newMessage;
                    Log.d(TAG, "Item 3: new snackbar message set to: " + snackbarMessage);
                }
            });
            builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
            builder.create().show();
            return true;

        } else if (id == R.id.action_about) {
            Toast.makeText(this, getString(R.string.about_message), Toast.LENGTH_LONG).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}