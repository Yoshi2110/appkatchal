package com.example.appkatchal;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CustomizationActivity extends AppCompatActivity {

    private FrameLayout layoutCustomContainer;
    private Button btnCustomForward, btnCustomBackward, btnCustomLeft, btnCustomRight, btnCustomStop, btnCustomBuzzer;
    private Button btnRestoreDefault, btnCancelCustom, btnSaveCustom;

    private float dX, dY;
    public static final String PREF_LAYOUT = "DecaBotLayoutPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customization);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();

        layoutCustomContainer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                layoutCustomContainer.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                loadButtonPositions();
            }
        });
    }

    private void initViews() {
        layoutCustomContainer = findViewById(R.id.layoutCustomContainer);
        btnCustomForward = findViewById(R.id.btnCustomForward);
        btnCustomBackward = findViewById(R.id.btnCustomBackward);
        btnCustomLeft = findViewById(R.id.btnCustomLeft);
        btnCustomRight = findViewById(R.id.btnCustomRight);
        btnCustomStop = findViewById(R.id.btnCustomStop);
        btnCustomBuzzer = findViewById(R.id.btnCustomBuzzer);

        btnRestoreDefault = findViewById(R.id.btnRestoreDefault);
        btnCancelCustom = findViewById(R.id.btnCancelCustom);
        btnSaveCustom = findViewById(R.id.btnSaveCustom);
    }

    private void setupListeners() {
        setupDraggableButton(btnCustomForward);
        setupDraggableButton(btnCustomBackward);
        setupDraggableButton(btnCustomLeft);
        setupDraggableButton(btnCustomRight);
        setupDraggableButton(btnCustomStop);
        setupDraggableButton(btnCustomBuzzer);

        btnSaveCustom.setOnClickListener(v -> {
            saveButtonPositions();
            Toast.makeText(this, "Alterações salvas com sucesso!", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancelCustom.setOnClickListener(v -> finish());

        btnRestoreDefault.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Restaurar Padrão")
                    .setMessage("Deseja realmente restaurar a organização original dos botões?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        clearSavedPositions();
                        loadButtonPositions();
                        Toast.makeText(this, "Layout restaurado para o padrão", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });
    }

    private void setupDraggableButton(Button button) {
        button.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dX = v.getX() - event.getRawX();
                    dY = v.getY() - event.getRawY();
                    v.setAlpha(0.85f);
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float newX = event.getRawX() + dX;
                    float newY = event.getRawY() + dY;

                    float maxX = layoutCustomContainer.getWidth() - v.getWidth();
                    float maxY = layoutCustomContainer.getHeight() - v.getHeight();

                    newX = Math.max(0, Math.min(newX, maxX));
                    newY = Math.max(0, Math.min(newY, maxY));

                    v.setX(newX);
                    v.setY(newY);
                    return true;

                case MotionEvent.ACTION_UP:
                    v.setAlpha(1.0f);
                    v.performClick();
                    return true;
            }
            return false;
        });
    }

    private void saveButtonPositions() {
        SharedPreferences prefs = getSharedPreferences(PREF_LAYOUT, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        int w = layoutCustomContainer.getWidth();
        int h = layoutCustomContainer.getHeight();
        if (w <= 0 || h <= 0) return;

        editor.putFloat("Forward_x", btnCustomForward.getX() / w);
        editor.putFloat("Forward_y", btnCustomForward.getY() / h);

        editor.putFloat("Backward_x", btnCustomBackward.getX() / w);
        editor.putFloat("Backward_y", btnCustomBackward.getY() / h);

        editor.putFloat("Left_x", btnCustomLeft.getX() / w);
        editor.putFloat("Left_y", btnCustomLeft.getY() / h);

        editor.putFloat("Right_x", btnCustomRight.getX() / w);
        editor.putFloat("Right_y", btnCustomRight.getY() / h);

        editor.putFloat("Stop_x", btnCustomStop.getX() / w);
        editor.putFloat("Stop_y", btnCustomStop.getY() / h);

        editor.putFloat("Buzzer_x", btnCustomBuzzer.getX() / w);
        editor.putFloat("Buzzer_y", btnCustomBuzzer.getY() / h);

        editor.apply();
    }

    private void clearSavedPositions() {
        SharedPreferences prefs = getSharedPreferences(PREF_LAYOUT, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    private void loadButtonPositions() {
        SharedPreferences prefs = getSharedPreferences(PREF_LAYOUT, Context.MODE_PRIVATE);
        int w = layoutCustomContainer.getWidth();
        int h = layoutCustomContainer.getHeight();
        if (w <= 0 || h <= 0) return;

        boolean hasCustom = prefs.contains("Forward_x");
        if (hasCustom) {
            applyRatio(prefs, "Forward", btnCustomForward, w, h);
            applyRatio(prefs, "Backward", btnCustomBackward, w, h);
            applyRatio(prefs, "Left", btnCustomLeft, w, h);
            applyRatio(prefs, "Right", btnCustomRight, w, h);
            applyRatio(prefs, "Stop", btnCustomStop, w, h);
            applyRatio(prefs, "Buzzer", btnCustomBuzzer, w, h);
        } else {
            // Default landscape arrangement
            int cx = (w - btnCustomStop.getWidth()) / 2;
            int cy = (h - btnCustomStop.getHeight()) / 2;

            btnCustomStop.setX(cx > 0 ? cx : 300);
            btnCustomStop.setY(cy > 0 ? cy : 200);

            btnCustomForward.setX(btnCustomStop.getX());
            btnCustomForward.setY(btnCustomStop.getY() - 90);

            btnCustomBackward.setX(btnCustomStop.getX());
            btnCustomBackward.setY(btnCustomStop.getY() + 90);

            btnCustomLeft.setX(btnCustomStop.getX() - 130);
            btnCustomLeft.setY(btnCustomStop.getY());

            btnCustomRight.setX(btnCustomStop.getX() + 130);
            btnCustomRight.setY(btnCustomStop.getY());

            btnCustomBuzzer.setX(btnCustomStop.getX() + 130);
            btnCustomBuzzer.setY(btnCustomStop.getY() + 90);
        }
    }

    private void applyRatio(SharedPreferences prefs, String key, View view, int w, int h) {
        float xR = prefs.getFloat(key + "_x", -1f);
        float yR = prefs.getFloat(key + "_y", -1f);
        if (xR >= 0 && yR >= 0) {
            view.setX(xR * w);
            view.setY(yR * h);
        }
    }
}
