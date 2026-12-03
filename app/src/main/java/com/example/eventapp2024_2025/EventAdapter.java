
package com.example.eventapp2024_2025;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp2024_2025.databinding.ItemEventBinding;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    List<Event> events;

    public EventAdapter(List<Event> events) {
        this.events = events;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ItemEventBinding binding = ItemEventBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);

        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {

        Event event = events.get(position);

        holder.binding.eventTitleTv.setText(event.getEventTitle());

        holder.binding.eventLocationTv.setText(event.getEventLocation());

        holder.binding.eventDateTv.setText(
                new SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(event.getEventDate()));

        if (event.getTicketPrice() == 0) {
            holder.binding.ticketPriceTv.setText("Free");
        } else {
            holder.binding.ticketPriceTv.setText(
                    "Ticket Price: " + String.format(Locale.US, "%.2f", event.getTicketPrice()));
        }

        if (event.getEventPhoto() != null) {
            holder.binding.eventPhotoIv.setImageBitmap(event.getEventPhoto());
        }
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public class EventViewHolder extends RecyclerView.ViewHolder {

        ItemEventBinding binding;

        public EventViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
