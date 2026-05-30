package com.example.phukilaptop;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phukilaptop.adapter.PhuKienAdapter;
import com.example.phukilaptop.dao.LoaiPhuKienDAO;
import com.example.phukilaptop.dao.PhuKienDAO;
import com.example.phukilaptop.model.LoaiPhuKien;
import com.example.phukilaptop.model.PhuKien;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BaoCaoActivity extends AppCompatActivity {

    private PhuKienDAO dao;
    private PhuKienAdapter adapter;
    private List<PhuKien> resultList;
    private TextView tvSoLuong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bao_cao);
        setTitle("Báo Cáo / Truy Vấn");

        dao = new PhuKienDAO(this);
        LoaiPhuKienDAO loaiDAO = new LoaiPhuKienDAO(this);

        Spinner spinnerLoai = findViewById(R.id.spinnerLoai);
        tvSoLuong = findViewById(R.id.tvSoLuong);

        List<LoaiPhuKien> loaiList = loaiDAO.getAll();
        ArrayAdapter<LoaiPhuKien> loaiAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, loaiList);
        loaiAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLoai.setAdapter(loaiAdapter);

        ListView listView = findViewById(R.id.listView);
        resultList = new ArrayList<>();
        adapter = new PhuKienAdapter(this, resultList);
        listView.setAdapter(adapter);

        // Nút báo cáo theo loại
        Button btnTheoLoai = findViewById(R.id.btnTheoLoai);
        btnTheoLoai.setOnClickListener(v -> {
            LoaiPhuKien loai = (LoaiPhuKien) spinnerLoai.getSelectedItem();
            if (loai == null) {
                Toast.makeText(this, "Chưa có loại nào!", Toast.LENGTH_SHORT).show();
                return;
            }
            List<PhuKien> data = dao.getByLoai(loai.getMaLoai());
            showResult(data, "Kết quả theo loại \"" + loai.getTenLoai() + "\"");
        });

        // Nút MacBook dưới 500k
        Button btnMacBook = findViewById(R.id.btnMacBook);
        btnMacBook.setOnClickListener(v -> {
            List<PhuKien> data = dao.getMacBookDuoi500k();
            showResult(data, "MacBook – giá dưới 500.000 đ");
        });

        // Nút lọc khoảng giá
        EditText etGiaMin = findViewById(R.id.etGiaMin);
        EditText etGiaMax = findViewById(R.id.etGiaMax);
        Button btnLocGia  = findViewById(R.id.btnLocGia);
        btnLocGia.setOnClickListener(v -> {
            String minStr = etGiaMin.getText().toString().trim();
            String maxStr = etGiaMax.getText().toString().trim();
            if (minStr.isEmpty() || maxStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập cả giá từ và đến!", Toast.LENGTH_SHORT).show();
                return;
            }
            double min, max;
            try {
                min = Double.parseDouble(minStr);
                max = Double.parseDouble(maxStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Giá không hợp lệ!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (min > max) {
                Toast.makeText(this, "Giá từ phải nhỏ hơn hoặc bằng giá đến!", Toast.LENGTH_SHORT).show();
                return;
            }
            List<PhuKien> data = dao.getByGiaRange(min, max);
            showResult(data, String.format(Locale.getDefault(),
                    "Khoảng giá: %,.0f đ – %,.0f đ", min, max));
        });

        // Nút tổng giá trị tồn kho theo loại
        Button btnTongGia = findViewById(R.id.btnTongGia);
        btnTongGia.setOnClickListener(v -> showTongGiaDialog());
    }

    private void showTongGiaDialog() {
        List<String[]> tongGia = dao.getTongGiaTheoLoai();
        if (tongGia.isEmpty()) {
            Toast.makeText(this, "Chưa có dữ liệu!", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        double tongAll = 0;
        for (String[] row : tongGia) {
            double val = Double.parseDouble(row[1]);
            tongAll += val;
            sb.append("• ").append(row[0]).append(":  ")
              .append(String.format(Locale.getDefault(), "%,.0f đ", val))
              .append("\n");
        }
        sb.append("\n──────────────────\n")
          .append("Tổng cộng:  ")
          .append(String.format(Locale.getDefault(), "%,.0f đ", tongAll));

        new AlertDialog.Builder(this)
                .setTitle("📊 Tổng giá trị tồn kho theo loại")
                .setMessage(sb.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void showResult(List<PhuKien> data, String title) {
        resultList.clear();
        resultList.addAll(data);
        adapter.notifyDataSetChanged();
        tvSoLuong.setText(title + "  |  Số lượng: " + data.size());
        if (data.isEmpty()) {
            Toast.makeText(this, "Không có kết quả!", Toast.LENGTH_SHORT).show();
        }
    }
}
