package edu.curtin.app.state;

import edu.curtin.app.model.Railway; 


/**
 * Defines the interface for the state of a Railway in the simulation,
 * as part of the State design pattern.
 */

public interface RailwayState {
    void dailyUpdate(Railway context);
    String getStatusDescription();
    boolean isOperational();
    int getTracks(); // e.g., 0 for non-operational, 1 for single, 2 for dual
    String getDotEdgeAttributes();
}