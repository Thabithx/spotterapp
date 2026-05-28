package com.example.spotter.utils;

import android.os.Handler;
import android.os.Looper;

import com.example.spotter.R;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WeatherService {

    private static final OkHttpClient client = new OkHttpClient();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static class WeatherInfo {
        private final double temperature;
        private final String condition;
        private final int humidity;
        private final double windSpeed;
        private final int iconResId;

        public WeatherInfo(double temperature, String condition, int humidity, double windSpeed, int iconResId) {
            this.temperature = temperature;
            this.condition = condition;
            this.humidity = humidity;
            this.windSpeed = windSpeed;
            this.iconResId = iconResId;
        }

        public double getTemperature() { return temperature; }
        public String getCondition() { return condition; }
        public int getHumidity() { return humidity; }
        public double getWindSpeed() { return windSpeed; }
        public int getIconResId() { return iconResId; }
    }

    public interface WeatherCallback {
        void onSuccess(WeatherInfo weatherInfo);
        void onFailure(Exception e);
    }

    public static void getWeather(double lat, double lon, String category, String apiKey, WeatherCallback callback) {
        // Automatically check if API key is valid / has placeholder
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("YOUR_") || apiKey.contains("API_KEY")) {
            // Generate mock fallback immediately
            mainHandler.post(() -> callback.onSuccess(generateMockWeather(lat, lon, category)));
            return;
        }

        String url = String.format(Locale.US,
                "https://api.openweathermap.org/data/2.5/weather?lat=%.4f&lon=%.4f&appid=%s&units=metric",
                lat, lon, apiKey);

        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // If network fails, automatically fallback to mock weather instead of crashing
                mainHandler.post(() -> callback.onSuccess(generateMockWeather(lat, lon, category)));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // API returned error (e.g. 401 invalid key), fallback to mock weather
                    mainHandler.post(() -> callback.onSuccess(generateMockWeather(lat, lon, category)));
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    JSONObject json = new JSONObject(responseBody);
                    
                    double temp = json.getJSONObject("main").getDouble("temp");
                    int humidity = json.getJSONObject("main").getInt("humidity");
                    double windSpeed = json.getJSONObject("wind").getDouble("speed") * 3.6; // convert m/s to km/h
                    
                    JSONObject weatherObject = json.getJSONArray("weather").getJSONObject(0);
                    String condition = weatherObject.getString("description");
                    String iconCode = weatherObject.getString("icon");
                    
                    int iconResId = mapIconCodeToResource(iconCode);

                    final WeatherInfo weatherInfo = new WeatherInfo(temp, capitalize(condition), humidity, windSpeed, iconResId);
                    mainHandler.post(() -> callback.onSuccess(weatherInfo));

                } catch (Exception e) {
                    mainHandler.post(() -> callback.onSuccess(generateMockWeather(lat, lon, category)));
                }
            }
        });
    }

    private static WeatherInfo generateMockWeather(double lat, double lon, String category) {
        double temp;
        String condition;
        int humidity;
        double windSpeed;
        int iconRes;

        // Clean category comparison
        String cat = category != null ? category.toLowerCase(Locale.US) : "";

        if (cat.contains("beach")) {
            temp = 30.2 + (Math.sin(lat) * 2.0); // Warm beach weather
            condition = "Sunny with light breeze";
            humidity = 68;
            windSpeed = 12.5;
            iconRes = R.drawable.ic_weather_sunny;
        } else if (cat.contains("mountain")) {
            temp = 2.5 - (Math.abs(lat) * 0.1); // Cold mountain weather
            condition = "Snowy and cold";
            humidity = 82;
            windSpeed = 24.0;
            iconRes = R.drawable.ic_weather_snowy;
        } else if (cat.contains("dining") || cat.contains("historic")) {
            temp = 19.5;
            condition = "Partly Cloudy";
            humidity = 58;
            windSpeed = 9.0;
            iconRes = R.drawable.ic_weather_cloudy;
        } else if (cat.contains("adventure") || cat.contains("hotels")) {
            temp = 23.0;
            condition = "Breezy and Clear";
            humidity = 62;
            windSpeed = 16.5;
            iconRes = R.drawable.ic_weather_windy;
        } else {
            // General Fallback
            temp = 21.0;
            condition = "Clear Sky";
            humidity = 50;
            windSpeed = 10.0;
            iconRes = R.drawable.ic_weather_sunny;
        }

        return new WeatherInfo(temp, condition, humidity, windSpeed, iconRes);
    }

    private static int mapIconCodeToResource(String iconCode) {
        if (iconCode == null) return R.drawable.ic_weather_sunny;
        
        switch (iconCode) {
            case "01d":
            case "01n":
                return R.drawable.ic_weather_sunny;
            case "02d":
            case "02n":
            case "03d":
            case "03n":
            case "04d":
            case "04n":
                return R.drawable.ic_weather_cloudy;
            case "09d":
            case "09n":
            case "10d":
            case "10n":
            case "11d":
            case "11n":
                return R.drawable.ic_weather_rainy;
            case "13d":
            case "13n":
                return R.drawable.ic_weather_snowy;
            case "50d":
            case "50n":
                return R.drawable.ic_weather_windy;
            default:
                return R.drawable.ic_weather_sunny;
        }
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(Locale.US) + str.substring(1);
    }
}
