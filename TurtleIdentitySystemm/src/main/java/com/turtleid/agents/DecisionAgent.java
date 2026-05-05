package com.turtleid.agents;
import com.turtleid.models.TurtleContext;

public class DecisionAgent implements ITurtleAgent {
    @Override
    public void process(TurtleContext context) {
        System.out.println("DecisionAgent: Sonuçlar değerlendiriliyor...");
        if (context.getConfidenceScore() >= 0.60) {
            System.out.println("KARAR: Sistem başarılı! Tespit edilen birey: " + context.getTurtleId());
        } else {
            System.out.println("KARAR: Doğruluk oranı %60'ın altında. Resim kalitesiz.");
        }
    }
}