package edu.curtin.app.state;

import edu.curtin.app.model.Railway;
import java.util.logging.Logger;

/**
 * Represents the state of a Railway that is currently under initial construction.
 * In this state, the railway is not operational. It maintains a countdown of construction
 * days, and once completed, transitions the railway to an OperationalSingleTrackState.
 */

public class UnderConstructionState implements RailwayState {
    
    private static final Logger LOGGER = Logger.getLogger(UnderConstructionState.class.getName());

    private static final int CONSTRUCTION_TIME_DAYS = 5;  // Total construction time
    private int daysRemaining; // Days left until completion

    public UnderConstructionState() {
        this.daysRemaining = CONSTRUCTION_TIME_DAYS; // Initialize countdown
        
    }

    private String getRailwayId(Railway context) {
        if (context == null || context.getTown1() == null || context.getTown2() == null) {
            return "[Unknown Railway]";
        }
        return context.getTown1().getName() + "-" + context.getTown2().getName();
    }

    @Override
    public void dailyUpdate(Railway context) {
        this.daysRemaining--; // Decrease remaining construction days

        if (this.daysRemaining <= 0) {
            // Log completion and transition to operational state
            LOGGER.info(() ->"Construction complete for railway " + getRailwayId(context) +
                        ". Transitioning to OperationalSingleTrackState.");

             // Decide initial direction based on alphabetical order of town names
            boolean initialFlowsFromTown1ToTown2 = true; 
            if (context.getTown1() != null && context.getTown2() != null) {
                 initialFlowsFromTown1ToTown2 = context.getTown1().getName().compareTo(context.getTown2().getName()) < 0;
            }
            // Switch to operational state
            context.setState(new OperationalSingleTrackState(initialFlowsFromTown1ToTown2));
        } else {
            // Log remaining days for detailed tracing
            LOGGER.fine(() ->"Railway " + getRailwayId(context) + " construction: " + daysRemaining + " days remaining.");
        }
    }

    @Override
    public String getStatusDescription() {
        return "Under Construction (" + Math.max(0, daysRemaining) + " days left)";
    }

    @Override
    public boolean isOperational() {
        return false;
    }

    @Override
    public int getTracks() {
        return 0;
    }

    @Override
public String getDotEdgeAttributes() {
    return "[style=\"dashed\"]";
}
}