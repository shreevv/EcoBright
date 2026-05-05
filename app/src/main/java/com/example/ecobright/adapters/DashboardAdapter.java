package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import android.widget.ImageView;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.DashboardItem;

import java.util.List;

public class DashboardAdapter extends BaseAdapter {

    private Context contextReference;
    private List<DashboardItem> dashboardItemList;
    private LayoutInflater layoutInflaterInstance;

    public DashboardAdapter(Context context, List<DashboardItem> list) {
        this.contextReference = context;
        this.dashboardItemList = list;
        this.layoutInflaterInstance = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return dashboardItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return dashboardItemList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    /*
     * ViewHolder pattern improves performance
     */
    static class DashboardViewHolder {
        ImageView imageViewIcon;
        TextView textViewTitle;
        TextView textViewSubtitle;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        DashboardViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_dashboard, parent, false);

            viewHolder = new DashboardViewHolder();
            viewHolder.imageViewIcon = convertView.findViewById(R.id.img_dashboard_icon);
            viewHolder.textViewTitle = convertView.findViewById(R.id.tv_dashboard_title);
            viewHolder.textViewSubtitle = convertView.findViewById(R.id.tv_dashboard_subtitle);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (DashboardViewHolder) convertView.getTag();
        }

        DashboardItem currentItem = dashboardItemList.get(position);

        viewHolder.textViewTitle.setText(currentItem.getTitle());
        viewHolder.textViewSubtitle.setText(currentItem.getSubtitle());
        viewHolder.imageViewIcon.setImageResource(currentItem.getIconResourceId());

        return convertView;
    }
}