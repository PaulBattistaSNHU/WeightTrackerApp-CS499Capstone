
package com.snhu.projecttwopaulbattista;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class WeightPredictionCalculatorTest {

    //---test linear weight prediction---//

    @Test
    public void predictsWeightFromLinearData() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/8/2026", 198f));
        weights.add(new WeightEntry(3, "11/15/2026", 196f));
        weights.add(new WeightEntry(4, "11/22/2026", 194f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        double prediction = calculator.predictWeight(
                weights, "11/29/2026"
        );

        assertEquals(192.0, prediction, 0.001);
    }


    //---test averaging measurements on the same date---//

    @Test
    public void averagesDuplicateDates() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        // November 1 average = 210
        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/1/2026", 220f));

        weights.add(new WeightEntry(3, "11/8/2026", 203f));
        weights.add(new WeightEntry(4, "11/15/2026", 196f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        double prediction = calculator.predictWeight(
                weights, "11/22/2026"
        );

        assertEquals(189.0, prediction, 0.001);
    }


    //---test records entered out of chronological order---//

    @Test
    public void handlesUnsortedWeightHistory() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/15/2026", 196f));
        weights.add(new WeightEntry(2, "11/1/2026", 200f));
        weights.add(new WeightEntry(3, "11/8/2026", 198f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        double prediction = calculator.predictWeight(
                weights, "11/22/2026"
        );

        assertEquals(194.0, prediction, 0.001);
    }


    //---test insufficient weight history---//

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInsufficientData() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        calculator.predictWeight(weights, "11/15/2026");
    }


    //---test invalid weight measurements---//

    @Test
    public void skipsInvalidWeights() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/8/2026", -50f));
        weights.add(new WeightEntry(3, "11/15/2026", 196f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        double prediction = calculator.predictWeight(
                weights, "11/29/2026"
        );

        assertEquals(192.0, prediction, 0.001);
    }


    //---test invalid prediction date---//

    @Test(expected = IllegalArgumentException.class)
    public void rejectsPastPredictionDate() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/15/2026", 196f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        // Prediction date is before the latest measurement
        calculator.predictWeight(weights, "11/8/2026");
    }
    //---test multiple measurements on only one date---//

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSingleUniqueDate() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/1/2026", 198f));
        weights.add(new WeightEntry(3, "11/1/2026", 202f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        calculator.predictWeight(weights, "11/15/2026");
    }


    //---test prediction with no weight change---//

    @Test
    public void predictsConstantWeight() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/8/2026", 200f));
        weights.add(new WeightEntry(3, "11/15/2026", 200f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        double prediction = calculator.predictWeight(
                weights, "11/22/2026"
        );

        assertEquals(200.0, prediction, 0.001);
    }


    //---test empty weight history---//

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyHistory() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        calculator.predictWeight(weights, "11/22/2026");
    }


    //---test prediction on latest measurement date---//

    @Test(expected = IllegalArgumentException.class)
    public void rejectsLatestMeasurementDate() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/8/2026", 198f));

        WeightPredictionCalculator calculator =
                new WeightPredictionCalculator();

        calculator.predictWeight(weights, "11/8/2026");
    }
}
