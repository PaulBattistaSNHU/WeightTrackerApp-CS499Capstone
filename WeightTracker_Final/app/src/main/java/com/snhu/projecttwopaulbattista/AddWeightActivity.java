package com.snhu.projecttwopaulbattista;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.DatePickerDialog;
import java.util.Calendar;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class AddWeightActivity extends AppCompatActivity {

    //variables
    private DataBase db;
    private int weightId = -1;
    private boolean isEditing = false;
    private EditText dateEditText;
    private EditText weightEditText;
    private Button submitButton;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_weight_screen);

        db = new DataBase(this);

        //set views
        dateEditText = findViewById(R.id.editTextDate);
        weightEditText = findViewById(R.id.editTextNumberDecimal);
        submitButton = findViewById(R.id.submitButton);

        //listener for the date edit text, starts date picker if clicked
        dateEditText.setFocusable(false);
        dateEditText.setOnClickListener(v -> showDatePicker());

        //listener for submit button, calls addWeight when pressed
        submitButton.setOnClickListener(v -> addWeight());

        //set user id and weight id with values passed from main
        currentUserId = getIntent().getIntExtra("USER_ID", -1);
        weightId = getIntent().getIntExtra("WEIGHT_ID", -1);

        //values to be used if the user is editing a weight card
        String existingDate = getIntent().getStringExtra("DATE");
        float existingWeight = getIntent().getFloatExtra("WEIGHT", -1);

        //if the weightId already existed than the user is editing a card not creating one
        if (weightId != -1){

            //set editing to true and set the new values of weight and date
            isEditing = true;
            dateEditText.setText(existingDate);
            weightEditText.setText(String.valueOf(existingWeight));
        }
    }


    //add a new weight
    private void addWeight(){

        //get user values that they entered and normalize them
        String date = dateEditText.getText().toString().trim();
        String weightText = weightEditText.getText().toString().trim();

        //if either is empty show a toast and return
        if (date.isEmpty() || weightText.isEmpty()){
            Toast.makeText(this, "Enter date and weight", Toast.LENGTH_SHORT).show();
            return;
        }


        //---Validate Weight---//
        float weight;

        try {
            weight = Float.parseFloat(weightText);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Enter a valid weight",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Float.isFinite(weight) || weight <= 0) {
            Toast.makeText(this,
                    "Weight must be greater than zero",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success;


        //if the user is editing an existing weight
        if(isEditing){

            //update the weight in the database
            success = db.updateWeight(currentUserId, weightId, date, weight);
        }

        //user is not editing
        else{

            //add weight in database
            success = db.addWeight(currentUserId, date, weight);
        }

        //toast if successful
        if (success){
            Toast.makeText(this, isEditing ? "Weight Updated" : "Added Successfully", Toast.LENGTH_SHORT).show();
            finish();
        }

        //toast if failed
        else{
            Toast.makeText(this, "Error saving weight", Toast.LENGTH_SHORT).show();
        }
    }


    //have a calendar show up for the date entry
    private void showDatePicker(){
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DATE);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear,selectedMonth, selectedDay) ->{
            String selectedDate = (selectedMonth + 1) + "/" + selectedDay + "/" + selectedYear;

            dateEditText.setText(selectedDate);
        },
                year,
                month,
                day
        );
        datePickerDialog.show();
    }
}
