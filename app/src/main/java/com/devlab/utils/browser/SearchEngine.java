package com.devlab.utils.browser;

import android.net.Uri;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class SearchEngine {
    //SearchEngine suggestion
    public final String urlGoogleSuggestion="https://suggestqueries.google.com/complete/search?client=firefox&hl=";
    public final String urlDuckDuckGoSuggestion="https://duckduckgo.com/ac/?q=";
    public final String urlYandexSuggestion="https://suggest.yandex.com/suggest-ff.cgi?uil=";
    public final String urlYahooSuggestion="https://search.yahoo.com/sugg/gossip/gossip-us-ff/?output=fxjson&command=";
    public final String urlBingSuggestion="https://api.bing.com/osjson.aspx?query=";

    public String getSearchSuggestion(String engine, String searchText, String lang, String country) throws UnsupportedEncodingException {
        String encode = URLEncoder.encode(searchText, "UTF-8");
        String urlString;

        if ("Google".equals(engine))
            urlString = urlGoogleSuggestion + lang + "&gl=" + country + "&q=" + encode;
        else if ("DuckDuckGo".equals(engine))
            urlString = urlDuckDuckGoSuggestion + encode + "&kl=" + country.toLowerCase() + "-" + lang.toLowerCase();
        else if ("Yandex".equals(engine))
            urlString = urlYandexSuggestion + lang + "&part=" + encode;
        else if ("Yahoo".equals(engine))
            urlString = urlYahooSuggestion + encode;
        else
            urlString = urlBingSuggestion + encode + "&mkt=" + lang + "-" + country.toUpperCase(); // Bing is default

        return urlString;
    }


    //Searchengine endpoint
    public final String urlBing= "https://www.bing.com/search?q=";
    public final String urlDuckDuckGo = "https://duckduckgo.com/?q=";
    public final String urlGoogle = "https://www.google.com/search?q=";
    public final String urlYandex = "https://yandex.com/search/?text=";
    public final String urlYahoo = "https://search.yahoo.com/search?p=";
    public String getSearchUrl(String input, String searchEngine) {
        input = input.trim();
        if (input.isEmpty()) {
            return "about:blank";
        }
        // Check whether input is already a URL
        if (input.startsWith("https://") || input.startsWith("http://")) {
            return input;
        }
        // Check whether input looks like a domain
        if (input.matches("^[\\w-]+(\\.[\\w-]+)+.*$")) {
            return "https://" + input;
        }
        String query = Uri.encode(input);
        switch (searchEngine) {
            case "Bing": return  urlBing + query;
            case "DuckDuckGo": return urlDuckDuckGo + query;
            case "Google": return urlGoogle + query;
            case "Yandex": return urlYandex + query;
            case "Yahoo": return urlYahoo + query;
            default: return urlBing + query;
        }
    }

}