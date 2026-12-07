package com.example.test3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AnimalRecyclerAdapter extends RecyclerView.Adapter<AnimalRecyclerAdapter.AnimalViewHolder> {

    private final List<Animal> animalList;
    private OnItemClickListener listener;

    //点击回调接口
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public AnimalRecyclerAdapter(List<Animal> list) {
        this.animalList = list;
    }

    @NonNull
    @Override
    public AnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recycler_animal, parent, false);
        return new AnimalViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull AnimalViewHolder holder, int position) {
        Animal animal = animalList.get(position);
        holder.tvName.setText(animal.getName());
        holder.ivImg.setImageResource(animal.getImgResId());

        //条目点击
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) {
                listener.onItemClick(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return animalList.size();
    }

    //ViewHolder
    public static class AnimalViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView ivImg;

        public AnimalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_recycler_name);
            ivImg = itemView.findViewById(R.id.iv_recycler_img);
        }
    }
}
