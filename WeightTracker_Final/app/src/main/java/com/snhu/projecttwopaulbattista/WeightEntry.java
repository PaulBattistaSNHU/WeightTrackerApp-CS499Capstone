package com.snhu.projecttwopaulbattista;


public class WeightEntry {

    private int id;
    private String date;
    private float weight;

    //weight entry object constructor
    public WeightEntry(int id, String date, float weight){
        this.id = id;
        this.date = date;
        this.weight = weight;
    }

    //accessors
    public int getId(){
        return id;
    }
    public String getDate(){
        return date;
    }
    public float getWeight(){
        return weight;
    }

}
