package edu.curtin.app.factory;
import edu.curtin.app.model.Town;
import edu.curtin.app.model.Railway;
import java.util.logging.Logger;

/**
 * Factory class responsible for creating instances of simulation entities,
 * specifically Town and  Railway objects. It centralizes
 * the instantiation logic for these core model components.
 */

public class SimulationEntityFactory {

   
    private static final Logger LOGGER = Logger.getLogger(SimulationEntityFactory.class.getName());

    public Town createTown(String name, int initialPopulation) {
        
        try {
            Town newTown = new Town(name, initialPopulation);
            // Logging successful creation 
            LOGGER.info(() ->"Factory created Town: " + name + " with population " + initialPopulation);
            return newTown;
        } catch (IllegalArgumentException e) {

            // Logging the failure if the Town constructor throws an IllegalArgumentException
            LOGGER.warning(() ->"Factory failed to create Town '" + name + "': " + e.getMessage());
            throw e; // Re-throw the exception so the caller (MessageProcessor) knows it failed
        }
        
    }

    public Railway createRailway(Town town1, Town town2) {

        String t1Name = (town1 != null) ? town1.getName() : "null";
        String t2Name = (town2 != null) ? town2.getName() : "null";
        try {
            Railway newRailway = new Railway(town1, town2);
            // Logging successful creation 
            LOGGER.info(() ->"Factory created Railway between: " + t1Name + " and " + t2Name);
            return newRailway;
        } catch (IllegalArgumentException e) {
            // Logging the failure if the Railway constructor throws an IllegalArgumentException
            LOGGER.warning(() ->"Factory failed to create Railway between '" + t1Name + "' and '" + t2Name + "': " + e.getMessage());
            throw e; 
        }
        
    }
}