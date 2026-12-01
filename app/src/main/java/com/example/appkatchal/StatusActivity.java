package com.example.appkatchal;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class StatusActivity extends AppCompatActivity {

    private TextView tvStatusConnection, tvStatusSpeed, tvStatusBattery, tvLogs;
    private BluetoothManager bluetoothManager;
    private CommandManager commandManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_status);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bluetoothManager = BluetoothManager.getInstance();
        commandManager = new CommandManager(this);

        initViews();
        updateStatusInfo();
    }

    private void initViews() {
        tvStatusConnection = findViewById(R.id.tvStatusConnection);
        tvStatusSpeed = findViewById(R.id.tvStatusSpeed);
        tvStatusBattery = findViewById(R.id.tvStatusBattery);
        tvLogs = findViewById(R.id.tvLogs);
    }

    private void updateStatusInfo() {
        boolean connected = bluetoothManager.isConnected();
        tvStatusConnection.setText("Bluetooth Connection: " + (connected ? "Connected" : "Disconnected"));
        tvStatusSpeed.setText("Current Max Speed Limit: " + commandManager.getMaxSpeed());
        tvStatusBattery.setText("Robot Battery: N/A (ESP32 telemetry)");
    }
}
