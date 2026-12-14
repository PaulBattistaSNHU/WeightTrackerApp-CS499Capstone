package com.snhu.projecttwopaulbattista;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Currency;


public class MainActivity extends AppCompatActivity {

    //variables
    private DataBase db;
    private RecyclerView weightRecycler;
    private WeightAdapter weightAdapter;
    private ArrayList<WeightEntry> weightList;
    private TextView userGoalWeight;
    private static final int SMS_PERMISSION_CODE = 100;
    private com.google.android.material.floatingactionbutton.FloatingActionButton floatingActionButton;
    private int currentUserId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        //instantiate the database
        db = new DataBase(this);

        //set current user ID using value passed from login screen
        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        //set the recycler view
        weightRecycler = findViewById(R.id.weightRecycler);

        //populate the weightlist for the recyclerview with userdata
        weightList = db.getWeightsForUser(currentUserId);

        //listeners for the weightlist
        weightAdapter = new WeightAdapter(weightList, new WeightAdapter.OnWeightClickListener(){

            //if delete is pressed
            @Override
            public void onDeleteClick(WeightEntry weightEntry) {

                //delete the entry and show toast message
                db.deleteWeight(weightEntry.getId());
                Toast.makeText(MainActivity.this, "Entry Deleted", Toast.LENGTH_SHORT).show();
                refreshWeightList();
            }

            //if edit is pressed
            @Override
            public void onEditClick(WeightEntry weightEntry){

                //move to the add weight screen and pass existing values
                Intent intent = new Intent(MainActivity.this, AddWeightActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("WEIGHT_ID", weightEntry.getId());
                intent.putExtra("DATE", weightEntry.getDate());
                intent.putExtra("WEIGHT", weightEntry.getWeight());
                startActivity(intent);
            }
        });

        //on create request sms permission
        requestSmsPermission();

        //set up the recycler view and populate it with users values
        weightRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false));
        weightRecycler.setAdapter(weightAdapter);

        //set goal weight view
        userGoalWeight = findViewById(R.id.userGoalWeight);

        //Show the users goal weight, or prompt them to enter if they dont have one yet
        float goal = db.getGoalWeight(currentUserId);
        if (goal > 0){
            userGoalWeight.setText(goal + " lbs");
        }
        else {
            userGoalWeight.setText("Tap to set goal weight");
        }

        //check if the user taps the goal weight area, if pressed open chat box
        userGoalWeight.setOnClickListener(v -> showGoalDialog());


        //set floating action button view and check if its clicked
        floatingActionButton = findViewById(R.id.floatingActionButton);
        floatingActionButton.setOnClickListener(v ->{

            //if clicked move to add weight activity
            Intent intent = new Intent(MainActivity.this, AddWeightActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });
    }


    //if the user taps goal weight text
    private void showGoalDialog(){

        //make new edit text
        EditText input = new EditText(this);

        //only allow user to type numbers
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter Goal weight");

        //structure for the dialog
        new AlertDialog.Builder(this)
                .setTitle("Goal Weight")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String goalText = input.getText().toString().trim();

                    //toast if nothing is entered
                    if(goalText.isEmpty()){
                        Toast.makeText(this, "Enter a goal weight", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    //sets goal weight in db
                    float goal = Float.parseFloat(goalText);
                    if (db.updateGoalWeight(currentUserId, goal)){
                        userGoalWeight.setText(goal + " lbs");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    //refreshes the weightlist and adds new entries to the recycler
    private void refreshWeightList(){
        weightList = db.getWeightsForUser(currentUserId);
        weightAdapter.updateData(weightList);
    }

    //checks if the goal weight is equal to entered weight
    private void checkGoalReached(){

        //get users goal
        float goal = db.getGoalWeight(currentUserId);

        //goal is not set or invalid
        if(goal <= 0){
            return;
        }

        //the list of weights the user has entered already
        ArrayList<WeightEntry> weights = db.getWeightsForUser(currentUserId);

        //for each entry in the array
        for (WeightEntry entry : weights){

            //if the entry weight is equal to the goal
            if (entry.getWeight() == goal){

                //send sms message
                sendGoalSms();

                //move to congratulations screen
                Intent intent = new Intent(MainActivity.this, CongratulationsActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return;
            }
        }
    }

    //requests sms permission
    private void requestSmsPermission(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }
    }

    //Sends a message if sms permission has been granted
    //currently I hard coded value for the destination address to demonstrate that it functions
    private void sendGoalSms(){
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED){
            SmsManager smsManager = SmsManager.getDefault();

            //Change phone number to the testing device's, currently set to my number for testing purposes
            smsManager.sendTextMessage("3038452197", null,"You've reached your goal weight!" ,null,null);
        }
    }


    @Override
    protected void onResume(){
        super.onResume();

        //on resume refresh the list and check if the goal weight has been reached
        if (weightAdapter != null){
            refreshWeightList();
            checkGoalReached();
        }
    }
}