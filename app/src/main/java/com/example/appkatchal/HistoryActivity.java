package com.example.appkatchal;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewLogs;
    private Button btnClearHistory, btnBackHistory;
    private HistoryManager historyManager;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        historyManager = new HistoryManager(this);

        initViews();
        loadLogs();
        setupListeners();
    }

    private void initViews() {
        listViewLogs = findViewById(R.id.listViewLogs);
        btnClearHistory = findViewById(R.id.btnClearHistory);
        btnBackHistory = findViewById(R.id.btnBackHistory);
    }

    private void loadLogs() {
        List<String> logs = historyManager.getLogs();
        if (logs.isEmpty()) {
            logs.add("Nenhum histórico de conexão registrado.");
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, logs);
        listViewLogs.setAdapter(adapter);
    }

    private void setupListeners() {
        btnClearHistory.setOnClickListener(v -> {
            historyManager.clearLogs();
            loadLogs();
            Toast.makeText(this, "Histórico limpo com sucesso!", Toast.LENGTH_SHORT).show();
        });

        btnBackHistory.setOnClickListener(v -> finish());
    }
}
