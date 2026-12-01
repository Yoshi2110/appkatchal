package com.example.appkatchal;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class InfoActivity extends AppCompatActivity {

    private TextView tvDiagnostics;
    private Button btnBackInfo;
    private BluetoothManager bluetoothManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_info);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bluetoothManager = BluetoothManager.getInstance();

        tvDiagnostics = findViewById(R.id.tvDiagnostics);
        btnBackInfo = findViewById(R.id.btnBackInfo);

        updateDiagnostics();

        btnBackInfo.setOnClickListener(v -> finish());
    }

    private void updateDiagnostics() {
        boolean btEnabled = bluetoothManager.isBluetoothEnabled();
        boolean connected = bluetoothManager.isConnected();

        String diagText = "• Bluetooth Habilitado: " + (btEnabled ? "Sim (Ligado)" : "Não (Desligado)") + "\n" +
                "• Status da Conexão BLE: " + (connected ? "Conectado ao ESP32-C3" : "Desconectado") + "\n" +
                "• GATT Client & Scanner: Ativos\n" +
                "• UUIDs Configurados: Nordic UART Service (6e400001)";
        tvDiagnostics.setText(diagText);
    }
}
