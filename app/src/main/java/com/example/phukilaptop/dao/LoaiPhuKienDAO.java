package com.example.phukilaptop.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.phukilaptop.db.DatabaseHelper;
import com.example.phukilaptop.model.LoaiPhuKien;

import java.util.ArrayList;
import java.util.List;

public class LoaiPhuKienDAO {

    private final DatabaseHelper dbHelper;

    public LoaiPhuKienDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public List<LoaiPhuKien> getAll() {
        List<LoaiPhuKien> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DatabaseHelper.TABLE_LOAI, null,
                null, null, null, null, "tenLoai ASC");
        while (c.moveToNext()) {
            list.add(new LoaiPhuKien(
                    c.getString(c.getColumnIndexOrThrow("maLoai")),
                    c.getString(c.getColumnIndexOrThrow("tenLoai"))
            ));
        }
        c.close();
        db.close();
        return list;
    }

    public long insert(LoaiPhuKien l) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("maLoai", l.getMaLoai());
        cv.put("tenLoai", l.getTenLoai());
        long result = db.insert(DatabaseHelper.TABLE_LOAI, null, cv);
        db.close();
        return result;
    }

    public int update(LoaiPhuKien l) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("tenLoai", l.getTenLoai());
        int result = db.update(DatabaseHelper.TABLE_LOAI, cv,
                "maLoai=?", new String[]{l.getMaLoai()});
        db.close();
        return result;
    }

    public int delete(String maLoai) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_LOAI,
                "maLoai=?", new String[]{maLoai});
        db.close();
        return result;
    }
}

