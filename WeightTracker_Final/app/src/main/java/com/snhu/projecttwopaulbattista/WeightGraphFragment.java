package com.snhu.projecttwopaulbattista;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

//---Third-Party Library---//
// Graph visualization uses MPAndroidChart v3.1.0
// Developed by Philipp Jahoda and contributors
// Licensed under Apache License 2.0
// Source: https://github.com/PhilJay/MPAndroidChart

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeightGraphFragment extends Fragment {

    //variables

    // Data management
    private WeightRepository weightRepository;
    private WeightGraphDataProcessor graphProcessor;

    // User information
    private int currentUserId;

    // UI
    private LineChart weightLineChart;



    //view initialiation
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_weight_graph,
                container,
                false
        );

        // Retrieve current user ID
        currentUserId = requireActivity()
                .getIntent()
                .getIntExtra("USER_ID", -1);

        // Initialize data management classes
        DataBase db = new DataBase(requireContext());
        weightRepository = new WeightRepository(db);
        graphProcessor = new WeightGraphDataProcessor();

        // Initialize graph view
        weightLineChart = view.findViewById(R.id.weightLineChart);

        return view;
    }




    private void refreshWeightGraph() {

        // Retrieve current weight records
        ArrayList<WeightEntry> weightList =
                weightRepository.getWeightsForUser(currentUserId);

        // Prepare and sort graph points
        List<WeightGraphDataProcessor.GraphPoint> graphPoints =
                graphProcessor.prepareGraphData(weightList);

        List<Entry> entries = new ArrayList<>();
        List<String> dateLabels = new ArrayList<>();

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("M/d/yy", Locale.US);

        // Convert graph points into chart entries
        for (int i = 0; i < graphPoints.size(); i++) {

            WeightGraphDataProcessor.GraphPoint point =
                    graphPoints.get(i);

            entries.add(new Entry(i, point.getWeight()));
            dateLabels.add(dateFormat.format(point.getDate()));
        }

        // Handle empty weight history
        if (entries.isEmpty()) {
            weightLineChart.clear();
            weightLineChart.setNoDataText("No weight history available");
            return;
        }

        // Create line dataset
        LineDataSet dataSet =
                new LineDataSet(entries, "Weight (lbs)");

        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);

        // Configure X-axis
        XAxis xAxis = weightLineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(dateLabels)
        );

        // Configure chart display
        weightLineChart.getAxisRight().setEnabled(false);
        weightLineChart.getDescription().setEnabled(false);

        // Display updated data
        weightLineChart.setData(new LineData(dataSet));
        weightLineChart.invalidate();
    }




    @Override
    public void onResume() {
        super.onResume();

        if (weightLineChart != null) {
            refreshWeightGraph();
        }
    }
}