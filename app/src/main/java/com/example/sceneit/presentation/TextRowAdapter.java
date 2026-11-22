package com.example.sceneit.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;

import java.util.List;

// One line of text per row, used for list names on the account page and movie titles in a list.
public class TextRowAdapter extends RecyclerView.Adapter<TextRowAdapter.Row> {

    // the screen decides what a tap does, the adapter only reports which row it was
    public interface OnRowClickListener {
        void onRowClick(int position);
    }

    private final List<String> labels;
    private final List<String> details;
    private final OnRowClickListener clickListener;
    private final OnRowClickListener removeListener;

    // either listener can be null when a screen has nothing to do on a tap or long press
    public TextRowAdapter(List<String> labels, List<String> details, OnRowClickListener clickListener, OnRowClickListener removeListener) {
        this.labels = labels;
        this.details = details;
        this.clickListener = clickListener;
        this.removeListener = removeListener;
    }

    // remembers one row's text view, so findViewById runs once per row
    public static class Row extends RecyclerView.ViewHolder {
        final TextView label;
        final TextView detail;
        final TextView removeButton;

        Row(View row) {
            super(row);
            label = row.findViewById(R.id.rowText);
            detail = row.findViewById(R.id.rowDetail);
            removeButton = row.findViewById(R.id.rowRemove);
        }
    }

    @NonNull
    @Override
    public Row onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_text_row, parent, false);
        return new Row(row);
    }

    @Override
    public void onBindViewHolder(@NonNull Row row, int position) {
        row.label.setText(labels.get(position));

        //only show the right text when the screen gave one for this row
        if (details != null) {
            row.detail.setText(details.get(position));
            row.detail.setVisibility(View.VISIBLE);
        } else {
            row.detail.setVisibility(View.GONE);
        }

        if (clickListener != null) {
            row.itemView.setOnClickListener(v -> clickListener.onRowClick(row.getBindingAdapterPosition()));
        }

        if (removeListener != null) {
            row.removeButton.setVisibility(View.VISIBLE);
            row.removeButton.setOnClickListener(v -> removeListener.onRowClick(row.getBindingAdapterPosition()));
        } else {
            row.removeButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return labels.size();
    }
}
