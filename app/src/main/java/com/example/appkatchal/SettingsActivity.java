package com.example.appkatchal;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private SeekBar seekBarMaxSpeed;
    private TextView tvMaxSpeedValue;
    private EditText etCmdForward, etCmdBackward, etCmdLeft, etCmdRight, etCmdStop;
    private Button btnSaveSettings;

    private CommandManager commandManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        commandManager = new CommandManager(this);

        initViews();
        loadValues();
        setupListeners();
    }

    private void initViews() {
        seekBarMaxSpeed = findViewById(R.id.seekBarMaxSpeed);
        tvMaxSpeedValue = findViewById(R.id.tvMaxSpeedValue);
        etCmdForward = findViewById(R.id.etCmdForward);
        etCmdBackward = findViewById(R.id.etCmdBackward);
        etCmdLeft = findViewById(R.id.etCmdLeft);
        etCmdRight = findViewById(R.id.etCmdRight);
        etCmdStop = findViewById(R.id.etCmdStop);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);
    }

    private void loadValues() {
        int maxSpeed = commandManager.getMaxSpeed();
        seekBarMaxSpeed.setProgress(maxSpeed);
        tvMaxSpeedValue.setText(maxSpeed + " / 255");

        etCmdForward.setText(commandManager.getForwardCommand());
        etCmdBackward.setText(commandManager.getBackwardCommand());
        etCmdLeft.setText(commandManager.getLeftCommand());
        etCmdRight.setText(commandManager.getRightCommand());
        etCmdStop.setText(commandManager.getStopCommand());
    }

    private void setupListeners() {
        seekBarMaxSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvMaxSpeedValue.setText(progress + " / 255");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSaveSettings.setOnClickListener(v -> {
            int speed = seekBarMaxSpeed.getProgress();
            String fwd = etCmdForward.getText().toString();
            String bwd = etCmdBackward.getText().toString();
            String left = etCmdLeft.getText().toString();
            String right = etCmdRight.getText().toString();
            String stop = etCmdStop.getText().toString();

            commandManager.setMaxSpeed(speed);
            commandManager.saveCommands(fwd, bwd, left, right, stop);
            BluetoothManager.getInstance().setStopCommand(stop);

            Toast.makeText(this, "Settings saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
