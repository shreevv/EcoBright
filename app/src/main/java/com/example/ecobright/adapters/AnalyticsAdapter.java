package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.AnalyticsItem;

import java.util.List;

public class AnalyticsAdapter extends BaseAdapter {

    private final Context contextReference;
    private final List<AnalyticsItem> analyticsItemList;
    private final LayoutInflater layoutInflaterInstance;

    public AnalyticsAdapter(Context context, List<AnalyticsItem> list) {
        this.contextReference = context;
        this.analyticsItemList = list;
        this.layoutInflaterInstance = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return analyticsItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return analyticsItemList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    /*
     * ViewHolder for performance
     */
    static class AnalyticsViewHolder {
        TextView textViewTitle;
        TextView textViewValue;
        ImageView imageViewIcon;
        ImageView imageViewTrend;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        AnalyticsViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_analytics, parent, false);

            viewHolder = new AnalyticsViewHolder();

            viewHolder.textViewTitle = convertView.findViewById(R.id.tv_analytics_title);
            viewHolder.textViewValue = convertView.findViewById(R.id.tv_analytics_time);
            viewHolder.imageViewIcon = convertView.findViewById(R.id.img_analytics_icon);
            viewHolder.imageViewTrend = convertView.findViewById(R.id.img_analytics_trend);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (AnalyticsViewHolder) convertView.getTag();
        }

        AnalyticsItem currentItem = analyticsItemList.get(position);

        viewHolder.textViewTitle.setText(currentItem.getTitle());

        viewHolder.textViewValue.setText(
                contextReference.getString(R.string.analytics_day_minutes_format, currentItem.getValue())
        );

        TextView trendTextView = convertView.findViewById(R.id.tv_analytics_trend);
        if (trendTextView != null) {
            trendTextView.setText(currentItem.isPositiveTrend()
                    ? R.string.analytics_day_focused
                    : R.string.analytics_day_idle);
        }

        viewHolder.imageViewIcon.setImageResource(currentItem.getIconResourceId());

        if (currentItem.isPositiveTrend()) {
            viewHolder.imageViewTrend.setImageResource(R.drawable.trending_up);
        } else {
            viewHolder.imageViewTrend.setImageResource(R.drawable.pie_chart);
        }

        return convertView;
    }
}
