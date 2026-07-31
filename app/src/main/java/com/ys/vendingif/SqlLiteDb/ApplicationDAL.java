package com.ys.vendingif.SqlLiteDb;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.ys.vendingif.DbModel.CategoryModel;
import com.ys.vendingif.DbModel.Products;

import java.util.ArrayList;
import java.util.List;

public class ApplicationDAL {
    private SQLiteDatabase database;
    DbHandler dbHandler;
    ContentValues values;

    public ApplicationDAL(Context context) {
        this.dbHandler = new DbHandler(context);
    }

    public void openDBConnection() throws SQLException {
        database = dbHandler.getWritableDatabase();
        values = new ContentValues();
    }

    public void closeDBConnection() throws SQLException {
        database.close();
    }
    public void insertProducts(Products product) {
        openDBConnection();
        ContentValues values = new ContentValues();
        values.put(DbHandler.PRODUCTS_COL_ID, product.getId());
        values.put(DbHandler.PRODUCTS_CATEGORY_COL_ID, product.getCatId());
        values.put(DbHandler.PRODUCTS_COL_NAME, product.getName());
        values.put(DbHandler.PRODUCTS_COL_IMAGE, product.getImage());
        values.put(DbHandler.PRODUCTS_COL_PRICE, product.getSellingPrice());
        values.put(DbHandler.PRODUCTS_COL_LANE, product.getLane());
        values.put(DbHandler.PRODUCTS_COL_QUANTITY, product.getSelectedQty());
        values.put(DbHandler.PRODUCTS_COL_IS_ACTIVE, product.isActive());
        database.insertWithOnConflict(DbHandler.TABLE_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public List<Products> getAllProducts() {
        openDBConnection();
        List<Products> productList = new ArrayList<>();

        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null,
                null,
                null,
                null,
                null,
                DbHandler.PRODUCTS_CATEGORY_COL_ID + " ASC" // group by catId order
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Products product = new Products();
                product.setId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_ID)));
                product.setCatId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_CATEGORY_COL_ID)));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_NAME)));
                product.setImage(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IMAGE)));
                product.setSellingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_PRICE)));
                product.setLane(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_LANE)));
                product.setSelectedQty(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_QUANTITY)));
                product.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IS_ACTIVE)) == 1);
                productList.add(product);
            } while (cursor.moveToNext());
            cursor.close();
        }

        return productList;
    }
    public List<Products> getProductsByCategoryId(String categoryId) {
        List<Products> productList = new ArrayList<>();
        openDBConnection();

        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null, // all columns
                null,
                null,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Products product = new Products();

                product.setId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_ID)));
                product.setCatId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_CATEGORY_COL_ID)));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_NAME)));
                product.setImage(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IMAGE)));
                product.setSellingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_PRICE)));
                product.setLane(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_LANE)));
                product.setSelectedQty(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_QUANTITY)));
                product.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IS_ACTIVE)) == 1);

                productList.add(product);

            } while (cursor.moveToNext());

            cursor.close();
        }

        return productList;
    }
    public List<Products> getTopSellingProducts() {
        List<Products> productList = new ArrayList<>();
        openDBConnection();

        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null,
                null,
                null,
                null,
                null,
                null,
                "9"
        );
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Products product = new Products();

                product.setId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_ID)));
                product.setCatId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_CATEGORY_COL_ID)));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_NAME)));
                product.setImage(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IMAGE)));
                product.setSellingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_PRICE)));
                product.setLane(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_LANE)));
                product.setSelectedQty(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_QUANTITY)));
                product.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IS_ACTIVE)) == 1);

                productList.add(product);

            } while (cursor.moveToNext());

            cursor.close();
        }

        return productList;
    }
    public List<Products> getProductsForCart() {
        openDBConnection();
        List<Products> productList = new ArrayList<>();

        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null, // all columns
                DbHandler.PRODUCTS_COL_QUANTITY + " > ?", // only qty > 0
                new String[]{"0"},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Products product = new Products();

                product.setId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_ID)));
                product.setCatId(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_CATEGORY_COL_ID)));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_NAME)));
                product.setImage(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IMAGE)));
                product.setSellingPrice(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_PRICE)));
                product.setLane(cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_LANE)));
                product.setSelectedQty(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_QUANTITY)));
                product.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_IS_ACTIVE)) == 1);

                productList.add(product);

            } while (cursor.moveToNext());

            cursor.close();
        }

        return productList;
    }
    public void updateProductQty(String productId, int qty) {
        openDBConnection();

        ContentValues values = new ContentValues();
        values.put(DbHandler.PRODUCTS_COL_QUANTITY, qty); // better rename to PRODUCTS_COL_QUANTITY

        database.update(
                DbHandler.TABLE_PRODUCTS,
                values,
                DbHandler.PRODUCTS_COL_ID + "=?",
                new String[]{productId}
        );
    }
    public void resetAllProductQty() {
        openDBConnection();

        ContentValues values = new ContentValues();
        values.put(DbHandler.PRODUCTS_COL_QUANTITY, 0);

        database.update(
                DbHandler.TABLE_PRODUCTS,
                values,
                null,
                null
        );
    }
    public int getItemCount() {
        openDBConnection();
        int itemCount = 0;
        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null, // all columns
                DbHandler.PRODUCTS_COL_QUANTITY + " > ?", // only qty > 0
                new String[]{"0"},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                itemCount++;
            } while (cursor.moveToNext());

            cursor.close();
        }

        return itemCount;
    }
    public int getItemQtyCount() {
        openDBConnection();
        int totalQty = 0;

        Cursor cursor = database.rawQuery(
                "SELECT SUM(" + DbHandler.PRODUCTS_COL_QUANTITY + ") AS total_qty " +
                        "FROM " + DbHandler.TABLE_PRODUCTS + " " +
                        "WHERE " + DbHandler.PRODUCTS_COL_QUANTITY + " > 0",
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            totalQty = cursor.getInt(cursor.getColumnIndexOrThrow("total_qty"));
            cursor.close();
        }

        return totalQty;
    }
    public int getTotalPriceManual() {
        openDBConnection();
        int total = 0;

        Cursor cursor = database.query(
                DbHandler.TABLE_PRODUCTS,
                null,
                DbHandler.PRODUCTS_COL_QUANTITY + " > ?",
                new String[]{"0"},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String price = cursor.getString(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_PRICE));
                int priceInt = Integer.parseInt(price);
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DbHandler.PRODUCTS_COL_QUANTITY));

                total += priceInt * qty;

            } while (cursor.moveToNext());

            cursor.close();
        }

        return total;
    }
    private void insertTopSellingProducts(Products product) {
        openDBConnection();
        ContentValues values = new ContentValues();
        values.put(DbHandler.PRODUCTS_COL_ID, product.getId());
        values.put(DbHandler.PRODUCTS_CATEGORY_COL_ID, product.getCatId());
        values.put(DbHandler.PRODUCTS_COL_NAME, product.getName());
        values.put(DbHandler.PRODUCTS_COL_IMAGE, product.getImage());
        values.put(DbHandler.PRODUCTS_COL_PRICE, product.getSellingPrice());
        values.put(DbHandler.PRODUCTS_COL_LANE, product.getLane());
        values.put(DbHandler.PRODUCTS_COL_QUANTITY, product.getSelectedQty());
        values.put(DbHandler.PRODUCTS_COL_IS_ACTIVE, product.isActive());
        database.insertWithOnConflict(DbHandler.TABLE_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public void insertCategory(CategoryModel product) {
        openDBConnection();
        ContentValues values = new ContentValues();
        values.put(DbHandler.CATEGORY_COL_ID, product.getCatId());
        values.put(DbHandler.CATEGORY_COL_NAME, product.getTitle());
        database.insertWithOnConflict(DbHandler.TABLE_CATEGORY, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public CategoryModel getCategory() {
//        List<CategoryModel> categoryList = new ArrayList<>();
        CategoryModel category = null;
        openDBConnection();

        Cursor cursor = database.query(
                DbHandler.TABLE_CATEGORY,
                null, // all columns
                null,
                null,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
               category = new CategoryModel();

                category.setCatId(cursor.getString(
                        cursor.getColumnIndexOrThrow(DbHandler.CATEGORY_COL_ID)));

                category.setTitle(cursor.getString(
                        cursor.getColumnIndexOrThrow(DbHandler.CATEGORY_COL_NAME)));

//                categoryList.add(category);

            } while (cursor.moveToNext());

            cursor.close();
        }

        return category;
    }


    public void truncateMenuDbs() {
        openDBConnection();
        database.beginTransaction();
        try {
            database.execSQL("DELETE FROM " + DbHandler.TABLE_CATEGORY);
            database.execSQL("DELETE FROM " + DbHandler.TABLE_PRODUCTS);
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
            closeDBConnection();
        }
        openDBConnection();
        try {
            database.execSQL("VACUUM");
        } finally {
            closeDBConnection();
        }
    }
}
