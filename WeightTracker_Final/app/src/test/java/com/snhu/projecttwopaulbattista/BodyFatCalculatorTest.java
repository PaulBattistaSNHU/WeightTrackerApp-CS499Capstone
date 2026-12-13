package com.snhu.projecttwopaulbattista;

import org.junit.Test;

import static org.junit.Assert.*;

public class BodyFatCalculatorTest {

    @Test
    public void maleCalculationReturnsExpectedResult() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        double result = calculator.calculateMale(
                70, 34, 15
        );

        assertEquals(17.5, result, 0.2);
    }


    @Test
    public void femaleCalculationReturnsExpectedResult() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        double result = calculator.calculateFemale(
                65, 28, 38, 13
        );

        assertEquals(25.9, result, 0.2);
    }


    //----Invalid Measurement Tests----//

    @Test(expected = IllegalArgumentException.class)
    public void invalidMaleMeasurementsAreRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateMale(70, 14, 15);
    }


    @Test(expected = IllegalArgumentException.class)
    public void zeroHeightIsRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateFemale(0, 28, 38, 13);
    }


    @Test(expected = IllegalArgumentException.class)
    public void zeroNeckMeasurementIsRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateMale(70, 34, 0);
    }


    @Test(expected = IllegalArgumentException.class)
    public void invalidFemaleMeasurementsAreRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateFemale(65, 10, 5, 16);
    }


    @Test(expected = IllegalArgumentException.class)
    public void nonFiniteMaleMeasurementsAreRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateMale(70, Double.NaN, 15);
    }


    @Test(expected = IllegalArgumentException.class)
    public void infiniteFemaleMeasurementsAreRejected() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        calculator.calculateFemale(
                65, 28, Double.POSITIVE_INFINITY, 13
        );
    }


    //----Boundary Condition Tests----//

    @Test
    public void maleCalculationNearValidBoundary() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        // Waist must be greater than neck
        double result = calculator.calculateMale(
                70, 15.1, 15
        );

        assertTrue(Double.isFinite(result));
    }


    @Test
    public void femaleCalculationNearValidBoundary() {

        BodyFatCalculator calculator = new BodyFatCalculator();

        // Waist + hip must be greater than neck
        double result = calculator.calculateFemale(
                65, 8, 8, 15.9
        );

        assertTrue(Double.isFinite(result));
    }
}