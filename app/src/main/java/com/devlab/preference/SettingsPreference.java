package com.devlab.preference;
import android.content.Context;
import android.content.SharedPreferences;

public class SettingsPreference {
    private static final String PREF_NAME = "app_settings";
    private static final String KEY_SEARCH_TYPE = "search_type";
    private final SharedPreferences preferences;
    public SettingsPreference(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    //Search Engine Store
    public void setSearchType(String value) {preferences.edit().putString(KEY_SEARCH_TYPE, value).apply();}
    public String getSearchType() {
        return preferences.getString(KEY_SEARCH_TYPE, "Bing");
    }

    //-------------------------------------------------------------
    //------------------Proxy Settings Store-----------------------
    //------------------------------------------------------------- proxy enable
    public boolean getProxyEnabled() { return preferences.getBoolean("proxy_enabled", false); }
    public void setProxyEnabled(boolean v) { preferences.edit().putBoolean("proxy_enabled", v).apply(); }

    //Proxy Type
    public String getProxyType() { return preferences.getString("proxy_type", "http"); }
    public void setProxyType(String v) { preferences.edit().putString("proxy_type", v).apply(); }

    //Proxy Host
    public String getProxyHost() { return preferences.getString("proxy_host", ""); }
    public void setProxyHost(String v) { preferences.edit().putString("proxy_host", v).apply(); }

    //Proxy Port
    public String getProxyPort() { return preferences.getString("proxy_port", ""); }
    public void setProxyPort(String v) { preferences.edit().putString("proxy_port", v).apply(); }

    //Proxy User
    public String getProxyUser() { return preferences.getString("proxy_user", ""); }
    public void setProxyUser(String v) { preferences.edit().putString("proxy_user", v).apply(); }

    //Proxy Password
    public String getProxyPass() { return preferences.getString("proxy_pass", ""); }
    public void setProxyPass(String v) { preferences.edit().putString("proxy_pass", v).apply(); }

}
