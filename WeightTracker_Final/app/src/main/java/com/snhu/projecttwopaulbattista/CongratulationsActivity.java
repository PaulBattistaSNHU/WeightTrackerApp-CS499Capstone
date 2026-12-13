package com.snhu.projecttwopaulbattista;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
public class CongratulationsActivity extends AppCompatActivity{

    //variables
    private DataBase db;
    private Button keepGoingButton;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        //set the view
        setContentView(R.layout.congratulations_screen);

        db = new DataBase(this);

        //get user id that was passed from main
        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        //set button view and start a listener
        keepGoingButton = findViewById(R.id.button);
        keepGoingButton.setOnClickListener(v -> {

            //reset the goal weight
            db.resetGoalWeight(currentUserId);

            //move back to main activity
            Intent intent = new Intent(CongratulationsActivity.this, MainActivity.class);
            intent.putExtra("USER_ID", currentUserId);

            startActivity(intent);
            finish();
        });
    }

}
