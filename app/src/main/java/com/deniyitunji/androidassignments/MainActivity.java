package com.deniyitunji.androidassignments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String ACTIVITY_NAME = "MainActivity";
    private static final int REQUEST_CODE_LIST_ITEMS = 10;

    // Canadian cities for the dropdown
    private static final String[] CANADIAN_CITIES = {
            "Ottawa", "Toronto", "Vancouver", "Montreal", "Calgary",
            "Edmonton", "Winnipeg", "Halifax", "Quebec City", "Waterloo",
            "Kitchener", "Hamilton", "London", "Victoria", "Saskatoon", "Regina"
    };

    private Spinner citySpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button button = findViewById(R.id.button);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListItemsActivity.class);
            startActivityForResult(intent, REQUEST_CODE_LIST_ITEMS);
        });

        Button startChatButton = findViewById(R.id.startChatButton);
        startChatButton.setOnClickListener(v -> {
            Log.i(ACTIVITY_NAME, "User clicked Start Chat");
            Intent intent = new Intent(MainActivity.this, ChatWindow.class);
            startActivity(intent);
        });

        Button testToolbarButton = findViewById(R.id.testToolbarButton);
        testToolbarButton.setOnClickListener(v -> {
            Log.i(ACTIVITY_NAME, "User clicked Test Toolbar");
            Intent intent = new Intent(MainActivity.this, TestToolbar.class);
            startActivity(intent);
        });

        // Set up city spinner
        citySpinner = findViewById(R.id.citySpinner);
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CANADIAN_CITIES);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        citySpinner.setAdapter(cityAdapter);

        Button weatherForecastButton = findViewById(R.id.weatherForecastButton);
        weatherForecastButton.setOnClickListener(v -> {
            String selectedCity = (String) citySpinner.getSelectedItem();
            Log.i(ACTIVITY_NAME, "User clicked Weather Forecast for city: " + selectedCity);
            Intent intent = new Intent(MainActivity.this, WeatherForecast.class);
            intent.putExtra("city", selectedCity);
            startActivity(intent);
        });

        Log.i(ACTIVITY_NAME, "inside onCreate");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_LIST_ITEMS) {
            Log.i(ACTIVITY_NAME, "Returned to MainActivity.onActivityResult");
            if (resultCode == RESULT_OK && data != null) {
                String messagePassed = data.getStringExtra("Response");
                if (messagePassed != null) {
                    Toast.makeText(this,
                            "ListItemsActivity passed: " + messagePassed,
                            Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override protected void onStart()   { super.onStart();   Log.i(ACTIVITY_NAME, "inside onStart"); }
    @Override protected void onResume()  { super.onResume();  Log.i(ACTIVITY_NAME, "inside onResume"); }
    @Override protected void onPause()   { super.onPause();   Log.i(ACTIVITY_NAME, "inside onPause"); }
    @Override protected void onStop()    { super.onStop();    Log.i(ACTIVITY_NAME, "inside onStop"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.i(ACTIVITY_NAME, "inside onDestroy"); }
}