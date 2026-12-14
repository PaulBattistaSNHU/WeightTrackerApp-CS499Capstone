package com.snhu.projecttwopaulbattista;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {


    //variables for login screen
    private DataBase db;
    private EditText userNameText;
    private EditText passwordText;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        //on create set the views and start database
        setContentView(R.layout.login_screen);

        db = new DataBase(this);

        userNameText = findViewById(R.id.userNameText);
        passwordText = findViewById(R.id.passwordText);
        loginButton = findViewById(R.id.loginButton);

        //check if user presses the login button
        loginButton.setOnClickListener(v -> loginUser());
    }

    //function for logging in the user, checks against the database
    private void loginUser(){

        String username = userNameText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        //if user failed to enter a username or password show a toast
        if(username.isEmpty() || password.isEmpty()){
            Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        //try to login the user using given username and password and retrieve their id. Gives -1 if it failed
        int userId = db.loginUser(username, password);

        //if login failed show toast
        if (userId == -1){
            Toast.makeText(this, "incorrect password", Toast.LENGTH_SHORT).show();
        }

        //if login succeeds
        else {

            //pass the user id and move to main activity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("USER_ID", userId);

            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
            startActivity(intent);
            finish();
        }
    }

}
