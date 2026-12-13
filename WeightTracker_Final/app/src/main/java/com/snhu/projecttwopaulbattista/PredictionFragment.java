package com.snhu.projecttwopaulbattista;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.app.DatePickerDialog;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import androidx.fragment.app.Fragment;

public class PredictionFragment extends Fragment {

    //-----Variables----//

    // Database and prediction logic
    private WeightRepository weightRepository;
    private WeightPredictionCalculator predictionCalculator;

    // Current user and selected date
    private int currentUserId;
    private String selectedDate;

    // UI elements
    private TextView predictionDateText;
    private TextView predictionResult;
    private Button selectPredictionDateButton;
    private Button calculatePredictionButton;

    //---initialize fragment view---//

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_prediction,
                container,
                false
        );

        // Retrieve current user ID
        currentUserId = requireActivity()
                .getIntent()
                .getIntExtra("USER_ID", -1);

        // Initialize database and prediction calculator
        DataBase db = new DataBase(requireContext());
        weightRepository = new WeightRepository(db);
        predictionCalculator = new WeightPredictionCalculator();

        // Initialize UI elements
        predictionDateText = view.findViewById(R.id.predictionDateText);
        predictionResult = view.findViewById(R.id.predictionResult);
        selectPredictionDateButton =
                view.findViewById(R.id.selectPredictionDateButton);
        calculatePredictionButton =
                view.findViewById(R.id.calculatePredictionButton);

        // Open date picker when selected
        selectPredictionDateButton.setOnClickListener(v -> showDatePicker());

        // Calculate predicted weight when selected
        calculatePredictionButton.setOnClickListener(v -> calculatePrediction());

        return view;
    }


    //---select future prediction date---//

    private void showDatePicker() {

        Calendar today = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {

                    // Format selected date to match database records
                    selectedDate = (month + 1) + "/" +
                            dayOfMonth + "/" + year;

                    // Display selected date
                    predictionDateText.setText(selectedDate);

                    // Clear the previous prediction
                    predictionResult.setText("Predicted Weight: --");
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );

        // Only allow dates after today
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);

        datePicker.getDatePicker().setMinDate(tomorrow.getTimeInMillis());

        datePicker.show();
    }


    //---calculate predicted weight---//

    private void calculatePrediction() {

        // Check that user selected a date
        if (selectedDate == null) {
            Toast.makeText(requireContext(),
                    "Please select a prediction date",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Retrieve user's recorded weight history
        ArrayList<WeightEntry> weightList =
                weightRepository.getWeightsForUser(currentUserId);

        try {

            // Run regression prediction
            double predictedWeight =
                    predictionCalculator.predictWeight(
                            weightList, selectedDate
                    );

            // Display predicted weight
            predictionResult.setText(
                    String.format(Locale.US,
                            "Predicted Weight: %.1f lbs",
                            predictedWeight)
            );

        } catch (IllegalArgumentException e) {

            // Display error if prediction cannot be calculated
            predictionResult.setText("Predicted Weight: --");

            Toast.makeText(requireContext(),
                    e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }


}