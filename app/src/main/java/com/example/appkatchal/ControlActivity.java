package com.example.appkatchal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ControlActivity extends AppCompatActivity {

    private TextView tvControlStatus, tvSpeedValue;
    private SeekBar seekBarControlSpeed;
    private ImageButton btnControlGear;
    private FrameLayout layoutControls;
    private Button btnForward, btnBackward, btnLeft, btnRight, btnStop, btnBuzzer;

    private BluetoothManager bluetoothManager;
    private CommandManager commandManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_control);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bluetoothManager = BluetoothManager.getInstance();
        commandManager = new CommandManager(this);

        initViews();
        setupListeners();
        updateConnectionStatus();

        layoutControls.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                layoutControls.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                loadButtonPositions();
            }
        });
    }

    private void initViews() {
        tvControlStatus = findViewById(R.id.tvControlStatus);
        tvSpeedValue = findViewById(R.id.tvSpeedValue);
        seekBarControlSpeed = findViewById(R.id.seekBarControlSpeed);
        btnControlGear = findViewById(R.id.btnControlGear);
        layoutControls = findViewById(R.id.layoutControls);

        btnForward = findViewById(R.id.btnForward);
        btnBackward = findViewById(R.id.btnBackward);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);
        btnStop = findViewById(R.id.btnStop);
        btnBuzzer = findViewById(R.id.btnBuzzer);

        int maxSpeed = commandManager.getMaxSpeed();
        seekBarControlSpeed.setProgress(maxSpeed);
        tvSpeedValue.setText(String.valueOf(maxSpeed));
    }

    private void setupListeners() {
        // Gear button opens CustomizationActivity (PERSONALIZAR CONTROLES)
        btnControlGear.setOnClickListener(v -> {
            startActivity(new Intent(ControlActivity.this, CustomizationActivity.class));
        });

        seekBarControlSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSpeedValue.setText(String.valueOf(progress));
                commandManager.setMaxSpeed(progress);
                if (bluetoothManager.isConnected()) {
                    bluetoothManager.sendData("V:" + progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Movement commands
        btnForward.setOnClickListener(v -> sendCommand(commandManager.getForwardCommand()));
        btnBackward.setOnClickListener(v -> sendCommand(commandManager.getBackwardCommand()));
        btnLeft.setOnClickListener(v -> sendCommand(commandManager.getLeftCommand()));
        btnRight.setOnClickListener(v -> sendCommand(commandManager.getRightCommand()));
        btnStop.setOnClickListener(v -> sendCommand(commandManager.getStopCommand()));
        btnBuzzer.setOnClickListener(v -> sendCommand(commandManager.getBuzzerCommand()));
    }

    private void loadButtonPositions() {
        SharedPreferences prefs = getSharedPreferences(CustomizationActivity.PREF_LAYOUT, Context.MODE_PRIVATE);
        int w = layoutControls.getWidth();
        int h = layoutControls.getHeight();
        if (w <= 0 || h <= 0) return;

        boolean hasCustom = prefs.contains("Forward_x");
        if (hasCustom) {
            applyRatio(prefs, "Forward", btnForward, w, h);
            applyRatio(prefs, "Backward", btnBackward, w, h);
            applyRatio(prefs, "Left", btnLeft, w, h);
            applyRatio(prefs, "Right", btnRight, w, h);
            applyRatio(prefs, "Stop", btnStop, w, h);
            applyRatio(prefs, "Buzzer", btnBuzzer, w, h);
        } else {
            // Default landscape arrangement
            int cx = (w - btnStop.getWidth()) / 2;
            int cy = (h - btnStop.getHeight()) / 2;

            btnStop.setX(cx > 0 ? cx : 300);
            btnStop.setY(cy > 0 ? cy : 200);

            btnForward.setX(btnStop.getX());
            btnForward.setY(btnStop.getY() - 90);

            btnBackward.setX(btnStop.getX());
            btnBackward.setY(btnStop.getY() + 90);

            btnLeft.setX(btnStop.getX() - 130);
            btnLeft.setY(btnStop.getY());

            btnRight.setX(btnStop.getX() + 130);
            btnRight.setY(btnStop.getY());

            btnBuzzer.setX(btnStop.getX() + 130);
            btnBuzzer.setY(btnStop.getY() + 90);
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

    private void sendCommand(String cmd) {
        if (bluetoothManager.isConnected()) {
            bluetoothManager.sendData(cmd);
        } else {
            Toast.makeText(this, "Bluetooth BLE não conectado!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateConnectionStatus() {
        if (bluetoothManager.isConnected()) {
            tvControlStatus.setText("Conectado");
            tvControlStatus.setTextColor(getResources().getColor(R.color.decabot_success));
        } else {
            tvControlStatus.setText("Desconectado");
            tvControlStatus.setTextColor(getResources().getColor(R.color.decabot_danger));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateConnectionStatus();
        loadButtonPositions();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sendCommand(commandManager.getStopCommand());
    }
}
