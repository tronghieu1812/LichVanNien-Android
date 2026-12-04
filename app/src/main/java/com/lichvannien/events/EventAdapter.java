package com.lichvannien.events;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lichvannien.R;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<EventModel> eventList;
    private OnEventClickListener listener;

    public interface OnEventClickListener {
        void onEventClick(EventModel event);
        void onDeleteClick(EventModel event);
    }

    public EventAdapter(List<EventModel> eventList, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    public void updateData(List<EventModel> newEvents) {
        this.eventList = newEvents;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        EventModel event = eventList.get(position);
        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvDateTime.setText(event.getEventDate() + (event.getEventTime() != null && !event.getEventTime().isEmpty() ? " - " + event.getEventTime() : ""));

        // Set color indicator
        try {
            holder.viewColorIndicator.setBackgroundColor(Color.parseColor(event.getColor()));
        } catch (Exception e) {
            holder.viewColorIndicator.setBackgroundColor(Color.parseColor("#2563EB"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(event);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(event);
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        View viewColorIndicator;
        TextView tvTitle, tvDescription, tvDateTime;
        ImageView btnDelete;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            viewColorIndicator = itemView.findViewById(R.id.viewColorIndicator);
            tvTitle = itemView.findViewById(R.id.tvEventTitle);
            tvDescription = itemView.findViewById(R.id.tvEventDesc);
            tvDateTime = itemView.findViewById(R.id.tvEventDateTime);
            btnDelete = itemView.findViewById(R.id.btnDeleteEvent);
        }
    }
}
