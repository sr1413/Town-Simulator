package edu.curtin.app.input;

import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import edu.curtin.app.simulation.SimulationContext;
import edu.curtin.app.state.OperationalSingleTrackState;
import edu.curtin.app.factory.SimulationEntityFactory; 
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Processes raw input messages from the simulation, validates them,
 * and triggers appropriate actions such as creating or updating towns and railways
 * within the SimulationContext using an SimulationEntityFactory.
 * It also logs various processing steps and warnings.
 */

public class MessageProcessor {

    private static final Logger LOGGER = Logger.getLogger(MessageProcessor.class.getName());

    private SimulationContext context;
    private SimulationEntityFactory entityFactory;

    public MessageProcessor(SimulationContext context, SimulationEntityFactory entityFactory) {
        if (context == null) {
            LOGGER.severe(() ->"Critical error: SimulationContext cannot be null for MessageProcessor initialization.");
            throw new IllegalArgumentException("SimulationContext cannot be null for MessageProcessor");
        }
         if (entityFactory == null) {
             LOGGER.severe(() ->"Critical error: SimulationEntityFactory cannot be null for MessageProcessor initialization.");
            throw new IllegalArgumentException("SimulationEntityFactory cannot be null");
        }
        this.context = context;
        this.entityFactory = entityFactory;
    }

