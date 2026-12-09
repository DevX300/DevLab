package com.devlab.utils.browser;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SuggestionHelper {
    public interface Callback { void onResult(List<String> suggestions);}  // When the results are ready it brings the results as list of strings
    private static HttpURLConnection getRequest(String urlString) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();   //requests for the suggestion and gets the response
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36");
        conn.setRequestProperty("Accept", "application/json, text/javascript, */*");
        conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
        return conn;
    } // Can be later changed
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    public static void fetch(String engine, String query, Callback callback) {
        executor.execute(() -> {
            List<String> searchSuggestions = new ArrayList<>();  //Suggestion Results
            try {
                String searchText = Uri.encode(query);
                //Connect engines with search suggestion text
                String lang = "en";   // language
                String country = "us"; // country
                String urlString = new SearchEngine().getSearchSuggestion(engine, searchText, lang, country);

                HttpURLConnection conn = getRequest(urlString);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));   //reads the response with buffered reader line by line
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                //reads the json response
                while ((line = reader.readLine()) != null) stringBuilder.append(line);    //reads the entire json line by line and adds all of them to the stringbuilder
                reader.close();
                conn.disconnect();
                String jsonResponse = stringBuilder.toString();   //Adds the string builder to the string text json

                // all engines have same json data except DuckDuckGo
                if ("DuckDuckGo".equals(engine)) {    //for DuckDuckGo json access
                    JSONArray jsonArray = new JSONArray(jsonResponse);
                    for (int i = 0; i < jsonArray.length(); i++) searchSuggestions.add(jsonArray.getJSONObject(i).getString("phrase"));
                } else {
                    JSONArray jsonArray = new JSONArray(jsonResponse).getJSONArray(1);
                    for (int i = 0; i < jsonArray.length(); i++) searchSuggestions.add(jsonArray.getString(i));
                }

                searchSuggestions.removeIf(text -> text.equalsIgnoreCase(query)); // skip the exact text already typed
                if (searchSuggestions.size() > 6) searchSuggestions = new ArrayList<>(searchSuggestions.subList(0, 6));

            } catch (Exception e) {
                android.util.Log.e("SuggestionHelper", "fetch failed", e);
                searchSuggestions = new ArrayList<>(); // offline or bad response: just show nothing
            }
            List<String> finalResults = searchSuggestions;
            mainHandler.post(() -> callback.onResult(finalResults));
        });
    }

}



