package com.kime.dynamicschedule;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.kime.dynamicschedule.TasksItem;

import java.util.List;

public class AdapterTasks extends RecyclerView.Adapter<AdapterTasks.MyViewHolder> {

    private List<TasksItem> list;
    private OnItemClickListener listener;

    public AdapterTasks(List<TasksItem> list, OnItemClickListener listener){
        this.list = list;
        this.listener = listener;
    }

    public interface OnItemClickListener {
        void onLongItemClick(int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{

        private TextView task;
        private TextView time;

        public MyViewHolder(View view, final OnItemClickListener listener){
            super(view);
            task = view.findViewById(R.id.task);
            time = view.findViewById(R.id.time);

            view.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION){
                        listener.onLongItemClick(position);
                    }
                }
            });
        }

    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.task.setText(list.get(position).getName());
        holder.time.setText(list.get(position).getTime());
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_main, parent, false);
        return new MyViewHolder(view, listener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateData(List<TasksItem> newData){
        list = newData;
        notifyDataSetChanged();
    }
}
