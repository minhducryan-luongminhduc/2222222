package com.example.phukilaptop;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phukilaptop.adapter.PhuKienAdapter;
import com.example.phukilaptop.dao.LoaiPhuKienDAO;
import com.example.phukilaptop.dao.PhuKienDAO;
import com.example.phukilaptop.model.LoaiPhuKien;
import com.example.phukilaptop.model.PhuKien;

import java.util.List;

public class PhuKienActivity extends AppCompatActivity {

    private PhuKienDAO dao;
    private LoaiPhuKienDAO loaiDAO;
    private PhuKienAdapter adapter;
    private List<PhuKien> list;
    private List<LoaiPhuKien> loaiList;

    private EditText etMaPK, etTenPK, etHang, etGia;
    private Spinner spinnerLoai;
    private String selectedMa = null;

    // Trạng thái tìm kiếm & sắp xếp
    private String currentKeyword = "";
    private String currentOrder   = "tenPK ASC";

    private static final String[] SORT_LABELS  = {"Tên A→Z", "Tên Z→A", "Giá tăng", "Giá giảm"};
    private static final String[] SORT_ORDERS  = {"tenPK ASC", "tenPK DESC", "gia ASC", "gia DESC"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phu_kien);
        setTitle("Quản Lý Phụ Kiện");

        dao     = new PhuKienDAO(this);
        loaiDAO = new LoaiPhuKienDAO(this);

        etMaPK      = findViewById(R.id.etMaPK);
        etTenPK     = findViewById(R.id.etTenPK);
        etHang      = findViewById(R.id.etHang);
        etGia       = findViewById(R.id.etGia);
        spinnerLoai = findViewById(R.id.spinnerLoai);

        // Spinner loại
        loaiList = loaiDAO.getAll();
        ArrayAdapter<LoaiPhuKien> loaiAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, loaiList);
        loaiAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLoai.setAdapter(loaiAdapter);

        // Spinner sắp xếp
        Spinner spinnerSort = findViewById(R.id.spinnerSort);
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, SORT_LABELS);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int pos, long id) {
                currentOrder = SORT_ORDERS[pos];
                reloadFiltered();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // EditText tìm kiếm
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                currentKeyword = s.toString().trim();
                reloadFiltered();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // ListView
        ListView listView = findViewById(R.id.listView);
        list    = dao.getAll();
        adapter = new PhuKienAdapter(this, list);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            PhuKien item = list.get(position);
            selectedMa = item.getMaPK();
            etMaPK.setText(item.getMaPK());
            etTenPK.setText(item.getTenPK());
            etHang.setText(item.getHangTuongThich());
            etGia.setText(String.valueOf((long) item.getGia()));
            etMaPK.setEnabled(false);
            for (int i = 0; i < loaiList.size(); i++) {
                if (loaiList.get(i).getMaLoai().equals(item.getMaLoai())) {
                    spinnerLoai.setSelection(i);
                    break;
                }
            }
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

    private void reloadFiltered() {
        list.clear();
        list.addAll(dao.search(currentKeyword, currentOrder));
        adapter.notifyDataSetChanged();
    }

    private void handleThem() {
        if (!validate()) return;
        PhuKien pk = buildPhuKien();
        long result = dao.insert(pk);
        if (result == -1) {
            toast("Mã phụ kiện đã tồn tại!");
        } else {
            toast("Thêm thành công!");
            reloadFiltered();
            clearForm();
        }
    }

    private void handleSua() {
        if (selectedMa == null) { toast("Chọn phụ kiện cần sửa!"); return; }
        if (!validateSua()) return;
        PhuKien pk = buildPhuKien();
        pk.setMaPK(selectedMa);
        dao.update(pk);
        toast("Sửa thành công!");
        reloadFiltered();
        clearForm();
    }

    private void handleXoa() {
        if (selectedMa == null) { toast("Chọn phụ kiện cần xóa!"); return; }
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa phụ kiện này?")
                .setPositiveButton("Xóa", (d, w) -> {
                    dao.delete(selectedMa);
                    toast("Xóa thành công!");
                    reloadFiltered();
                    clearForm();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private boolean validate() {
        if (etMaPK.getText().toString().trim().isEmpty())  { toast("Nhập mã phụ kiện!"); return false; }
        if (etTenPK.getText().toString().trim().isEmpty()) { toast("Nhập tên phụ kiện!"); return false; }
        if (etGia.getText().toString().trim().isEmpty())   { toast("Nhập giá!"); return false; }
        if (loaiList.isEmpty()) { toast("Chưa có loại phụ kiện, hãy thêm loại trước!"); return false; }
        return true;
    }

    private boolean validateSua() {
        if (etTenPK.getText().toString().trim().isEmpty()) { toast("Nhập tên phụ kiện!"); return false; }
        if (etGia.getText().toString().trim().isEmpty())   { toast("Nhập giá!"); return false; }
        return true;
    }

    private PhuKien buildPhuKien() {
        LoaiPhuKien loai = (LoaiPhuKien) spinnerLoai.getSelectedItem();
        double gia = 0;
        try { gia = Double.parseDouble(etGia.getText().toString().trim()); } catch (Exception ignored) {}
        return new PhuKien(
                etMaPK.getText().toString().trim(),
                etTenPK.getText().toString().trim(),
                loai != null ? loai.getMaLoai() : "",
                etHang.getText().toString().trim(),
                gia
        );
    }

    private void clearForm() {
        etMaPK.setText(""); etTenPK.setText("");
        etHang.setText(""); etGia.setText("");
        etMaPK.setEnabled(true);
        selectedMa = null;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (!etMaPK.getText().toString().trim().isEmpty()
                || !etTenPK.getText().toString().trim().isEmpty()
                || !etGia.getText().toString().trim().isEmpty()) {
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
