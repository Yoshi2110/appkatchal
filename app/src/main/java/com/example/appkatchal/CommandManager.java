package com.example.appkatchal;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages command mappings (Forward, Backward, Left, Right, Stop, Buzzer, Speed)
 * using SharedPreferences.
 */
public class CommandManager {

    private static final String PREF_NAME = "DecaBotPrefs";
    private static final String KEY_CMD_FORWARD = "cmd_forward";
    private static final String KEY_CMD_BACKWARD = "cmd_backward";
    private static final String KEY_CMD_LEFT = "cmd_left";
    private static final String KEY_CMD_RIGHT = "cmd_right";
    private static final String KEY_CMD_STOP = "cmd_stop";
    private static final String KEY_CMD_BUZZER = "cmd_buzzer";
    private static final String KEY_MAX_SPEED = "max_speed";
    private static final String KEY_PROFILE = "current_profile";

    private final SharedPreferences prefs;

    public CommandManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getForwardCommand() {
        return prefs.getString(KEY_CMD_FORWARD, "F");
    }

    public String getBackwardCommand() {
        return prefs.getString(KEY_CMD_BACKWARD, "B");
    }

    public String getLeftCommand() {
        return prefs.getString(KEY_CMD_LEFT, "L");
    }

    public String getRightCommand() {
        return prefs.getString(KEY_CMD_RIGHT, "R");
    }

    public String getStopCommand() {
        return prefs.getString(KEY_CMD_STOP, "S");
    }

    public String getBuzzerCommand() {
        return prefs.getString(KEY_CMD_BUZZER, "Z");
    }

    public void saveCommands(String forward, String backward, String left, String right, String stop) {
        prefs.edit()
                .putString(KEY_CMD_FORWARD, forward)
                .putString(KEY_CMD_BACKWARD, backward)
                .putString(KEY_CMD_LEFT, left)
                .putString(KEY_CMD_RIGHT, right)
                .putString(KEY_CMD_STOP, stop)
                .apply();
    }

    public int getMaxSpeed() {
        return prefs.getInt(KEY_MAX_SPEED, 100);
    }

    public void setMaxSpeed(int speed) {
        prefs.edit().putInt(KEY_MAX_SPEED, speed).apply();
    }

    public String getCurrentProfile() {
        return prefs.getString(KEY_PROFILE, "Phone");
    }

    public void setCurrentProfile(String profile) {
        prefs.edit().putString(KEY_PROFILE, profile).apply();
    }
}
