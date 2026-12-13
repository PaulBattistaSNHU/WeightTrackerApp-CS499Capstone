package com.snhu.projecttwopaulbattista;

public class BodyFatCalculator {

    //----Male Body Fat Calculation----//

    public double calculateMale(double height, double waist,
                                double neck) {

        // Validate measurements
        if (!Double.isFinite(height) || !Double.isFinite(waist) ||
                !Double.isFinite(neck) ||
                height <= 0 || waist <= neck || neck <= 0) {

            throw new IllegalArgumentException(
                    "Invalid body measurements"
            );
        }

        // Calculate body fat percentage
        return 86.010 * Math.log10(waist - neck)
                - 70.041 * Math.log10(height)
                + 36.76;
    }


    //----Female Body Fat Calculation----//

    public double calculateFemale(double height, double waist, double hip, double neck) {

        // Validate measurements
        if (!Double.isFinite(height) || !Double.isFinite(waist) ||
                !Double.isFinite(hip) || !Double.isFinite(neck) ||
                height <= 0 || waist <= 0 || hip <= 0 ||
                neck <= 0 || waist + hip <= neck) {

            throw new IllegalArgumentException(
                    "Invalid body measurements"
            );
        }

        // Calculate body fat percentage
        return 163.205 * Math.log10(waist + hip - neck) - 97.684 * Math.log10(height) - 78.387;
    }
}

