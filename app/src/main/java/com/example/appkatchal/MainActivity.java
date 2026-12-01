package com.example.appkatchal;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements BluetoothManager.BluetoothCallback {

    private static final int REQUEST_BLE_PERMISSIONS = 101;

    private View viewStatusDot;
    private TextView tvConnectionStatus;
    private Button btnConnect;
    private LinearLayout boxControl, boxHistory, boxInfo;

    private BluetoothManager bluetoothManager;
    private final List<BluetoothDevice> discoveredDevices = new ArrayList<>();
    private ArrayAdapter<String> deviceListAdapter;
    private AlertDialog scanDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bluetoothManager = BluetoothManager.getInstance();
        bluetoothManager.init(this);
        bluetoothManager.setCallback(this);

        initViews();
        setupListeners();
        checkPermissions();
    }

    private void initViews() {
        viewStatusDot = findViewById(R.id.viewStatusDot);
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus);
        btnConnect = findViewById(R.id.btnConnect);
        boxControl = findViewById(R.id.boxControl);
        boxHistory = findViewById(R.id.boxHistory);
        boxInfo = findViewById(R.id.boxInfo);

        updateConnectionUI(bluetoothManager.isConnected(), "Desconectado");
    }

    private void setupListeners() {
        btnConnect.setOnClickListener(v -> {
            if (bluetoothManager.isConnected()) {
                bluetoothManager.disconnect();
            } else {
                showScanDialog();
            }
        });

        boxControl.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ControlActivity.class));
        });

        boxHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        boxInfo.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, InfoActivity.class));
        });
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN},
                        REQUEST_BLE_PERMISSIONS);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_BLE_PERMISSIONS);
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void showScanDialog() {
        if (!bluetoothManager.isBluetoothEnabled()) {
            Toast.makeText(this, "Por favor, ligue o Bluetooth primeiro", Toast.LENGTH_SHORT).show();
            return;
        }

        discoveredDevices.clear();
        List<String> deviceNames = new ArrayList<>();
        deviceListAdapter = new ArrayAdapter<>(this, android.R.layout.select_dialog_singlechoice, deviceNames);

        AlertDialog.Builder builder = new AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_Material3_Dialog);
        builder.setTitle("Procurando ESP32-C3 (BLE)…")
                .setAdapter(deviceListAdapter, (dialog, which) -> {
                    BluetoothDevice selected = discoveredDevices.get(which);
                    Toast.makeText(this, "Conectando a " + selected.getName() + "…", Toast.LENGTH_SHORT).show();
                    bluetoothManager.connect(selected);
                })
                .setOnCancelListener(dialog -> bluetoothManager.stopScan());

        scanDialog = builder.create();
        scanDialog.show();

        bluetoothManager.startScan();
    }

    private void updateConnectionUI(boolean connected, String statusMessage) {
        runOnUiThread(() -> {
            tvConnectionStatus.setText(statusMessage);
            if (connected) {
                viewStatusDot.setBackgroundResource(R.drawable.bg_indicator_dot);
                viewStatusDot.getBackground().setTint(ContextCompat.getColor(this, R.color.decabot_success));
                btnConnect.setText(R.string.btn_disconnect);
                btnConnect.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.decabot_danger));
                if (scanDialog != null && scanDialog.isShowing()) {
                    scanDialog.dismiss();
                }
            } else {
                viewStatusDot.setBackgroundResource(R.drawable.bg_indicator_dot);
                viewStatusDot.getBackground().setTint(ContextCompat.getColor(this, R.color.decabot_danger));
                btnConnect.setText(R.string.btn_connect_robot);
                btnConnect.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.decabot_purple));
            }
        });
    }

    @Override
    public void onScanStateChanged(boolean scanning) {
        runOnUiThread(() -> {
            if (!scanning && scanDialog != null && scanDialog.isShowing()) {
                if (discoveredDevices.isEmpty()) {
                    Toast.makeText(this, "Nenhum dispositivo BLE encontrado", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onDeviceFound(BluetoothDevice device) {
        runOnUiThread(() -> {
            if (!discoveredDevices.contains(device)) {
                discoveredDevices.add(device);
                String name = device.getName() != null ? device.getName() : "Dispositivo Desconhecido";
                String entry = name + "\n" + device.getAddress();
                deviceListAdapter.add(entry);
                deviceListAdapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onConnectionStateChanged(int state, String statusMessage) {
        boolean connected = (state == 2);
        updateConnectionUI(connected, statusMessage);
    }

    @Override
    public void onDataReceived(String data) {
        // Optional telemetry
    }

    @Override
    protected void onResume() {
        super.onResume();
        bluetoothManager.init(this);
        bluetoothManager.setCallback(this);
        updateConnectionUI(bluetoothManager.isConnected(), bluetoothManager.isConnected() ? "Conectado" : "Desconectado");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLE_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permissões Bluetooth concedidas", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "As permissões Bluetooth são necessárias para conectar ao DecaBot", Toast.LENGTH_LONG).show();
            }
        }
    }
}
