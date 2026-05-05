package com.example.ecobright;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class LeaderboardAdapter extends BaseAdapter {

    private final Context context;
    private final List<LeaderboardActivity.UserModel> users;
    private final String currentUserId;

    public LeaderboardAdapter(Context context, List<LeaderboardActivity.UserModel> users, String currentUserId) {
        this.context = context;
        this.users = users;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getCount() {
        return users == null ? 0 : users.size();
    }

    @Override
    public Object getItem(int position) {
        return users == null ? null : users.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_leaderboard, parent, false);
            holder = new ViewHolder();
            holder.rank = convertView.findViewById(R.id.tv_rank);
            holder.name = convertView.findViewById(R.id.tv_name);
            holder.score = convertView.findViewById(R.id.tv_score);
            holder.icon = convertView.findViewById(R.id.img_rank_icon);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (users == null || position < 0 || position >= users.size()) {
            holder.rank.setText(context.getString(R.string.leaderboard_rank_placeholder));
            holder.name.setText(context.getString(R.string.leaderboard_default_user));
            holder.score.setText(context.getString(R.string.leaderboard_score_zero));
            holder.icon.setImageResource(R.drawable.person);
            convertView.setBackgroundResource(R.drawable.bg_auth_card);
            return convertView;
        }

        LeaderboardActivity.UserModel user = users.get(position);
        if (user == null) {
            holder.rank.setText(context.getString(R.string.leaderboard_rank_format, position + 1));
            holder.name.setText(context.getString(R.string.leaderboard_default_user));
            holder.score.setText(context.getString(R.string.leaderboard_score_zero));
            holder.icon.setImageResource(R.drawable.person);
            convertView.setBackgroundResource(R.drawable.bg_auth_card);
            return convertView;
        }

        String userId = user.userId == null ? "" : user.userId;
        boolean isCurrentUser = userId.equals(currentUserId);

        holder.rank.setText(context.getString(R.string.leaderboard_rank_format, position + 1));
        holder.name.setText(user.name == null || user.name.trim().isEmpty()
                ? context.getString(R.string.leaderboard_default_user)
                : user.name);
        holder.score.setText(context.getString(R.string.leaderboard_score_format, user.score));

        if (isCurrentUser) {
            holder.icon.setImageResource(R.drawable.star);
            convertView.setBackgroundColor(context.getResources().getColor(R.color.background_status_strip));
        } else if (position == 0) {
            holder.icon.setImageResource(R.drawable.trophy);
            convertView.setBackgroundColor(context.getResources().getColor(R.color.background_card_solid));
        } else if (position == 1 || position == 2) {
            holder.icon.setImageResource(R.drawable.medal);
            convertView.setBackgroundColor(context.getResources().getColor(R.color.background_card_solid));
        } else {
            holder.icon.setImageResource(R.drawable.person);
            convertView.setBackgroundColor(Color.TRANSPARENT);
        }

        return convertView;
    }

    private static final class ViewHolder {
        TextView rank;
        TextView name;
        TextView score;
        ImageView icon;
    }
}
