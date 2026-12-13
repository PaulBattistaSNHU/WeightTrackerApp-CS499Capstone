package com.snhu.projecttwopaulbattista;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class WeightEntriesFragment extends Fragment {

    //--variables

    private WeightRepository weightRepository;

    private RecyclerView weightRecycler;
    private WeightAdapter weightAdapter;
    private ArrayList<WeightEntry> weightList;

    private int currentUserId;



    //view initialization

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_weight_entries,
                container,
                false
        );

        // Get the current user's ID from MainActivity
        currentUserId = requireActivity()
                .getIntent()
                .getIntExtra("USER_ID", -1);

        // Initialize repository
        DataBase db = new DataBase(requireContext());
        weightRepository = new WeightRepository(db);

        // Initialize RecyclerView
        weightRecycler = view.findViewById(R.id.weightRecycler);

        // Retrieve user's weight records
        weightList = weightRepository.getWeightsForUser(currentUserId);

        // Configure adapter and click listeners
        weightAdapter = new WeightAdapter(
                weightList,
                new WeightAdapter.OnWeightClickListener() {

                    @Override
                    public void onDeleteClick(WeightEntry weightEntry) {

                        boolean deleted = weightRepository.deleteWeight(
                                currentUserId,
                                weightEntry.getId()
                        );

                        if (deleted) {
                            Toast.makeText(requireContext(),
                                    "Entry Deleted",
                                    Toast.LENGTH_SHORT).show();

                            refreshWeightList();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Could not delete entry",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onEditClick(WeightEntry weightEntry) {

                        Intent intent = new Intent(
                                requireContext(),
                                AddWeightActivity.class
                        );

                        intent.putExtra("USER_ID", currentUserId);
                        intent.putExtra("WEIGHT_ID", weightEntry.getId());
                        intent.putExtra("DATE", weightEntry.getDate());
                        intent.putExtra("WEIGHT", weightEntry.getWeight());

                        startActivity(intent);
                    }
                }
        );

        // Configure horizontal layout
        weightRecycler.setLayoutManager(
                new LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        weightRecycler.setAdapter(weightAdapter);

        return view;
    }



    private void refreshWeightList() {

        weightList = weightRepository.getWeightsForUser(
                currentUserId
        );

        weightAdapter.updateData(weightList);
    }



    @Override
    public void onResume() {
        super.onResume();

        if (weightAdapter != null) {
            refreshWeightList();
        }
    }
}