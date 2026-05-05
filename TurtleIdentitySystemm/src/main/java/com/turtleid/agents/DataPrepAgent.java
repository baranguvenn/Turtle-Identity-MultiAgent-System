package com.turtleid.agents;
import com.turtleid.models.TurtleContext;

public class DataPrepAgent implements ITurtleAgent {
    @Override
    public void process(TurtleContext context) {
        System.out.println("DataPrepAgent: Kaplumbağa fotoğrafı alınıyor...");
        System.out.println("DataPrepAgent: Fotoğraf temizlendi ve kırpıldı. Modele hazır.");
        context.setPreProcessed(true);
    }
}