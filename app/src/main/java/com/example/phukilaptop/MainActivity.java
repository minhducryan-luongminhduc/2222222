package com.example.phukilaptop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Quản Lý Phụ Kiện Laptop");

        Button btnLoai    = findViewById(R.id.btnLoai);
        Button btnPhuKien = findViewById(R.id.btnPhuKien);
        Button btnBaoCao  = findViewById(R.id.btnBaoCao);

        btnLoai.setOnClickListener(v ->
                startActivity(new Intent(this, LoaiPhuKienActivity.class)));
        btnPhuKien.setOnClickListener(v ->
                startActivity(new Intent(this, PhuKienActivity.class)));
        btnBaoCao.setOnClickListener(v ->
                startActivity(new Intent(this, BaoCaoActivity.class)));
    }
}

