package com.ys.vendingif.SqlLiteDb;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHandler extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "VenditDatabase";

    public static final String TABLE_PRODUCTS = "table_products";

    public static final String PRODUCTS_CATEGORY_COL_ID = "category_id";
    public static final String PRODUCTS_COL_ID = "products_id";
    public static final String PRODUCTS_COL_NAME = "products_name";
    public static final String PRODUCTS_COL_PRICE = "products_price";
    public static final String PRODUCTS_COL_LANE = "products_lane";
    public static final String PRODUCTS_COL_QUANTITY = "products_quantity";
    public static final String PRODUCTS_COL_IS_ACTIVE = "products_is_active";
    public static final String PRODUCTS_COL_IMAGE = "products_image";

    public static final String TABLE_CATEGORY = "table_category";

    public static final String CATEGORY_COL_ID = "category_id";
    public static final String CATEGORY_COL_NAME = "products_name";


    String CREATE_CATEGORY = "CREATE TABLE " + TABLE_CATEGORY + "("
            + CATEGORY_COL_ID + " TEXT PRIMARY KEY,"
            + CATEGORY_COL_NAME + " TEXT "
            + ")";
    String CREATE_PRODUCTS = "CREATE TABLE " + TABLE_PRODUCTS + "("
            + PRODUCTS_COL_ID + " TEXT PRIMARY KEY,"
            + PRODUCTS_CATEGORY_COL_ID + " TEXT,"
            + PRODUCTS_COL_NAME + " TEXT,"
            + PRODUCTS_COL_PRICE + " TEXT,"
            + PRODUCTS_COL_IMAGE + " TEXT,"
            + PRODUCTS_COL_IS_ACTIVE + " INTEGER,"
            + PRODUCTS_COL_QUANTITY + " INTEGER,"
            + PRODUCTS_COL_LANE + " TEXT "
            + ")";



    public DbHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CATEGORY);
        db.execSQL(CREATE_PRODUCTS);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }


    private void upgradeDb(SQLiteDatabase db, String sql) {
        try {
            db.execSQL(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
