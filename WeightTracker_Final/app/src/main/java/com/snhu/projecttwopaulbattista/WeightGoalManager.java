package com.snhu.projecttwopaulbattista;

import java.util.ArrayList;

public class WeightGoalManager {

    private final DataBase database;
    private final WeightRepository weightRepository;

    public WeightGoalManager(
            DataBase database,
            WeightRepository weightRepository) {

        this.database = database;
        this.weightRepository = weightRepository;
    }

    // Get the user's current goal weight
    public float getGoalWeight(int userId) {
        return database.getGoalWeight(userId);
    }

    // Update the user's goal weight
    public boolean updateGoalWeight(int userId, float goalWeight) {
        if (goalWeight <= 0 || !Float.isFinite(goalWeight)) {
            return false;
        }

        return database.updateGoalWeight(userId, goalWeight);
    }

    // Reset the user's goal weight
    public boolean resetGoalWeight(int userId) {
        return database.resetGoalWeight(userId);
    }

    // Check whether the user has reached their goal
    public boolean checkGoalReached(int userId) {

        float goalWeight = database.getGoalWeight(userId);

        if (goalWeight <= 0) {
            return false;
        }

        ArrayList<WeightEntry> weights =
                weightRepository.getWeightsForUser(userId);

        for (WeightEntry entry : weights) {

            //TEMP -- Changed check to less than Rather than equal.
            if (entry.getWeight() <= goalWeight) {
                return true;
            }
        }

        return false;
    }
}
