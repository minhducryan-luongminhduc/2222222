package com.example.phukilaptop.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.phukilaptop.R;
import com.example.phukilaptop.model.LoaiPhuKien;

import java.util.List;
import java.util.Map;

public class LoaiPhuKienAdapter extends BaseAdapter {

    private final Context context;
    private final List<LoaiPhuKien> list;
    private Map<String, Integer> countMap;

    public LoaiPhuKienAdapter(Context context, List<LoaiPhuKien> list, Map<String, Integer> countMap) {
        this.context = context;
        this.list = list;
        this.countMap = countMap;
    }

    public void setCountMap(Map<String, Integer> countMap) {
        this.countMap = countMap;
    }

    @Override public int getCount() { return list.size(); }
    @Override public Object getItem(int pos) { return list.get(pos); }
    @Override public long getItemId(int pos) { return pos; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_loai_phu_kien, parent, false);
            holder = new ViewHolder();
            holder.tvMa    = convertView.findViewById(R.id.tvMaLoai);
            holder.tvTen   = convertView.findViewById(R.id.tvTenLoai);
            holder.tvCount = convertView.findViewById(R.id.tvCount);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        LoaiPhuKien item = list.get(position);
        holder.tvMa.setText(item.getMaLoai());
        holder.tvTen.setText(item.getTenLoai());
        Integer cntObj = (countMap != null) ? countMap.get(item.getMaLoai()) : null;
        int cnt = (cntObj != null) ? cntObj : 0;
        holder.tvCount.setText(cnt + " phụ kiện");
        return convertView;
    }

    static class ViewHolder {
        TextView tvMa, tvTen, tvCount;
    }
}
