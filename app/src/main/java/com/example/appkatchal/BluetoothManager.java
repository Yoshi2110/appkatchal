package com.example.appkatchal;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Manages Bluetooth Low Energy (BLE) communication with ESP32-C3 Super Mini.
 * Handles BLE scanning, GATT connection, service/characteristic discovery, and data transmission.
 */
public class BluetoothManager {

    private static final String TAG = "BLEManager";

    // Common UUIDs for Nordic UART Service used by ESP32 BLE UART firmware
    public static final UUID UART_SERVICE_UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID UART_TX_CHAR_UUID  = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e"); // Write

    private static BluetoothManager instance;

    private final BluetoothAdapter bluetoothAdapter;
    private BluetoothLeScanner bleScanner;
    private BluetoothGatt bluetoothGatt;
    private BluetoothGattCharacteristic txCharacteristic;

    private Context context;
    private BluetoothCallback callback;
    private boolean isScanning = false;
    private boolean isConnected = false;
    private String stopCommand = "S";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<BluetoothDevice> scannedDevices = new ArrayList<>();

    public interface BluetoothCallback {
        void onScanStateChanged(boolean scanning);
        void onDeviceFound(BluetoothDevice device);
        void onConnectionStateChanged(int state, String statusMessage); // 0: Disc, 1: Connecting, 2: Connected
        void onDataReceived(String data);
    }

    private BluetoothManager() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null) {
            bleScanner = bluetoothAdapter.getBluetoothLeScanner();
        }
    }

    public static synchronized BluetoothManager getInstance() {
        if (instance == null) {
            instance = new BluetoothManager();
        }
        return instance;
    }

    public void init(Context context) {
        if (context != null) {
            this.context = context.getApplicationContext();
        }
    }

    public void setCallback(BluetoothCallback callback) {
        this.callback = callback;
    }

    public void setStopCommand(String stopCmd) {
        if (stopCmd != null && !stopCmd.isEmpty()) {
            this.stopCommand = stopCmd;
        }
    }

    public boolean isBluetoothEnabled() {
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled();
    }

    @SuppressLint("MissingPermission")
    public void startScan() {
        if (bluetoothAdapter == null || !isBluetoothEnabled() || isScanning) return;

        scannedDevices.clear();
        isScanning = true;
        if (callback != null) {
            callback.onScanStateChanged(true);
        }

        if (bleScanner == null) {
            bleScanner = bluetoothAdapter.getBluetoothLeScanner();
        }

        if (bleScanner != null) {
            bleScanner.startScan(scanCallback);
            mainHandler.postDelayed(this::stopScan, 10000);
        }
    }

    @SuppressLint("MissingPermission")
    public void stopScan() {
        if (!isScanning) return;
        isScanning = false;
        if (bleScanner != null) {
            bleScanner.stopScan(scanCallback);
        }
        if (callback != null) {
            callback.onScanStateChanged(false);
        }
    }

    private final ScanCallback scanCallback = new ScanCallback() {
        @SuppressLint("MissingPermission")
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            super.onScanResult(callbackType, result);
            BluetoothDevice device = result.getDevice();
            if (device != null && !scannedDevices.contains(device)) {
                scannedDevices.add(device);
                if (callback != null) {
                    callback.onDeviceFound(device);
                }
            }
        }
    };

    @SuppressLint("MissingPermission")
    public void connect(BluetoothDevice device) {
        if (device == null) return;
        stopScan();

        if (isConnected && bluetoothGatt != null) {
            disconnect();
        }

        if (callback != null) {
            callback.onConnectionStateChanged(1, "Conectando…");
        }

        if (context != null) {
            bluetoothGatt = device.connectGatt(context, false, gattCallback);
        }
    }

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            super.onConnectionStateChange(gatt, status, newState);
            if (context != null) {
                HistoryManager history = new HistoryManager(context);
                if (status != 0) {
                    history.addLog("ERRO BLE", "Status: " + status);
                } else if (newState == BluetoothProfile.STATE_CONNECTED) {
                    history.addLog("CONECTADO", "Dispositivo ESP32-C3 conectado");
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    history.addLog("DESCONECTADO", "Sessão encerrada");
                }
            }

            if (newState == BluetoothProfile.STATE_CONNECTED) {
                isConnected = true;
                Log.d(TAG, "Connected to BLE device");
                if (callback != null) {
                    callback.onConnectionStateChanged(2, "Conectado");
                }
                gatt.discoverServices();
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                isConnected = false;
                txCharacteristic = null;
                Log.d(TAG, "Disconnected from BLE device");
                if (callback != null) {
                    callback.onConnectionStateChanged(0, "Desconectado");
                }
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            super.onServicesDiscovered(gatt, status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                BluetoothGattService service = gatt.getService(UART_SERVICE_UUID);
                if (service != null) {
                    txCharacteristic = service.getCharacteristic(UART_TX_CHAR_UUID);
                    Log.d(TAG, "UART TX Characteristic found");
                } else {
                    for (BluetoothGattService s : gatt.getServices()) {
                        for (BluetoothGattCharacteristic c : s.getCharacteristics()) {
                            int props = c.getProperties();
                            if ((props & BluetoothGattCharacteristic.PROPERTY_WRITE) > 0 ||
                                    (props & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) > 0) {
                                txCharacteristic = c;
                                Log.d(TAG, "Fallback Writable Characteristic found: " + c.getUuid());
                                break;
                            }
                        }
                        if (txCharacteristic != null) break;
                    }
                }
            }
        }
    };

    @SuppressLint("MissingPermission")
    public void disconnect() {
        if (isConnected && bluetoothGatt != null && txCharacteristic != null) {
            try {
                txCharacteristic.setValue(stopCommand.getBytes());
                txCharacteristic.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
                bluetoothGatt.writeCharacteristic(txCharacteristic);
                Thread.sleep(50);
            } catch (Exception e) {
                Log.e(TAG, "Error sending stop on disconnect", e);
            }
        }

        isConnected = false;
        if (bluetoothGatt != null) {
            bluetoothGatt.disconnect();
            bluetoothGatt.close();
            bluetoothGatt = null;
        }
        txCharacteristic = null;

        if (callback != null) {
            callback.onConnectionStateChanged(0, "Desconectado");
        }
    }

    @SuppressLint("MissingPermission")
    public void sendData(String data) {
        if (!isConnected || bluetoothGatt == null || txCharacteristic == null) {
            Log.w(TAG, "Cannot send BLE data: not connected or characteristic null");
            return;
        }

        txCharacteristic.setValue(data.getBytes());
        txCharacteristic.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
        boolean success = bluetoothGatt.writeCharacteristic(txCharacteristic);
        Log.d(TAG, "Sent BLE data: " + data + " | Success: " + success);
    }

    public boolean isConnected() {
        return isConnected;
    }
}
