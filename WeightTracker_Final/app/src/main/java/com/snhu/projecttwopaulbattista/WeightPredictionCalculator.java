package com.snhu.projecttwopaulbattista;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class WeightPredictionCalculator {

    //-----Variables----//

    // Number of milliseconds in one day
    private static final long MILLISECONDS_PER_DAY = 86400000L;


    //---predict future weight---//

    public double predictWeight(List<WeightEntry> weightEntries,
                                String predictionDate) {

        // Check for missing weight history
        if (weightEntries == null || weightEntries.isEmpty()) {
            throw new IllegalArgumentException(
                    "No weight history available"
            );
        }

        // Convert the requested prediction date into a day number
        long targetDay = parseDate(predictionDate);

        // Store each day's total weight and measurement count
        HashMap<Long, double[]> dailyWeights = new HashMap<>();

        // Track the earliest and latest recorded dates
        long earliestDay = Long.MAX_VALUE;
        long latestDay = Long.MIN_VALUE;


        //---group measurements by date---//

        for (WeightEntry entry : weightEntries) {

            // Skip invalid weight records
            if (entry == null ||
                    entry.getDate() == null ||
                    !Float.isFinite(entry.getWeight()) ||
                    entry.getWeight() <= 0) {
                continue;
            }

            long day;

            try {
                day = parseDate(entry.getDate());
            } catch (IllegalArgumentException e) {
                continue;
            }

            // Create a group if this date is not already present
            if (!dailyWeights.containsKey(day)) {
                dailyWeights.put(day, new double[]{0, 0});
            }

            // Update the total weight and measurement count
            double[] values = dailyWeights.get(day);

            values[0] += entry.getWeight();
            values[1]++;

            // Track the date range
            earliestDay = Math.min(earliestDay, day);
            latestDay = Math.max(latestDay, day);
        }


        //---validate available data---//

        // Regression requires at least two distinct dates
        int n = dailyWeights.size();

        if (n < 2) {
            throw new IllegalArgumentException(
                    "At least two different measurement dates are required"
            );
        }

        // Only allow predictions after the latest recorded date
        if (targetDay <= latestDay) {
            throw new IllegalArgumentException(
                    "Prediction date must be after the latest measurement"
            );
        }


        //---calculate regression totals---//

        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;

        for (Map.Entry<Long, double[]> group : dailyWeights.entrySet()) {

            // Calculate elapsed days from the earliest measurement
            double x = group.getKey() - earliestDay;

            // Calculate the average weight for this date
            double[] values = group.getValue();
            double y = values[0] / values[1];

            // Update regression totals
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }


        //---calculate regression equation---//

        // Calculate the slope
        double denominator = n * sumX2 - sumX * sumX;

        if (denominator <= 0) {
            throw new IllegalArgumentException(
                    "Unable to calculate regression"
            );
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;

        // Calculate the y-intercept
        double intercept = (sumY - slope * sumX) / n;


        //---predict weight---//

        double futureX = targetDay - earliestDay;

        double prediction = slope * futureX + intercept;

        // Reject impossible numerical results
        if (!Double.isFinite(prediction) || prediction <= 0) {
            throw new IllegalArgumentException(
                    "Prediction is outside the valid weight range"
            );
        }

        return prediction;
    }


    //---convert date string into a day number---//

    private long parseDate(String dateText) {

        if (dateText == null) {
            throw new IllegalArgumentException("Date is required");
        }

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("M/d/yyyy", Locale.US);

        dateFormat.setLenient(false);

        // Use UTC so daylight saving changes do not affect day counts
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        try {
            Date date = dateFormat.parse(dateText);

            if (date == null) {
                throw new IllegalArgumentException("Invalid date");
            }

            return date.getTime() / MILLISECONDS_PER_DAY;

        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date", e);
        }
    }
}
