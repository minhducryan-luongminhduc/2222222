package com.example.phukilaptop.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.phukilaptop.db.DatabaseHelper;
import com.example.phukilaptop.model.PhuKien;

import java.util.ArrayList;
import java.util.List;

public class PhuKienDAO {

    private final DatabaseHelper dbHelper;

    public PhuKienDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public List<PhuKien> getAll() {
        return search("", "tenPK ASC");
    }

    /** Tìm kiếm theo tên + sắp xếp động. keyword rỗng = lấy tất cả. */
    public List<PhuKien> search(String keyword, String orderBy) {
        List<PhuKien> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DatabaseHelper.TABLE_PK, null,
                "tenPK LIKE ?", new String[]{"%" + keyword + "%"},
                null, null, orderBy);
        while (c.moveToNext()) list.add(mapCursor(c));
        c.close();
        db.close();
        return list;
    }

    /** Lọc theo khoảng giá (min ≤ gia ≤ max), sắp xếp theo giá tăng dần. */
    public List<PhuKien> getByGiaRange(double min, double max) {
        List<PhuKien> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_PK +
                " WHERE gia >= ? AND gia <= ? ORDER BY gia ASC",
                new String[]{String.valueOf(min), String.valueOf(max)});
        while (c.moveToNext()) list.add(mapCursor(c));
        c.close();
        db.close();
        return list;
    }

    /** Đếm số phụ kiện thuộc loại maLoai. */
    public int countByLoai(String maLoai) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_PK + " WHERE maLoai=?",
                new String[]{maLoai});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    /** Tổng giá trị tồn kho theo từng loại. Trả về [tenLoai, tổng giá]. */
    public List<String[]> getTongGiaTheoLoai() {
        List<String[]> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT l.tenLoai, SUM(p.gia) FROM " + DatabaseHelper.TABLE_PK + " p" +
                " JOIN " + DatabaseHelper.TABLE_LOAI + " l ON p.maLoai = l.maLoai" +
                " GROUP BY p.maLoai ORDER BY l.tenLoai ASC", null);
        while (c.moveToNext()) {
            result.add(new String[]{c.getString(0), String.valueOf(c.getDouble(1))});
        }
        c.close();
        db.close();
        return result;
    }

    public List<PhuKien> getByLoai(String maLoai) {
        List<PhuKien> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DatabaseHelper.TABLE_PK, null,
                "maLoai=?", new String[]{maLoai}, null, null, "tenPK ASC");
        while (c.moveToNext()) list.add(mapCursor(c));
        c.close();
        db.close();
        return list;
    }

    public List<PhuKien> getMacBookDuoi500k() {
        List<PhuKien> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_PK +
                " WHERE LOWER(hangTuongThich) LIKE '%macbook%' AND gia < 500000" +
                " ORDER BY gia ASC", null);
        while (c.moveToNext()) list.add(mapCursor(c));
        c.close();
        db.close();
        return list;
    }

    public long insert(PhuKien pk) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long result = db.insert(DatabaseHelper.TABLE_PK, null, buildCV(pk));
        db.close();
        return result;
    }

    public int update(PhuKien pk) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.update(DatabaseHelper.TABLE_PK, buildCV(pk),
                "maPK=?", new String[]{pk.getMaPK()});
        db.close();
        return result;
    }

    public int delete(String maPK) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_PK,
                "maPK=?", new String[]{maPK});
        db.close();
        return result;
    }

    private ContentValues buildCV(PhuKien pk) {
        ContentValues cv = new ContentValues();
        cv.put("maPK", pk.getMaPK());
        cv.put("tenPK", pk.getTenPK());
        cv.put("maLoai", pk.getMaLoai());
        cv.put("hangTuongThich", pk.getHangTuongThich());
        cv.put("gia", pk.getGia());
        return cv;
    }

    private PhuKien mapCursor(Cursor c) {
        return new PhuKien(
                c.getString(c.getColumnIndexOrThrow("maPK")),
                c.getString(c.getColumnIndexOrThrow("tenPK")),
                c.getString(c.getColumnIndexOrThrow("maLoai")),
                c.getString(c.getColumnIndexOrThrow("hangTuongThich")),
                c.getDouble(c.getColumnIndexOrThrow("gia"))
        );
    }
}

