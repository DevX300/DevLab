package com.devlab.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devlab.R;

import java.util.ArrayList;
import java.util.List;

public class SuggestionAdapter extends RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder> {
    public interface Listener {
        void onSearch(String text);
        void onFill(String text);
    }
    private final List<String> suggestions = new ArrayList<>();
    private final Listener listener;
    public SuggestionAdapter(Listener listener) {this.listener = listener;}
    public void submit(List<String> list) {
        suggestions.clear();
        suggestions.addAll(list);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public SuggestionAdapter.SuggestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_suggestion, parent, false);
        return new SuggestionViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull SuggestionAdapter.SuggestionViewHolder holder, int position) {
        String suggestion = suggestions.get(position);
        holder.text.setText(suggestion);
        holder.itemView.setOnClickListener(v -> listener.onSearch(suggestion));

        holder.fill.setOnClickListener(v -> listener.onFill(suggestion));
    }
    @Override
    public int getItemCount() {
        return suggestions.size();
    }
    public static class SuggestionViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        ImageView fill;
        public SuggestionViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.suggestionText);
            fill = itemView.findViewById(R.id.suggestionFill);
        }
    }
}
