package com.snhu.projecttwopaulbattista;

import java.util.ArrayList;

public class WeightRepository {

    private final DataBase database;

    //receive the database helper through the constructor
    public WeightRepository(DataBase database){
        this.database = database;
    }

    //retrieve all weight records belonging to a user
    public ArrayList<WeightEntry> getWeightsForUser(int userId){
        return database.getWeightsForUser(userId);
    }

    //delete a weight record belonging to a user
    public boolean deleteWeight(int userId, int weightId){
        return database.deleteWeight(userId, weightId);
    }
}