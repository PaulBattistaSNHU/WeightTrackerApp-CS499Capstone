package com.snhu.projecttwopaulbattista;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

//supply data for the recycler view
public class WeightAdapter extends RecyclerView.Adapter<WeightAdapter.WeightViewHolder> {
    private ArrayList<WeightEntry> weightList;
    private OnWeightClickListener listener;

    //listen for clicks on the delete and edit buttons
    public interface OnWeightClickListener{
        void onDeleteClick(WeightEntry weightEntry);
        void onEditClick(WeightEntry weightEntry);
    }

    //constructor for the adapter
    public WeightAdapter(ArrayList<WeightEntry> weightList, OnWeightClickListener listener){
        this.weightList = weightList;
        this.listener = listener;
    }


    //when a new card is created, create a visible card for the recycler view
    @NonNull
    @Override
    public WeightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.example_weight_for_recycler, parent, false);
        return new WeightViewHolder(view);
    }

    //calls to populate a card with data
    @Override
    public void onBindViewHolder(@NonNull WeightViewHolder holder, int position){

        //find the position of the card and set date and weight for that position
        WeightEntry entry = weightList.get(position);
        holder.dateText.setText(entry.getDate());
        holder.weightText.setText(String.valueOf(entry.getWeight()));

        //if delete button is pressed tells Main
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(entry);
            }
        });

        //if edit button is pressed tells Main
        holder.editButton.setOnClickListener(v ->{
            if(listener != null){
                listener.onEditClick(entry);
            }
        });
    }

    //find how many cards to display
    @Override
    public int getItemCount(){
        return weightList.size();
    }

    //updates the view if weights are added, edited or deleted
    public void updateData(ArrayList<WeightEntry> newWeightList) {
        weightList = newWeightList;
        notifyDataSetChanged();
    }

    //hold references to each card view.
    public static class WeightViewHolder extends RecyclerView.ViewHolder {

        TextView dateText;
        TextView weightText;
        Button deleteButton;
        Button editButton;

        public WeightViewHolder(@NonNull View itemView) {
            super(itemView);

            dateText = itemView.findViewById(R.id.itemDateText);
            weightText = itemView.findViewById(R.id.itemWeightText);
            deleteButton = itemView.findViewById(R.id.itemDeleteButton);
            editButton = itemView.findViewById(R.id.itemEditButton);
        }
    }
}
