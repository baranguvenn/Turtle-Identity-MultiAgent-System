package com.turtleid.models;

public class TurtleContext {
    private boolean isPreProcessed = false;
    private String turtleId = "Bilinmiyor";
    private double confidenceScore = 0.0;

    public boolean isPreProcessed() { return isPreProcessed; }
    public void setPreProcessed(boolean preProcessed) { isPreProcessed = preProcessed; }
    public String getTurtleId() { return turtleId; }
    public void setTurtleId(String turtleId) { this.turtleId = turtleId; }
    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }
}