
package com.snhu.projecttwopaulbattista;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


public class MainActivity extends AppCompatActivity {

    //-----Variables----//

    // Database and application logic
    private DataBase db;
    private WeightRepository weightRepository;
    private WeightGoalManager goalManager;

    // Current user
    private int currentUserId;

    // UI elements
    private TextView userGoalWeight;
    private TextView goalWeightTitle;
    private FloatingActionButton floatingActionButton;
    private BottomNavigationView bottomNavigation;


    //---initialize activities---//

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize the layout and edge-to-edge display
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database, repository, and goal manager
        db = new DataBase(this);
        weightRepository = new WeightRepository(db);
        goalManager = new WeightGoalManager(db, weightRepository);

        // Retrieve user ID passed from LoginActivity
        currentUserId = getIntent().getIntExtra("USER_ID", -1);


        //---goal weight display setup---//

        userGoalWeight = findViewById(R.id.userGoalWeight);
        goalWeightTitle = findViewById(R.id.goalWeightTitle);

        // Display existing goal or prompt user to enter one
        float goal = goalManager.getGoalWeight(currentUserId);

        if (goal > 0) {
            userGoalWeight.setText(goal + " lbs");
        } else {
            userGoalWeight.setText("Tap to set goal weight");
        }

        // Open goal weight dialog when selected
        userGoalWeight.setOnClickListener(v -> showGoalDialog());


        //----add weight button setup----//

        floatingActionButton = findViewById(R.id.floatingActionButton);

        floatingActionButton.setOnClickListener(v -> {

            // Open AddWeightActivity to create a new entry
            Intent intent = new Intent(MainActivity.this, AddWeightActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });


        //----bottom hotbar navigation setup----//

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Switch Fragments when a navigation item is selected
        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_entries) {

                // Show goal weight on the Entries screen
                goalWeightTitle.setVisibility(View.VISIBLE);
                userGoalWeight.setVisibility(View.VISIBLE);
                floatingActionButton.setVisibility(View.VISIBLE);

                // Display weight entries Fragment
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragmentContainer,
                                new WeightEntriesFragment()
                        )
                        .commit();

                return true;

            } else if (itemId == R.id.nav_graph) {

                // Show goal weight on the graph screen
                goalWeightTitle.setVisibility(View.VISIBLE);
                userGoalWeight.setVisibility(View.VISIBLE);
                floatingActionButton.setVisibility(View.VISIBLE);

                // Display weight graph Fragment
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragmentContainer,
                                new WeightGraphFragment()
                        )
                        .commit();

                return true;

            } else if (itemId == R.id.nav_body_fat) {

                // Hide weight-entry controls on the calculator screen
                goalWeightTitle.setVisibility(View.GONE);
                userGoalWeight.setVisibility(View.GONE);
                floatingActionButton.setVisibility(View.GONE);

                // Display body fat calculator Fragment
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragmentContainer,
                                new BodyFatFragment()
                        )
                        .commit();

                return true;
            } else if (itemId == R.id.nav_prediction) {

                //hide the weight entry controls in prediction tab
                goalWeightTitle.setVisibility(View.GONE);
                userGoalWeight.setVisibility(View.GONE);
                floatingActionButton.setVisibility(View.GONE);

                // Display weight prediction Fragment
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragmentContainer,
                                new PredictionFragment()
                        )
                        .commit();

                return true;
            }

            return false;
        });

        // Display weight entries when MainActivity first opens
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_entries);
        }
    }


    //---Goal weight Dialog---//

    private void showGoalDialog() {

        // Create input field
        EditText input = new EditText(this);

        input.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter Goal weight");

        // Build and display goal weight dialog
        new AlertDialog.Builder(this)
                .setTitle("Goal Weight")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {

                    String goalText = input.getText().toString().trim();

                    // Check for empty input
                    if (goalText.isEmpty()) {
                        Toast.makeText(this, "Enter a goal weight",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validate numerical input and update goal
                    try {
                        float goal = Float.parseFloat(goalText);

                        if (goal <= 0 || !Float.isFinite(goal)) {
                            Toast.makeText(this, "Goal weight must be positive",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (goalManager.updateGoalWeight(currentUserId, goal)) {
                            userGoalWeight.setText(goal + " lbs");
                            Toast.makeText(this, "Goal updated",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Could not save goal",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter a valid number",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    //---when activity resumes---//

    @Override
    protected void onResume() {
        super.onResume();

        // Check whether the user has reached their goal weight
        if (goalManager != null &&
                goalManager.checkGoalReached(currentUserId)) {

            Intent intent = new Intent(
                    MainActivity.this,
                    CongratulationsActivity.class
            );

            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
    }
}
