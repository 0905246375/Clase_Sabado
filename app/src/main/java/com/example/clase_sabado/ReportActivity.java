package com.example.clase_sabado;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.clase_sabado.database.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;

public class ReportActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private TextView textTotalItems, textPurchasedItems, textPendingItems, textCompletionRate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        initViews();
        setupToolbar();
        loadReportData();
    }

    private void initViews() {
        textTotalItems = findViewById(R.id.textTotalItems);
        textPurchasedItems = findViewById(R.id.textPurchasedItems);
        textPendingItems = findViewById(R.id.textPendingItems);
        textCompletionRate = findViewById(R.id.textCompletionRate);

        databaseHelper = new DatabaseHelper(this);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reporte de Compras");
        }
    }

    private void loadReportData() {
        int totalItems = databaseHelper.getTotalItems();
        int purchasedItems = databaseHelper.getPurchasedItemsCount();
        int pendingItems = databaseHelper.getPendingItemsCount();

        textTotalItems.setText(String.valueOf(totalItems));
        textPurchasedItems.setText(String.valueOf(purchasedItems));
        textPendingItems.setText(String.valueOf(pendingItems));

        // Calculate completion rate
        double completionRate = totalItems > 0 ? (double) purchasedItems / totalItems * 100 : 0;
        textCompletionRate.setText(String.format("%.1f%%", completionRate));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
