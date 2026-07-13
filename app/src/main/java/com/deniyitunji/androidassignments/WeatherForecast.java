package com.deniyitunji.androidassignments;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherForecast extends AppCompatActivity {

    private static final String ACTIVITY_NAME = "WeatherForecast";
    private static final String API_KEY = "8d84934794bbce2e2baebadd7fa459ca";

    private ImageView weatherImage;
    private TextView cityNameText;
    private TextView currentTemperatureText;
    private TextView minTemperatureText;
    private TextView maxTemperatureText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_forecast);

        weatherImage = findViewById(R.id.weatherImage);
        cityNameText = findViewById(R.id.cityNameText);
        currentTemperatureText = findViewById(R.id.currentTemperature);
        minTemperatureText = findViewById(R.id.minTemperature);
        maxTemperatureText = findViewById(R.id.maxTemperature);
        progressBar = findViewById(R.id.weatherProgressBar);

        progressBar.setVisibility(View.VISIBLE);

        String city = getIntent().getStringExtra("city");
        if (city == null || city.isEmpty()) {
            city = "Ottawa";
        }
        cityNameText.setText(city);

        String url = "http://api.openweathermap.org/data/2.5/weather?q="
                + city.toLowerCase().replace(" ", "%20")
                + ",ca&APPID=" + API_KEY + "&mode=xml&units=metric";

        Log.i(ACTIVITY_NAME, "URL used: " + url);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        new ForecastQuery().execute(url);
    }

    public boolean fileExistance(String fname) {
        File file = getBaseContext().getFileStreamPath(fname);
        return file.exists();
    }

    private class ForecastQuery extends AsyncTask<String, Integer, String> {

        private String currentTemp;
        private String minTemp;
        private String maxTemp;
        private Bitmap weatherBitmap;
        private String iconName;

        @Override
        protected String doInBackground(String... args) {
            try {
                URL url = new URL(args[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(10000);
                conn.setConnectTimeout(15000);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.connect();

                int responseCode = conn.getResponseCode();
                Log.i(ACTIVITY_NAME, "HTTP response code: " + responseCode);
                if (responseCode != 200) {
                    Log.e(ACTIVITY_NAME, "Server returned HTTP " + responseCode + " — check API key");
                    return "error";
                }

                InputStream inputStream = conn.getInputStream();

                XmlPullParser parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
                parser.setInput(inputStream, null);

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tagName = parser.getName();

                        if ("temperature".equalsIgnoreCase(tagName)) {
                            currentTemp = parser.getAttributeValue(null, "value");
                            publishProgress(25);
                            Thread.sleep(500);

                            minTemp = parser.getAttributeValue(null, "min");
                            publishProgress(50);
                            Thread.sleep(500);

                            maxTemp = parser.getAttributeValue(null, "max");
                            publishProgress(75);
                            Thread.sleep(500);

                            Log.i(ACTIVITY_NAME, "Current: " + currentTemp
                                    + ", Min: " + minTemp + ", Max: " + maxTemp);
                        } else if ("weather".equalsIgnoreCase(tagName)) {
                            iconName = parser.getAttributeValue(null, "icon");
                            Log.i(ACTIVITY_NAME, "Icon name from XML: " + iconName);
                        }
                    }
                    eventType = parser.next();
                }

                inputStream.close();

                if (iconName != null && !iconName.isEmpty()) {
                    String fileName = iconName + ".png";
                    Log.i(ACTIVITY_NAME, "Looking for file: " + fileName);

                    if (fileExistance(fileName)) {
                        Log.i(ACTIVITY_NAME, "Image found locally, loading from disk");
                        FileInputStream fis = null;
                        try {
                            fis = openFileInput(fileName);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        weatherBitmap = BitmapFactory.decodeStream(fis);
                        if (fis != null) fis.close();
                    } else {
                        Log.i(ACTIVITY_NAME, "Image not found locally, downloading from server");
                        String imageUrl = "http://openweathermap.org/img/w/" + iconName + ".png";
                        weatherBitmap = getImage(imageUrl);

                        if (weatherBitmap != null) {
                            FileOutputStream outputStream = openFileOutput(fileName,
                                    Context.MODE_PRIVATE);
                            weatherBitmap.compress(Bitmap.CompressFormat.PNG, 80, outputStream);
                            outputStream.flush();
                            outputStream.close();
                            Log.i(ACTIVITY_NAME, "Image saved to internal storage: " + fileName);
                        }
                    }
                }

                Thread.sleep(500);
                publishProgress(100);

            } catch (Exception e) {
                Log.e(ACTIVITY_NAME, "Error in doInBackground: " + e.getMessage(), e);
            }

            return "done";
        }

        @Override
        protected void onProgressUpdate(Integer... value) {
            super.onProgressUpdate(value);
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setProgress(value[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (currentTemp != null) currentTemperatureText.setText("Current: " + currentTemp + "°C");
            if (minTemp != null) minTemperatureText.setText("Min: " + minTemp + "°C");
            if (maxTemp != null) maxTemperatureText.setText("Max: " + maxTemp + "°C");
            if (weatherBitmap != null) weatherImage.setImageBitmap(weatherBitmap);
            progressBar.setVisibility(View.INVISIBLE);
            Log.i(ACTIVITY_NAME, "onPostExecute complete");
        }
    }

    private static Bitmap getImage(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoInput(true);
            conn.connect();
            InputStream input = conn.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            Log.e(ACTIVITY_NAME, "Image download failed: " + e.getMessage(), e);
            return null;
        }
    }
}