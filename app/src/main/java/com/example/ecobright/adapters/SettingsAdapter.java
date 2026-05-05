package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.SettingItem;

import java.util.List;

public class SettingsAdapter extends BaseAdapter {

    private final List<SettingItem> settingItemList;
    private final LayoutInflater layoutInflaterInstance;

    public SettingsAdapter(Context context, List<SettingItem> list) {
        this.settingItemList = list;
        this.layoutInflaterInstance = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return settingItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return settingItemList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class SettingsViewHolder {
        ImageView imageViewIcon;
        TextView textViewTitle;
        TextView textViewSubtitle;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        SettingsViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_setting, parent, false);

            viewHolder = new SettingsViewHolder();
            viewHolder.imageViewIcon = convertView.findViewById(R.id.img_setting_icon);
            viewHolder.textViewTitle = convertView.findViewById(R.id.tv_setting_title);
            viewHolder.textViewSubtitle = convertView.findViewById(R.id.tv_setting_subtitle);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (SettingsViewHolder) convertView.getTag();
        }

        SettingItem currentItem = settingItemList.get(position);

        viewHolder.imageViewIcon.setImageResource(currentItem.getIconResourceId());
        viewHolder.textViewTitle.setText(currentItem.getTitle());
        viewHolder.textViewSubtitle.setText(currentItem.getSubtitle());

        return convertView;
    }
}
