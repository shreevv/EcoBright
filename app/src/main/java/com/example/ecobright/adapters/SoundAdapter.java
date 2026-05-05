package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.SoundItem;

import java.util.List;

public class SoundAdapter extends BaseAdapter {

    public interface SoundActionListener {
        void onPreviewSound(SoundItem soundItem);
        void onStopPreview();
    }

    private Context contextReference;
    private List<SoundItem> soundItemList;
    private LayoutInflater layoutInflaterInstance;
    private SoundActionListener soundActionListener;
    private String selectedSoundKey;

    public SoundAdapter(Context context, List<SoundItem> list, SoundActionListener listener) {
        this.contextReference = context;
        this.soundItemList = list;
        this.layoutInflaterInstance = LayoutInflater.from(context);
        this.soundActionListener = listener;
    }

    @Override
    public int getCount() {
        return soundItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return soundItemList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class SoundViewHolder {
        TextView textViewSoundName;
        TextView textViewSoundCategory;
        ImageView imageViewSoundIcon;
        ImageButton buttonPlay;
        ImageButton buttonPause;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        SoundViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_sound, parent, false);

            viewHolder = new SoundViewHolder();

            viewHolder.textViewSoundName = convertView.findViewById(R.id.tv_sound_name);
            viewHolder.textViewSoundCategory = convertView.findViewById(R.id.tv_sound_category);
            viewHolder.imageViewSoundIcon = convertView.findViewById(R.id.img_sound_icon);
            viewHolder.buttonPlay = convertView.findViewById(R.id.btn_sound_play);
            viewHolder.buttonPause = convertView.findViewById(R.id.btn_sound_pause);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (SoundViewHolder) convertView.getTag();
        }

        SoundItem currentSoundItem = soundItemList.get(position);

        viewHolder.textViewSoundName.setText(currentSoundItem.getSoundName());
        viewHolder.imageViewSoundIcon.setImageResource(currentSoundItem.getIconResourceId());
        boolean isSelected = currentSoundItem.getSoundKey() != null
                && currentSoundItem.getSoundKey().equals(selectedSoundKey);
        convertView.setSelected(isSelected);
        convertView.setAlpha(isSelected ? 1f : 0.82f);

        if (viewHolder.textViewSoundCategory != null) {
            if (isSelected) {
                viewHolder.textViewSoundCategory.setText(R.string.sound_selected_for_focus);
            } else if (currentSoundItem.getCategoryLabelResourceId() != 0) {
                viewHolder.textViewSoundCategory.setText(currentSoundItem.getCategoryLabelResourceId());
            } else {
                viewHolder.textViewSoundCategory.setText(R.string.sound_available_for_preview);
            }
        }

        viewHolder.buttonPlay.setOnClickListener(view -> {
            if (soundActionListener != null) {
                soundActionListener.onPreviewSound(currentSoundItem);
            }
        });

        viewHolder.buttonPause.setOnClickListener(view -> {
            if (soundActionListener != null) {
                soundActionListener.onStopPreview();
            }
        });

        return convertView;
    }

    public void setSelectedSoundKey(String selectedSoundKey) {
        this.selectedSoundKey = selectedSoundKey;
        notifyDataSetChanged();
    }
}
