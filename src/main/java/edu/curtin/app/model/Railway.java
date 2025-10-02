package edu.curtin.app.model;

import edu.curtin.app.observer.Observer;
import edu.curtin.app.state.OperationalSingleTrackState;
import java.util.Map;
import java.util.Objects;
import edu.curtin.app.generic.Identifiable;
import edu.curtin.app.state.RailwayState;
import edu.curtin.app.state.UnderConstructionState;
import edu.curtin.app.state.UpgradingToDualTrackState;
import edu.curtin.app.state.OperationalDualTrackState;
import java.util.logging.Logger;

/**
 * Represents a railway line connecting two Town objects in the simulation.
 * A Railway manages its operational status (e.g., under construction, single track,
 * dual track) through the State pattern RailwayState. It also acts as an
 * Observer to respond to daily ticks for updates and implements
 * Identifiable to provide a unique ID based on the towns it connects.
 * This class is responsible for its lifecycle, delegating daily updates and
 * transport capabilities to its current state, and providing information for
 * display and DOT file generation.
 */

public class Railway implements Observer, Identifiable {
    
    private static final Logger LOGGER = Logger.getLogger(Railway.class.getName());

    private Town town1;
    private Town town2;
    private RailwayState currentState;

    public Railway(Town town1, Town town2) {
        if (town1 == null || town2 == null) {
            // This exception is caught and logged by MessageProcessor via the factory
            throw new IllegalArgumentException("Towns connected by a railway cannot be null.");
        }
        if (town1.getName().equals(town2.getName())) {
            // This exception is caught and logged by MessageProcessor via the factory
            throw new IllegalArgumentException("A railway must connect two different towns.");
        }
        
        // Consistent ordering for identification and equals/hashCode
        if (town1.getName().compareTo(town2.getName()) < 0) {
            this.town1 = town1;
            this.town2 = town2;
        } else {
            this.town1 = town2;
            this.town2 = town1;
        }
        // The factory logs the creation. The initial state is set here.
        this.currentState = new UnderConstructionState();

    }

    // Helper for consistent logging identifier
    private String getIdentifierString() {
        return town1.getName() + "-" + town2.getName();
    }

    @Override
    public String getId() {
        // Generates a canonical ID like "TownA--TownB"
        return getTown1().getName() + "--" + getTown2().getName();
    }

     // Called every simulation day by the observer mechanism
    @Override
    public void dailyTick() {
        
        this.dailyUpdate();
    }

    public Town getTown1() {
        return town1;
    }

    public Town getTown2() {
        return town2;
    }

    // Change the current state, logging the transition
    public void setState(RailwayState newState) {
        if (this.currentState != null && newState != null && 
            !this.currentState.getClass().equals(newState.getClass())) {
            LOGGER.info(() ->"Railway " + getIdentifierString() + " changing state from " + 
                        this.currentState.getClass().getSimpleName() + " (" + this.currentState.getStatusDescription() + ")" +
                        " to " + newState.getClass().getSimpleName() + " (" + newState.getStatusDescription() + ")");
        } else if (this.currentState == null && newState != null) {
            LOGGER.info(() ->"Railway " + getIdentifierString() + " initial state set to " + 
                        newState.getClass().getSimpleName() + " (" + newState.getStatusDescription() + ")");
        }
        this.currentState = newState;
    }

    // Delegate daily updates to current state logic
    public void dailyUpdate() {
        if (this.currentState != null) {
            
            this.currentState.dailyUpdate(this);
        } else {
            LOGGER.warning(() ->"Railway " + getIdentifierString() + " attempting daily update with null current state.");
        }
    }

     // Initiate track duplication if in single-track operational state
    public void startDuplication() {
        if (this.currentState instanceof OperationalSingleTrackState) {
            OperationalSingleTrackState currentOpState = (OperationalSingleTrackState) this.currentState;
            // The setState method will log the actual transition
            this.setState(new UpgradingToDualTrackState(currentOpState.getCurrentDirectionFlowsFromTown1ToTown2()));
            LOGGER.info(() ->"Railway " + getIdentifierString() + " duplication process initiated.");
        } else {
            
            String errorMessage = "Railway between " + getIdentifierString() + 
                                  " is not an operational single track (current status: "+ getStatus() +
                                  "). Cannot start duplication.";
            LOGGER.warning(() ->errorMessage);
        }
    }

    // Perform transport logic for today, depending on current state
    public void performDailyTransport(Map<Railway, Integer> railwayUsageToday) {
        
        if (currentState instanceof OperationalSingleTrackState) {
            ((OperationalSingleTrackState) currentState).attemptTransport(this, railwayUsageToday);
        } else if (currentState instanceof UpgradingToDualTrackState) {
            ((UpgradingToDualTrackState) currentState).attemptTransport(this, railwayUsageToday);
        } else if (currentState instanceof OperationalDualTrackState) {
            ((OperationalDualTrackState) currentState).attemptTransport(this, railwayUsageToday);
        }
    }
    
    public String getStatus() {
        return (this.currentState != null) ? this.currentState.getStatusDescription() : "Unknown (null state)";
    }

    public boolean isOperational() {
        return (this.currentState != null) && this.currentState.isOperational();
    }

    public int getTrackCount() {
        return (this.currentState != null) ? this.currentState.getTracks() : 0;
    }

    public RailwayState getCurrentState() {
        return this.currentState;
    }

    // Checks if this railway connects the two specified towns
    public boolean connects(Town t1, Town t2) {
        if (t1 == null || t2 == null){ return false;}
        return (this.town1.getName().equals(t1.getName()) && this.town2.getName().equals(t2.getName())) ||
               (this.town1.getName().equals(t2.getName()) && this.town2.getName().equals(t1.getName()));
    }

    // Checks if this railway is associated with a given town
    public boolean involvesTown(Town town) {
    if (town == null) {return false;}
        return this.town1.getName().equals(town.getName()) || this.town2.getName().equals(town.getName());
    }

    // DOT file line for this railway (used in GraphViz graph output)
     public String getDotEdgeRepresentation() {
        String attributes = "";
        if (currentState != null) {
            attributes = currentState.getDotEdgeAttributes();
        }
        // To Ensure town names do not contain characters that would break DOT format.
        return String.format("    %s -- %s %s", 
                             getTown1().getName(), 
                             getTown2().getName(), 
                             attributes).trim(); // trim to remove trailing space if attributes is empty
    }

    @Override
    public String toString() {
        // Using getIdentifierString for consistency
        return "Railway{" + getIdentifierString() + ", status='" + getStatus() + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}
        if (o == null || getClass() != o.getClass()){ return false;}
        Railway railway = (Railway) o;
        return Objects.equals(town1.getName(), railway.town1.getName()) &&
               Objects.equals(town2.getName(), railway.town2.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(town1.getName(), town2.getName());
    }


}