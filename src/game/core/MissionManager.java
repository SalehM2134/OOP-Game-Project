package game.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages all missions in the game.
 */
public class MissionManager {
    private List<Mission> missions;
    private int currentMissionIndex;

    public MissionManager() {
        this.missions = new ArrayList<>();
        this.currentMissionIndex = 0;
        initializeMissions();
    }

    private void initializeMissions() {
        // Mission 1: Box and Key (NPC 1 - Red)
        missions.add(new Mission(
                1,
                "Professor Lock",
                "The Locked Box",
                "My key is locked inside this box… but I forgot how to open it.\n" +
                        "Can you write code to safely access the key using a getter method?",
                "Use box.getKey() to retrieve the key",
                "getKey",
                "Key retrieved!"
        ));

        // Mission 2: Generator Power (NPC 2 - Green)
        missions.add(new Mission(
                2,
                "Engineer Spark",
                "Power Up the Generator",
                "I fixed the generator, but I need you to set its power level.\n" +
                        "Use the proper setter method — don't touch the variable directly!",
                "Use generator.setPower(100) to set the power level",
                "setPower",
                "Power set to: 100"
        ));

        // Mission 3: Guard and Gate (NPC 3 - Yellow)
        missions.add(new Mission(
                3,
                "Captain Guard",
                "Open the Gate",
                "Only a Guard can unlock that gate.\n" +
                        "Create a Guard object and make him open it.",
                "Create a new Guard() and call openGate()",
                "openGate",
                "Gate opened!"
        ));

        // Mission 4: Machine Interface (NPC 4 - Blue)
        missions.add(new Mission(
                4,
                "Dr. Machine",
                "Start the Machine",
                "I use different machines but they all start the same way.\n" +
                        "Use the universal command defined in the interface.",
                "Call machine.start() from the Startable interface",
                "start",
                "Machine started!"
        ));
    }

    public Mission getCurrentMission() {
        if (currentMissionIndex < missions.size()) {
            return missions.get(currentMissionIndex);
        }
        return null;
    }

    public Mission getMission(int index) {
        if (index >= 0 && index < missions.size()) {
            return missions.get(index);
        }
        return null;
    }

    public void completeCurrentMission() {
        Mission current = getCurrentMission();
        if (current != null) {
            current.setCompleted(true);
            currentMissionIndex++;
        }
    }

    public boolean allMissionsCompleted() {
        return currentMissionIndex >= missions.size();
    }

    public int getCurrentMissionIndex() {
        return currentMissionIndex;
    }

    public int getTotalMissions() {
        return missions.size();
    }

    public List<Mission> getAllMissions() {
        return new ArrayList<>(missions);
    }
}