package edu.curtin.app.simulation;

import edu.curtin.app.model.Railway;
import edu.curtin.app.input.MessageProcessor; 
import edu.curtin.app.ui.ConsoleDisplay;
import edu.curtin.oose2025s1.assignment2.TownsInput;
import edu.curtin.app.ui.DotFileGenerator;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages the main simulation loop and coordinates daily activities.
 * It manages the flow of the simulation, including fetching input messages,
 * processing them, advancing the simulation day, triggering goods transport,
 * generating display outputs, and handling overall simulation lifecycle events.
 */

public class SimulationEngine {
    
    private static final Logger LOGGER = Logger.getLogger(SimulationEngine.class.getName());

    private SimulationContext context;
    private MessageProcessor messageProcessor;
    private ConsoleDisplay display;
    private TownsInput townsInput;
    private DotFileGenerator dotGenerator;

    public SimulationEngine(SimulationContext context, 
                            MessageProcessor messageProcessor, 
                            ConsoleDisplay display) {
        this.context = context;
        this.messageProcessor = messageProcessor;
        this.display = display;
        this.townsInput = new TownsInput();    // Handles external message input
        LOGGER.info(() ->"SimulationEngine initialized."); 
        this.dotGenerator = new DotFileGenerator(); // Generates .dot graph output
    }

    public void runSimulation() {
        LOGGER.info(() ->"Simulation run initiated.");
        display.displaySimulationStartMessage();

        int day = 1;
        List<String> todaysMessages = new ArrayList<>();
        boolean loopCleanlyExited = false; // Track whether simulation exited normally

        try {
             // Keep running until the user presses Enter 
            while (System.in.available() == 0) {
                final int currentDayForLogging = day;

                LOGGER.fine(() -> "--- Starting Day " + currentDayForLogging + " ---"); 
                display.displayDailyHeader(day); // Show daily banner in console

                todaysMessages.clear();
                String currentMessage;

                // Fetch all messages for the day
                while ((currentMessage = townsInput.nextMessage()) != null) {
                    todaysMessages.add(currentMessage);
                }
                final int numMessages = todaysMessages.size();
                LOGGER.fine(() ->"Day " + currentDayForLogging + ": Fetched " + numMessages + " messages.");
                display.displayMessages(todaysMessages); // Show today's raw messages
                
                // Process each message using the appropriate logic
                for (String msg : todaysMessages) {
                    messageProcessor.process(msg);
                }
                
                LOGGER.fine(() -> "Day " + currentDayForLogging + ": Messages processed. Advancing day tick.");
                context.getDayTicker().advanceOneDay(); // Notify all daily observers

                LOGGER.fine(() ->"Day " + currentDayForLogging + ": Performing goods transportation phase.");
                // Run goods transport simulation for the day
                Map<Railway, Integer> railwayUsageToday = new HashMap<>();
                for (Railway railway : context.getAllRailways()) {
                    railway.performDailyTransport(railwayUsageToday);
                }
                LOGGER.fine(() ->"Day " + currentDayForLogging + ": Goods transportation phase complete.");

                display.displaySummaryTable(context); // Show state of simulation at end of day

                dotGenerator.generateAndWriteDotFileIfNeeded(context, "simoutput.dot"); // Write DOT output
                
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    
                    LOGGER.log(Level.SEVERE, e, () ->"Simulation thread interrupted during sleep on Day " + currentDayForLogging);
                    Thread.currentThread().interrupt(); 
                    throw new AssertionError("Simulation thread interrupted during sleep", e);
                }
                day++;
            }
            loopCleanlyExited = true; // Mark that loop exited due to user input
        } catch (IOException e) {
             final int errorDay = day;
            
            LOGGER.log(Level.SEVERE, e, () -> "IOException during simulation loop (e.g., System.in.available()) on Day " + errorDay);
        } 
       
        finally {
            final String capturedReason = loopCleanlyExited ? "user input" : "an error";
            final int finalDaysProcessed = day - 1; 
            LOGGER.info(() ->"Simulation run finished due to " + capturedReason + ". Total full days processed: " + finalDaysProcessed);
            display.displaySimulationEndMessage(finalDaysProcessed); 
            cleanupConsoleInputBuffer();
        }
    }

     // Clears any leftover keystrokes from the console to keep System.in clean
    private void cleanupConsoleInputBuffer() {
        try {
            if (System.in.available() > 0) { 
                int bytesAvailable = System.in.available(); 
                System.in.read(new byte[bytesAvailable]);
                LOGGER.fine(() ->"Cleaned up " + bytesAvailable + " bytes from console input buffer.");
            }
        } catch (IOException e) {
            
            LOGGER.log(Level.WARNING, e, () ->"Minor error during console input buffer cleanup");
        }
    }
}