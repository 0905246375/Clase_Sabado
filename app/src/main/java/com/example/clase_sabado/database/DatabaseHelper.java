package com.example.clase_sabado.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.clase_sabado.model.ShoppingItem;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "shopping_list.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and columns
    private static final String TABLE_SHOPPING = "shopping_items";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PRODUCT_NAME = "product_name";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_DATE = "date";

    // Create table SQL
    private static final String CREATE_TABLE_SHOPPING = "CREATE TABLE " + TABLE_SHOPPING + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_PRODUCT_NAME + " TEXT NOT NULL,"
            + COLUMN_STATUS + " TEXT NOT NULL,"
            + COLUMN_DATE + " TEXT NOT NULL"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SHOPPING);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOPPING);
        onCreate(db);
    }

    // Insert a new shopping item
    public long insertShoppingItem(ShoppingItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_PRODUCT_NAME, item.getProductName());
        values.put(COLUMN_STATUS, item.getStatus());
        values.put(COLUMN_DATE, item.getDate());

        long id = db.insert(TABLE_SHOPPING, null, values);
        db.close();
        return id;
    }

    // Get all shopping items
    public List<ShoppingItem> getAllShoppingItems() {
        List<ShoppingItem> items = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING + " ORDER BY " + COLUMN_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                item.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    // Update shopping item
    public int updateShoppingItem(ShoppingItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_PRODUCT_NAME, item.getProductName());
        values.put(COLUMN_STATUS, item.getStatus());
        values.put(COLUMN_DATE, item.getDate());

        int rowsAffected = db.update(TABLE_SHOPPING, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(item.getId())});
        db.close();
        return rowsAffected;
    }

    // Delete shopping item
    public void deleteShoppingItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SHOPPING, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Filter by status
    public List<ShoppingItem> getItemsByStatus(String status) {
        List<ShoppingItem> items = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING + " WHERE " + COLUMN_STATUS + " = ? ORDER BY " + COLUMN_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{status});

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                item.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    // Filter by date
    public List<ShoppingItem> getItemsByDate(String date) {
        List<ShoppingItem> items = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SHOPPING + " WHERE " + COLUMN_DATE + " = ? ORDER BY " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{date});

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = new ShoppingItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                item.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                item.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    // Get shopping report data
    public int getTotalItems() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_SHOPPING;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public int getPurchasedItemsCount() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_SHOPPING + " WHERE " + COLUMN_STATUS + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{ShoppingItem.STATUS_PURCHASED});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public int getPendingItemsCount() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_SHOPPING + " WHERE " + COLUMN_STATUS + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{ShoppingItem.STATUS_PENDING});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}
