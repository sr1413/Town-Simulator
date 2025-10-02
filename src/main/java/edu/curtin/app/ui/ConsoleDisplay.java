package edu.curtin.app.ui;

import edu.curtin.app.model.Town;
import edu.curtin.app.simulation.SimulationContext;
import edu.curtin.app.state.UpgradingToDualTrackState;
import java.util.Comparator;
import java.util.List;

/**
 * This class is responsible for formatting and printing the standard daily output
 * as required by the simulation, including day headers, received messages,
 * and the summary table of town statuses.
 */

public class ConsoleDisplay {

    public void displaySimulationStartMessage() {
        System.out.println("Starting simulation. Press Enter to stop.");
    }

    public void displayDailyHeader(int day) {
        System.out.println("---");
        System.out.println("Day " + day + ":");
        System.out.println(); 
    }

    public void displayMessages(List<String> messages) {
        if (!messages.isEmpty()) {
            for (String msg : messages) {
                System.out.println(msg);
            }
        }
        System.out.println(); 
    }

    public void displaySummaryTable(SimulationContext context) {
        if (!context.getAllTowns().isEmpty()) {
            context.getAllTowns().stream()
                 .sorted(Comparator.comparing(Town::getName))
                 .forEach(town -> {
                     long completedSingleTracks = context.getAllRailways().stream()
                         .filter(r -> r.involvesTown(town) && r.isOperational() &&
                                      (r.getTrackCount() == 1 ||
                                       (r.getCurrentState() instanceof UpgradingToDualTrackState)))
                         .count();
                     long completedDualTracks = context.getAllRailways().stream()
                         .filter(r -> r.involvesTown(town) && r.isOperational() && r.getTrackCount() == 2)
                         .count();

                     System.out.printf("%s p:%d rs:%d rd:%d gs:%d gt:%d%n",
                         town.getName(),
                         town.getPopulation(),
                         completedSingleTracks,
                         completedDualTracks,
                         town.getGoodsStockpile(),
                         town.getGoodsTransportedToday()
                     );
                 });
        }
        System.out.println(); 
    }

    public void displaySimulationEndMessage(int totalDaysRun) {
        System.out.println("---");
        System.out.println("Simulation ended by user input after " + totalDaysRun + " days.");
    }
}