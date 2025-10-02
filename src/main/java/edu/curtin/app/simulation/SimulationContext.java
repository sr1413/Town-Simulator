package edu.curtin.app.simulation;

import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import edu.curtin.app.observer.DayTicker;
import edu.curtin.app.util.Registry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

/**
 * Holds the complete state of the simulation, including all towns, railways,
 * and the DayTicker that manages daily updates. It uses generic Registry
 * objects to store and manage Town and Railway} entities.
 * This class provides methods for adding and retrieving these entities, as well
 * as checking for their existence.
 */

public class SimulationContext {
    
    private static final Logger LOGGER = Logger.getLogger(SimulationContext.class.getName());

    private Registry<Town> townRegistry = new Registry<>(); // Manages registered towns
    private Registry<Railway> railwayRegistry = new Registry<>();  // Manages registered railways
    private DayTicker dayTicker = new DayTicker(); // Notifies observers (towns/railways) daily

    public SimulationContext() {
        LOGGER.info(() ->"SimulationContext initialized.");
    }

    public DayTicker getDayTicker() {
        return dayTicker;
    }

    public void addTown(Town town) {
        if (town == null) {
            LOGGER.warning(() ->"Attempted to add a null Town to SimulationContext.");
            return;
        }

        // Registry's register method handles duplicate ID check and logging
        townRegistry.register(town); 

        //If registration was successful (not a duplicate or null ID that Registry skipped)
        // and town is now in registry, then add as observer.
        if (townRegistry.exists(town.getId())) {
            dayTicker.addObserver(town);
            LOGGER.info(() -> "Town '" + town.getName() + "' present in context and registered as observer.");
        }
    }

    public Town getTown(String name) {
        
        return townRegistry.get(name);
    }

    public boolean townExists(String name) {
        return townRegistry.exists(name);
    }
    public Collection<Town> getAllTowns() {
        return townRegistry.getAll();
    }

    public void addRailway(Railway railway) {
        if (railway == null) {
            LOGGER.warning(() ->"Attempted to add a null Railway to SimulationContext.");
            return;
        }
        // Registry's register method handles duplicate ID check and logging
        railwayRegistry.register(railway);
        if (railwayRegistry.exists(railway.getId())) {
            dayTicker.addObserver(railway);
            LOGGER.info(() -> "Railway " + railway.getId() + " present in context and registered as observer.");
        }
    }
    
    
    public List<Railway> getAllRailways() {
        return new ArrayList<>(railwayRegistry.getAll());
    }

    // Helper method to check if a railway exists between two towns by constructing its canonical ID
    public boolean railwayExistsBetween(Town t1, Town t2) {
        if (t1 == null || t2 == null) {return false;}
        String id;
        // Ensure canonical ID generation matches Railway.getId()
        if (t1.getName().compareTo(t2.getName()) < 0) {
            id = t1.getName() + "--" + t2.getName();
        } else {
            id = t2.getName() + "--" + t1.getName();
        }
        return railwayRegistry.exists(id);
    }

      // Needed to fetch a specific railway by its constituent towns
    public Railway getRailwayBetween(Town t1, Town t2) {
        if (t1 == null || t2 == null) {return null;}
        String id;
        if (t1.getName().compareTo(t2.getName()) < 0) {
            id = t1.getName() + "--" + t2.getName();
        } else {
            id = t2.getName() + "--" + t1.getName();
        }
        return railwayRegistry.get(id);
    }

}