package com.example.phukilaptop.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.phukilaptop.R;
import com.example.phukilaptop.model.PhuKien;

import java.util.List;
import java.util.Locale;

public class PhuKienAdapter extends BaseAdapter {

    private final Context context;
    private final List<PhuKien> list;

    public PhuKienAdapter(Context context, List<PhuKien> list) {
        this.context = context;
        this.list = list;
    }

    @Override public int getCount() { return list.size(); }
    @Override public Object getItem(int pos) { return list.get(pos); }
    @Override public long getItemId(int pos) { return pos; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_phu_kien, parent, false);
            holder = new ViewHolder();
            holder.tvMa   = convertView.findViewById(R.id.tvMaPK);
            holder.tvTen  = convertView.findViewById(R.id.tvTenPK);
            holder.tvLoai = convertView.findViewById(R.id.tvLoai);
            holder.tvHang = convertView.findViewById(R.id.tvHang);
            holder.tvGia  = convertView.findViewById(R.id.tvGia);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        PhuKien item = list.get(position);
        holder.tvMa.setText(item.getMaPK());
        holder.tvTen.setText(item.getTenPK());
        holder.tvLoai.setText("Loại: " + item.getMaLoai());
        holder.tvHang.setText("Hãng: " + item.getHangTuongThich());
        holder.tvGia.setText(String.format(Locale.getDefault(), "%,.0f đ", item.getGia()));
        return convertView;
    }

    static class ViewHolder {
        TextView tvMa, tvTen, tvLoai, tvHang, tvGia;
    }
}

