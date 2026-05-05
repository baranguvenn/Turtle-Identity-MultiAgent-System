package com.turtleid.orchestrator;
import com.turtleid.agents.*;
import com.turtleid.models.TurtleContext;
import java.util.ArrayList;
import java.util.List;

public class AgentCoordinator {
    private List<ITurtleAgent> agents;

    public AgentCoordinator() {
        this.agents = new ArrayList<>();
        agents.add(new DataPrepAgent());
        agents.add(new VisionAgent());
        agents.add(new DecisionAgent());
    }

    public void startProcess(TurtleContext context) {
        System.out.println("--- KAPLUMBAĞA KİMLİK TESPİT SİSTEMİ BAŞLIYOR ---");
        for (ITurtleAgent agent : agents) {
            agent.process(context);
        }
        System.out.println("--- SİSTEM GÖREVİNİ TAMAMLADI ---");
    }
}