    public void process(String message) {
        String[] parts = message.split(" ");
        if (parts.length != 3) {
            // Expecting exactly 3 parts: type, param1, param2
            LOGGER.warning(() ->"Invalid message format: \"" + message + "\" (Expected 3 parts, found " + parts.length + "). Message ignored.");
            return;
        }

        String messageType = parts[0];
        String param1 = parts[1];
        String param2 = parts[2];
        
         // To check for empty or missing parameters
        if (param1 == null || param1.trim().isEmpty()) {
            LOGGER.warning(() ->"First data parameter is empty or null in message: \"" + message + "\". Message ignored.");
            return;
        }
        if (param2 == null || param2.trim().isEmpty()) {
            LOGGER.warning(() ->"Second data parameter is empty or null in message: \"" + message + "\". Message ignored.");
            return;
        }

        int populationValue;

        LOGGER.fine(() ->"Processing message: " + message);

        switch (messageType) {
            case "town-founding":
            // To create a new town if it doesn't already exist
                String townNameToFound = param1;
                String initialPopulationStr = param2;
                try {
                    populationValue = Integer.parseInt(initialPopulationStr);
                    if (populationValue <= 0) {
                        LOGGER.warning(() ->"Population for founding must be positive. Received: " + populationValue + " for town " + townNameToFound + " in message: \"" + message + "\". Message ignored.");
                        return; 
                    }
                    if (this.context.townExists(townNameToFound)) { 
                        LOGGER.warning(() ->"Town " + townNameToFound + " already exists. Ignoring founding message: \"" + message + "\"");  
                    } else {
                        Town newTown = this.entityFactory.createTown(townNameToFound, populationValue);
                         this.context.addTown(newTown); 
                    }
                } catch (NumberFormatException e) { 
                    LOGGER.log(Level.WARNING, e, () ->"Invalid number format for population in founding message: \"" + message + "\"");
                } catch (IllegalArgumentException e) { 
                    LOGGER.log(Level.WARNING, e, () ->"Error processing town founding for '" + townNameToFound + "' from message: \"" + message + "\". Detail: " + e.getMessage());
                }
                break;

            case "town-population":

            // To update population for an existing town
                String townToUpdate = param1;
                String newPopulationStr = param2;
                try {
                    populationValue = Integer.parseInt(newPopulationStr);
                    if (populationValue <= 0) { 
                        LOGGER.warning(() ->"Population for update must be positive. Received: " + populationValue + " for town " + townToUpdate + " in message: \"" + message + "\". Message ignored.");
                        return; 
                    }
                    Town existingTown = this.context.getTown(townToUpdate);
                    if (existingTown != null) {
                        existingTown.setPopulation(populationValue);
                         LOGGER.info(() ->"Town " + townToUpdate + " population updated to " + populationValue + " from message: \"" + message + "\"");
                    } else { 
                        LOGGER.warning(() ->"Town " + townToUpdate + " not found for population update in message: \"" + message + "\"");
                    }
                } catch (NumberFormatException e) { 
                     LOGGER.log(Level.WARNING, e, () ->"Invalid number format for population in update message: \"" + message + "\"");
                }
                break;

            case "railway-construction":
            // To construct a new railway between two towns
                String townName1 = param1;
                String townName2 = param2;
                if (townName1.equals(townName2)) {
                    LOGGER.warning(() ->"Railway must connect two different towns. Received: " + townName1 + " and " + townName2 + " in message: \"" + message + "\". Message ignored.");
                     return;
                }
                Town t1 = this.context.getTown(townName1);
                Town t2 = this.context.getTown(townName2);
                
                // To make sure both towns exist
                if (t1 == null) {
                    LOGGER.warning(() ->"Town " + townName1 + " not found for railway construction in message: \"" + message + "\". Message ignored.");
                     return;
                }
                 if (t2 == null) {
                    LOGGER.warning(() ->"Town " + townName2 + " not found for railway construction in message: \"" + message + "\". Message ignored.");
                     return;
                }

                 // To check for existing railway
                if (this.context.railwayExistsBetween(t1, t2)) { 
                    LOGGER.warning(() -> "A railway connection between " + townName1 + " and " + townName2 + " already exists. Ignoring message: \"" + message + "\"");
                } else {
                    try {
                        Railway newRailway = this.entityFactory.createRailway(t1, t2);
                        this.context.addRailway(newRailway); 
                    } catch (IllegalArgumentException e) {
                        final String fTownName1 = townName1; 
                        final String fTownName2 = townName2; 
                        final String fMessage = message;     
                        LOGGER.log(Level.WARNING, e, () -> "Error processing railway construction between " + fTownName1 + " and " + fTownName2 + " from message: \"" + fMessage + "\". Detail: " + e.getMessage());
                    }
                }
                break;

            case "railway-duplication":
            // To duplicate an existing single-track railway to make it dual-track
                String dupTownName1 = param1;
                String dupTownName2 = param2;
                Town dupT1 = this.context.getTown(dupTownName1);
                Town dupT2 = this.context.getTown(dupTownName2);

                if (dupT1 == null || dupT2 == null) {
                    LOGGER.warning(() ->"One or both towns for railway duplication not found: " + dupTownName1 + ", " + dupTownName2 + " in message: \"" + message + "\". Message ignored.");
                    return;
                }

                Railway railwayToDuplicate = this.context.getRailwayBetween(dupT1, dupT2);


                 if (railwayToDuplicate == null) {
                    LOGGER.warning(() -> "No existing railway found between " + dupTownName1 + " and " + dupTownName2 + " for duplication. Message: \"" + message + "\"");
                } else {
                    final Railway finalRailwayToDuplicate = railwayToDuplicate; // For lambda logging
                    if (finalRailwayToDuplicate.getCurrentState() instanceof OperationalSingleTrackState) {
                        finalRailwayToDuplicate.startDuplication();
                        final String fMessage = message; 
                        LOGGER.info(() -> "Railway duplication process started for link " + finalRailwayToDuplicate.getId() + " from message: \"" + fMessage + "\"");
                    } else {
                        final String fMessage = message; 
                        LOGGER.warning(() -> "Railway " + finalRailwayToDuplicate.getId() +
                                       " is not an operational single track (current status: " +
                                       finalRailwayToDuplicate.getStatus() + "). Cannot duplicate. Message: \"" + fMessage + "\"");
                    }
                }
                break;

            default:
            // Unknown message type, log and ignore
                LOGGER.warning(() ->"Unknown message type: \"" + messageType + "\" in message: \"" + message + "\"");
                break;
        }
    }
}
