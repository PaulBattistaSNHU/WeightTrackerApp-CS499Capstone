package com.snhu.projecttwopaulbattista;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeightGraphDataProcessor {

    //represent one point on the graph
    public static class GraphPoint{

        private final Date date;
        private final float weight;

        public GraphPoint(Date date, float weight){
            this.date = date;
            this.weight = weight;
        }

        public Date getDate(){
            return date;
        }

        public float getWeight(){
            return weight;
        }
    }

    //convert the weight records into graph points chronologically
    public List<GraphPoint> prepareGraphData( List<WeightEntry> weightEntries) {

        List<GraphPoint> graphPoints = new ArrayList<>();
        if (weightEntries == null) {
            return graphPoints;
        }
        //set the date format to manage the strings
        SimpleDateFormat dateFormat = new SimpleDateFormat("M/d/yyyy", Locale.US);
        //prevent invalid dates
        dateFormat.setLenient(false);

        for (WeightEntry entry : weightEntries){

            //skip missing or invalid measurements
            if (entry == null || !Float.isFinite(entry.getWeight()) || entry.getWeight() <= 0){
                continue;
            }

            try{
                Date date = dateFormat.parse(entry.getDate());

                if (date != null){
                    graphPoints.add(new GraphPoint(date, entry.getWeight()));
                }
            }
            catch (ParseException e){
                //skips records with invalid dates
            }
        }

        graphPoints.sort(Comparator.comparing(GraphPoint::getDate));
        return graphPoints;
    }

}
