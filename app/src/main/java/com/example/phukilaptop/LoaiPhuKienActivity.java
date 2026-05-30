package com.example.phukilaptop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phukilaptop.adapter.LoaiPhuKienAdapter;
import com.example.phukilaptop.dao.LoaiPhuKienDAO;
import com.example.phukilaptop.dao.PhuKienDAO;
import com.example.phukilaptop.model.LoaiPhuKien;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoaiPhuKienActivity extends AppCompatActivity {

    private LoaiPhuKienDAO dao;
    private PhuKienDAO phuKienDAO;
    private LoaiPhuKienAdapter adapter;
    private List<LoaiPhuKien> list;

    private EditText etMaLoai, etTenLoai;
    private String selectedMa = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loai_phu_kien);
        setTitle("Quản Lý Loại Phụ Kiện");

        dao         = new LoaiPhuKienDAO(this);
        phuKienDAO  = new PhuKienDAO(this);
        etMaLoai    = findViewById(R.id.etMaLoai);
        etTenLoai   = findViewById(R.id.etTenLoai);

        ListView listView = findViewById(R.id.listView);
        list    = dao.getAll();
        adapter = new LoaiPhuKienAdapter(this, list, buildCountMap());
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            LoaiPhuKien item = list.get(position);
            selectedMa = item.getMaLoai();
            etMaLoai.setText(item.getMaLoai());
            etTenLoai.setText(item.getTenLoai());
            etMaLoai.setEnabled(false);
        });

        Button btnThem   = findViewById(R.id.btnThem);
        Button btnSua    = findViewById(R.id.btnSua);
        Button btnXoa    = findViewById(R.id.btnXoa);
        Button btnLamMoi = findViewById(R.id.btnLamMoi);

        btnThem.setOnClickListener(v -> handleThem());
        btnSua.setOnClickListener(v -> handleSua());
        btnXoa.setOnClickListener(v -> handleXoa());
        btnLamMoi.setOnClickListener(v -> clearForm());
    }

    private void handleThem() {
        String ma  = etMaLoai.getText().toString().trim();
        String ten = etTenLoai.getText().toString().trim();
        if (ma.isEmpty() || ten.isEmpty()) {
            toast("Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        long result = dao.insert(new LoaiPhuKien(ma, ten));
        if (result == -1) {
            toast("Mã loại đã tồn tại!");
        } else {
            toast("Thêm thành công!");
            reload();
            clearForm();
        }
    }

    private void handleSua() {
        if (selectedMa == null) { toast("Chọn loại cần sửa!"); return; }
        String ten = etTenLoai.getText().toString().trim();
        if (ten.isEmpty()) { toast("Nhập tên loại!"); return; }
        dao.update(new LoaiPhuKien(selectedMa, ten));
        toast("Sửa thành công!");
        reload();
        clearForm();
    }

    private void handleXoa() {
        if (selectedMa == null) { toast("Chọn loại cần xóa!"); return; }
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Xóa loại này sẽ xóa tất cả phụ kiện thuộc loại đó. Tiếp tục?")
                .setPositiveButton("Xóa", (d, w) -> {
                    dao.delete(selectedMa);
                    toast("Xóa thành công!");
                    reload();
                    clearForm();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private Map<String, Integer> buildCountMap() {
        Map<String, Integer> map = new HashMap<>();
        for (LoaiPhuKien l : list) {
            map.put(l.getMaLoai(), phuKienDAO.countByLoai(l.getMaLoai()));
        }
        return map;
    }

    private void reload() {
        list.clear();
        list.addAll(dao.getAll());
        adapter.setCountMap(buildCountMap());
        adapter.notifyDataSetChanged();
    }

    private void clearForm() {
        etMaLoai.setText("");
        etTenLoai.setText("");
        etMaLoai.setEnabled(true);
        selectedMa = null;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (!etMaLoai.getText().toString().trim().isEmpty()
                || !etTenLoai.getText().toString().trim().isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Thoát")
                    .setMessage("Form đang có dữ liệu chưa lưu. Bạn có muốn thoát không?")
                    .setPositiveButton("Thoát", (d, w) -> super.onBackPressed())
                    .setNegativeButton("Ở lại", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}
