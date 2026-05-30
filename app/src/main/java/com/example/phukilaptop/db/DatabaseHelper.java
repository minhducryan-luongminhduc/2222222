package com.example.phukilaptop.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "phukilaptop.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_LOAI = "LoaiPhuKien";
    public static final String TABLE_PK   = "PhuKien";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_LOAI + " (" +
                "maLoai TEXT PRIMARY KEY," +
                "tenLoai TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_PK + " (" +
                "maPK TEXT PRIMARY KEY," +
                "tenPK TEXT NOT NULL," +
                "maLoai TEXT NOT NULL," +
                "hangTuongThich TEXT," +
                "gia REAL NOT NULL," +
                "FOREIGN KEY(maLoai) REFERENCES " + TABLE_LOAI + "(maLoai) ON DELETE CASCADE)");

        // Dữ liệu mẫu - Loại
        db.execSQL("INSERT INTO " + TABLE_LOAI + " VALUES ('L01','Chuột')");
        db.execSQL("INSERT INTO " + TABLE_LOAI + " VALUES ('L02','Bàn phím')");
        db.execSQL("INSERT INTO " + TABLE_LOAI + " VALUES ('L03','Ốp lưng')");

        // Dữ liệu mẫu - Phụ kiện
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK001','Chuột Bluetooth Magic','L01','MacBook',350000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK002','Chuột không dây Logitech','L01','Dell,HP,MacBook',299000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK003','Bàn phím cơ Keychron','L02','MacBook',850000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK004','Bàn phím mỏng Apple','L02','MacBook',450000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK005','Ốp lưng MacBook Air 13','L03','MacBook',180000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK006','Ốp lưng MacBook Pro 14','L03','MacBook',220000)");
        db.execSQL("INSERT INTO " + TABLE_PK + " VALUES ('PK007','Chuột có dây Dell','L01','Dell',150000)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PK);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOAI);
        onCreate(db);
    }
}

