package com.snhu.projecttwopaulbattista;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class WeightGraphDataProcessorTest {

    @Test
    public void graphDataIsSortedChronologically() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/10/2026", 190f));
        weights.add(new WeightEntry(2, "9/5/2026", 200f));
        weights.add(new WeightEntry(3, "10/15/2026", 195f));

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        List<WeightGraphDataProcessor.GraphPoint> points =
                processor.prepareGraphData(weights);

        assertEquals(3, points.size());

        // Oldest measurement should come first
        assertEquals(200f, points.get(0).getWeight(), 0.001f);
        assertEquals(195f, points.get(1).getWeight(), 0.001f);
        assertEquals(190f, points.get(2).getWeight(), 0.001f);
    }

    @Test
    public void invalidWeightsAreExcluded() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/2/2026", -50f));

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        List<WeightGraphDataProcessor.GraphPoint> points =
                processor.prepareGraphData(weights);

        assertEquals(1, points.size());
        assertEquals(200f, points.get(0).getWeight(), 0.001f);
    }

    @Test
    public void emptyHistoryReturnsEmptyList() {

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        assertTrue(processor.prepareGraphData(
                new ArrayList<>()).isEmpty());
    }

    @Test
    public void duplicateDatesArePreserved() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/1/2026", 198f));

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        List<WeightGraphDataProcessor.GraphPoint> points =
                processor.prepareGraphData(weights);

        assertEquals(2, points.size());

        // Both measurements should be preserved
        assertEquals(200f, points.get(0).getWeight(), 0.001f);
        assertEquals(198f, points.get(1).getWeight(), 0.001f);

        // Both measurements should have the same date
        assertEquals(points.get(0).getDate(), points.get(1).getDate());
    }

    @Test
    public void invalidDatesAreExcluded() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "2/30/2026", 195f));

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        List<WeightGraphDataProcessor.GraphPoint> points =
                processor.prepareGraphData(weights);

        assertEquals(1, points.size());
        assertEquals(200f, points.get(0).getWeight(), 0.001f);
    }

    @Test
    public void nullHistoryReturnsEmptyList() {

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        assertTrue(processor.prepareGraphData(null).isEmpty());
    }

    @Test
    public void nonFiniteWeightsAreExcluded() {

        ArrayList<WeightEntry> weights = new ArrayList<>();

        weights.add(new WeightEntry(1, "11/1/2026", 200f));
        weights.add(new WeightEntry(2, "11/2/2026", Float.NaN));
        weights.add(new WeightEntry(3, "11/3/2026",
                Float.POSITIVE_INFINITY));

        WeightGraphDataProcessor processor =
                new WeightGraphDataProcessor();

        List<WeightGraphDataProcessor.GraphPoint> points =
                processor.prepareGraphData(weights);

        assertEquals(1, points.size());
        assertEquals(200f, points.get(0).getWeight(), 0.001f);
    }
}