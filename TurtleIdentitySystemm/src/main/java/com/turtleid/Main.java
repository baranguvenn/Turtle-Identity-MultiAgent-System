package com.turtleid;
import com.turtleid.models.TurtleContext;
import com.turtleid.orchestrator.AgentCoordinator;

public class Main {
    public static void main(String[] args) {
        System.out.println("Sistem Başlatılıyor...");
        AgentCoordinator coordinator = new AgentCoordinator();
        TurtleContext context = new TurtleContext();
        coordinator.startProcess(context);
    }
}