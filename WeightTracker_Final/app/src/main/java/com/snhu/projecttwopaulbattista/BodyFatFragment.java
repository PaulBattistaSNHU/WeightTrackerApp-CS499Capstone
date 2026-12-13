
package com.snhu.projecttwopaulbattista;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

import androidx.fragment.app.Fragment;

public class BodyFatFragment extends Fragment {

    //-----Variables----//

    // UI elements
    private RadioGroup bodyFatFormulaGroup;
    private EditText hipInput;
    private EditText heightInput;
    private EditText waistInput;
    private EditText neckInput;
    private Button calculateBodyFatButton;
    private TextView bodyFatResult;

    // Calculator logic
    private BodyFatCalculator bodyFatCalculator;


    //---initialize fragment view---//

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_body_fat,
                container,
                false
        );

        //---formula selection setup---//

        bodyFatFormulaGroup = view.findViewById(R.id.bodyFatFormulaGroup);
        hipInput = view.findViewById(R.id.hipInput);

        // Initialize calculator
        bodyFatCalculator = new BodyFatCalculator();

        // Initialize measurement inputs
        heightInput = view.findViewById(R.id.heightInput);
        waistInput = view.findViewById(R.id.waistInput);
        neckInput = view.findViewById(R.id.neckInput);

        // Initialize calculate button and result
        calculateBodyFatButton = view.findViewById(R.id.calculateBodyFatButton);
        bodyFatResult = view.findViewById(R.id.bodyFatResult);


        // Show hip measurement only for female calculation
        bodyFatFormulaGroup.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.femaleFormulaButton) {
                hipInput.setVisibility(View.VISIBLE);
            } else {
                hipInput.setVisibility(View.GONE);
            }
        });

        // Calculate body fat when button is pressed
        calculateBodyFatButton.setOnClickListener(v -> calculateBodyFat());
        return view;
    }


    //---calculate body fat percentage---//
    private void calculateBodyFat() {

        // Get measurements entered by user
        String heightText = heightInput.getText().toString().trim();
        String waistText = waistInput.getText().toString().trim();
        String neckText = neckInput.getText().toString().trim();
        String hipText = hipInput.getText().toString().trim();

        // Check which formula is selected
        boolean isFemale = bodyFatFormulaGroup.getCheckedRadioButtonId()
                == R.id.femaleFormulaButton;

        // Check for missing measurements
        if (heightText.isEmpty() || waistText.isEmpty() ||
                neckText.isEmpty() || (isFemale && hipText.isEmpty())) {

            Toast.makeText(requireContext(),
                    "Please enter all required measurements",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert entered measurements to numbers
        try {
            double height = Double.parseDouble(heightText);
            double waist = Double.parseDouble(waistText);
            double neck = Double.parseDouble(neckText);

            double result;

            // Calculate using the selected formula
            if (isFemale) {

                double hip = Double.parseDouble(hipText);

                result = bodyFatCalculator.calculateFemale(
                        height, waist, hip, neck
                );

            } else {

                result = bodyFatCalculator.calculateMale(
                        height, waist, neck
                );
            }

            // Display the calculated percentage
            bodyFatResult.setText(
                    String.format(Locale.US, "Body Fat: %.1f%%", result)
            );

        } catch (NumberFormatException e) {

            // Handle measurements that are not valid numbers
            Toast.makeText(requireContext(),
                    "Please enter valid numbers",
                    Toast.LENGTH_SHORT).show();

            bodyFatResult.setText("Body Fat: --");

        } catch (IllegalArgumentException e) {

            // Handle invalid physical measurements
            Toast.makeText(requireContext(),
                    "Please enter valid body measurements",
                    Toast.LENGTH_SHORT).show();

            bodyFatResult.setText("Body Fat: --");
        }
    }


}
