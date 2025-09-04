package com.example.clase_sabado;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.clase_sabado.adapter.ShoppingListAdapter;
import com.example.clase_sabado.database.DatabaseHelper;
import com.example.clase_sabado.model.ShoppingItem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ShoppingListAdapter.OnItemClickListener {

    private TextInputEditText editTextProduct;
    private MaterialButton buttonAdd, buttonFilterAll, buttonFilterPending, buttonFilterPurchased;
    private MaterialButton buttonDateFilter, buttonReport;
    private SwitchMaterial switchDarkMode;
    private RecyclerView recyclerViewShopping;

    private ShoppingListAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<ShoppingItem> shoppingItems;
    private SharedPreferences preferences;

    private String currentFilter = "all";
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDarkMode();
        setupRecyclerView();
        setupClickListeners();
        loadShoppingItems();
    }

    private void initViews() {
        editTextProduct = findViewById(R.id.editTextProduct);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonFilterAll = findViewById(R.id.buttonFilterAll);
        buttonFilterPending = findViewById(R.id.buttonFilterPending);
        buttonFilterPurchased = findViewById(R.id.buttonFilterPurchased);
        buttonDateFilter = findViewById(R.id.buttonDateFilter);
        buttonReport = findViewById(R.id.buttonReport);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        recyclerViewShopping = findViewById(R.id.recyclerViewShopping);

        databaseHelper = new DatabaseHelper(this);
        shoppingItems = new ArrayList<>();
        preferences = getSharedPreferences("app_settings", MODE_PRIVATE);
    }

    private void setupDarkMode() {
        boolean isDarkMode = preferences.getBoolean("dark_mode", false);
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // Apply saved theme
        AppCompatDelegate.setDefaultNightMode(
            isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void setupRecyclerView() {
        adapter = new ShoppingListAdapter(this, shoppingItems);
        adapter.setOnItemClickListener(this);
        recyclerViewShopping.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewShopping.setAdapter(adapter);
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(v -> addNewItem());

        buttonFilterAll.setOnClickListener(v -> {
            currentFilter = "all";
            selectedDate = "";
            updateFilterButtons();
            loadShoppingItems();
        });

        buttonFilterPending.setOnClickListener(v -> {
            currentFilter = "pending";
            selectedDate = "";
            updateFilterButtons();
            loadShoppingItems();
        });

        buttonFilterPurchased.setOnClickListener(v -> {
            currentFilter = "purchased";
            selectedDate = "";
            updateFilterButtons();
            loadShoppingItems();
        });

        buttonDateFilter.setOnClickListener(v -> showDatePicker());

        buttonReport.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReportActivity.class);
            startActivity(intent);
        });
    }

    private void addNewItem() {
        String productName = editTextProduct.getText().toString().trim();

        if (TextUtils.isEmpty(productName)) {
            Toast.makeText(this, "Por favor ingresa el nombre del producto", Toast.LENGTH_SHORT).show();
            return;
        }

        ShoppingItem newItem = new ShoppingItem(productName);
        long id = databaseHelper.insertShoppingItem(newItem);

        if (id > 0) {
            editTextProduct.setText("");
            loadShoppingItems();
            Toast.makeText(this, "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al agregar el producto", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadShoppingItems() {
        if (!selectedDate.isEmpty()) {
            shoppingItems = databaseHelper.getItemsByDate(selectedDate);
        } else {
            switch (currentFilter) {
                case "pending":
                    shoppingItems = databaseHelper.getItemsByStatus(ShoppingItem.STATUS_PENDING);
                    break;
                case "purchased":
                    shoppingItems = databaseHelper.getItemsByStatus(ShoppingItem.STATUS_PURCHASED);
                    break;
                default:
                    shoppingItems = databaseHelper.getAllShoppingItems();
                    break;
            }
        }
        adapter.updateItems(shoppingItems);
    }

    private void updateFilterButtons() {
        // Reset all buttons
        buttonFilterAll.setBackgroundTintList(null);
        buttonFilterPending.setBackgroundTintList(null);
        buttonFilterPurchased.setBackgroundTintList(null);

        // Highlight selected button
        switch (currentFilter) {
            case "pending":
                buttonFilterPending.setBackgroundTintList(
                    getColorStateList(com.google.android.material.R.color.design_default_color_primary)
                );
                break;
            case "purchased":
                buttonFilterPurchased.setBackgroundTintList(
                    getColorStateList(com.google.android.material.R.color.design_default_color_primary)
                );
                break;
            default:
                buttonFilterAll.setBackgroundTintList(
                    getColorStateList(com.google.android.material.R.color.design_default_color_primary)
                );
                break;
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(calendar.getTime());
                currentFilter = "date";
                loadShoppingItems();

                String formattedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.getTime());
                buttonDateFilter.setText("Fecha: " + formattedDate);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    @Override
    public void onItemClick(ShoppingItem item) {
        // Show item details or allow editing
        Toast.makeText(this, "Producto: " + item.getProductName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemDelete(ShoppingItem item) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar Producto")
            .setMessage("¿Estás seguro de que quieres eliminar este producto?")
            .setPositiveButton("Eliminar", (dialog, which) -> {
                databaseHelper.deleteShoppingItem(item.getId());
                loadShoppingItems();
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public void onStatusChange(ShoppingItem item) {
        databaseHelper.updateShoppingItem(item);
        String message = item.isPurchased() ? "Producto marcado como comprado" : "Producto marcado como pendiente";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}