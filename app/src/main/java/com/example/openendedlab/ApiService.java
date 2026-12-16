package com.example.openendedlab;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiService {

    private final ExecutorService executor;
    private final Handler mainHandler;

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public static class RestNote {
        private final String title;
        private final String body;

        public RestNote(String title, String body) {
            this.title = title;
            this.body = body;
        }

        public String getTitle() {
            return title;
        }

        public String getBody() {
            return body;
        }
    }

    public ApiService() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void fetchEducationalQuote(ApiCallback<String> callback) {
        executor.execute(() -> {
            try {
                URL url = new URL("https://dummyjson.com/quotes/random");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONObject jsonObject = new JSONObject(response.toString());
                    String quote = jsonObject.optString("quote", "Learn continuously; knowledge is key.");
                    String author = jsonObject.optString("author", "StudyShare");
                    String result = "\"" + quote + "\" — " + author;

                    mainHandler.post(() -> callback.onSuccess(result));
                } else {
                    mainHandler.post(() -> callback.onSuccess("\"Develop a passion for learning. If you do, you will never cease to grow.\" — Anthony J. D'Angelo"));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onSuccess("\"The beautiful thing about learning is that no one can take it away from you.\" — B.B. King"));
            }
        });
    }

    public void fetchExternalStudyResources(ApiCallback<List<RestNote>> callback) {
        executor.execute(() -> {
            try {
                URL url = new URL("https://jsonplaceholder.typicode.com/posts?_limit=5");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONArray jsonArray = new JSONArray(response.toString());
                    List<RestNote> restNotes = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String title = obj.optString("title", "External Resource");
                        String body = obj.optString("body", "Educational summary content.");
                        restNotes.add(new RestNote(title, body));
                    }

                    mainHandler.post(() -> callback.onSuccess(restNotes));
                } else {
                    mainHandler.post(() -> callback.onError("REST API HTTP Error: " + responseCode));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("REST API Exception: " + e.getMessage()));
            }
        });
    }
}
