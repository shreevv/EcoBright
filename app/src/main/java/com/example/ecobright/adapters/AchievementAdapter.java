package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.Achievement;

import java.util.List;

public class AchievementAdapter extends BaseAdapter {

    private final List<Achievement> achievementList;
    private final LayoutInflater layoutInflaterInstance;

    public AchievementAdapter(Context context, List<Achievement> list) {
        this.achievementList = list;
        this.layoutInflaterInstance = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return achievementList.size();
    }

    @Override
    public Object getItem(int position) {
        return achievementList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class AchievementViewHolder {
        TextView textViewTitle;
        TextView textViewProgress;
        ProgressBar progressBar;
        ImageView imageViewIcon;
        ImageView imageViewCompleted;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        AchievementViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_achievement, parent, false);

            viewHolder = new AchievementViewHolder();

            viewHolder.textViewTitle = convertView.findViewById(R.id.tv_achievement_title);
            viewHolder.textViewProgress = convertView.findViewById(R.id.tv_achievement_progress);
            viewHolder.progressBar = convertView.findViewById(R.id.progress_achievement);
            viewHolder.imageViewIcon = convertView.findViewById(R.id.img_achievement_icon);
            viewHolder.imageViewCompleted = convertView.findViewById(R.id.img_achievement_completed);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (AchievementViewHolder) convertView.getTag();
        }

        Achievement currentAchievement = achievementList.get(position);

        viewHolder.textViewTitle.setText(currentAchievement.getTitle());
        viewHolder.textViewProgress.setText(currentAchievement.getDescription());
        viewHolder.imageViewIcon.setImageResource(currentAchievement.getIconResourceId());
        viewHolder.progressBar.setMax(Math.max(currentAchievement.getTargetValue(), 1));
        viewHolder.progressBar.setProgress(Math.min(currentAchievement.getProgressValue(), currentAchievement.getTargetValue()));

        if (currentAchievement.isCompleted()) {
            viewHolder.imageViewCompleted.setImageResource(R.drawable.check_circle);
        } else {
            viewHolder.imageViewCompleted.setImageResource(R.drawable.flag);
        }

        return convertView;
    }
}
