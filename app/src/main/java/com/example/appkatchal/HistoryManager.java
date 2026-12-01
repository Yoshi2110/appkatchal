package com.example.appkatchal;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Manages storage and retrieval of Bluetooth connection history logs using SharedPreferences.
 */
public class HistoryManager {

    private static final String PREF_NAME = "DecaBotHistoryPrefs";
    private static final String KEY_LOGS = "connection_logs";

    private final SharedPreferences prefs;

    public HistoryManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void addLog(String status, String details) {
        String timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        String logEntry = "[" + timestamp + "] " + status + " - " + details;

        List<String> logs = getLogs();
        logs.add(0, logEntry); // Add newest first

        // Keep last 50 logs max
        if (logs.size() > 50) {
            logs = logs.subList(0, 50);
        }

        prefs.edit().putStringSet(KEY_LOGS, new HashSet<>(logs)).apply();
    }

    public List<String> getLogs() {
        Set<String> logSet = prefs.getStringSet(KEY_LOGS, new HashSet<>());
        List<String> logs = new ArrayList<>(logSet);
        // Sort chronologically/reverse if needed; since it's a Set, we can maintain order via prefix or list
        return logs;
    }

    public void clearLogs() {
        prefs.edit().remove(KEY_LOGS).apply();
    }
}
