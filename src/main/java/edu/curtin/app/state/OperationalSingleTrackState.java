package edu.curtin.app.state;

import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Represents the state of a Railway that is operational with a single track.
 * In this state, the railway allows transport of up to 100 units of goods in one direction
 * per day. The direction of flow reverses each simulated day. This state is also used
 * as the functional basis for a railway undergoing upgrade to dual track via the
 * UpgradingToDualTrackState.
 */

public class OperationalSingleTrackState implements RailwayState {
    
    private static final Logger LOGGER = Logger.getLogger(OperationalSingleTrackState.class.getName());

    private boolean flowsFromTown1ToTown2; // Tracks current direction of flow

    public OperationalSingleTrackState(boolean initialFlowsFromTown1ToTown2) {
        this.flowsFromTown1ToTown2 = initialFlowsFromTown1ToTown2;
        
    }
    
    private String getRailwayId(Railway context) {
        if (context == null || context.getTown1() == null || context.getTown2() == null) {
            return "[Unknown Railway]";
        }
        return context.getTown1().getName() + "-" + context.getTown2().getName();
    }

    public boolean getCurrentDirectionFlowsFromTown1ToTown2() {
        return this.flowsFromTown1ToTown2;
    }
    
    @Override
    public void dailyUpdate(Railway context) {
        // Flip the direction every day
        this.flowsFromTown1ToTown2 = !this.flowsFromTown1ToTown2;

        Town source = flowsFromTown1ToTown2 ? context.getTown1() : context.getTown2();
        Town dest = flowsFromTown1ToTown2 ? context.getTown2() : context.getTown1();

        if (source != null && dest != null) { // Guard against null towns from context
            LOGGER.fine(() ->"Railway " + getRailwayId(context) + " (Single Track) direction reversed to: " +
                        source.getName() + " -> " + dest.getName());
        } else {
            LOGGER.warning(() ->"Railway " + getRailwayId(context) + " (Single Track) direction reversed, but town information is incomplete.");
        }
    }

     // Handles one-way transport for the current day
    public void attemptTransport(Railway railwayContext, Map<Railway, Integer> railwayUsageToday) {
        Town sourceTown;
        Town destinationTown;

        // Determine direction of flow
        if (flowsFromTown1ToTown2) {
            sourceTown = railwayContext.getTown1();
            destinationTown = railwayContext.getTown2();
        } else {
            sourceTown = railwayContext.getTown2();
            destinationTown = railwayContext.getTown1();
        }
        
        // Guard clause for null towns
        if (sourceTown == null || destinationTown == null) {
            LOGGER.warning(() ->"Attempting transport on railway " + getRailwayId(railwayContext) + " with null town(s). Aborting transport for this direction.");
            return;
        }

        int railwayCapacity = 100;  // Daily capacity limit
        int alreadyUsedOnThisRailway = railwayUsageToday.getOrDefault(railwayContext, 0);
        int capacityAvailableOnRailway = railwayCapacity - alreadyUsedOnThisRailway;

        if (capacityAvailableOnRailway > 0) {
            int goodsInSourceStockpile = sourceTown.getGoodsStockpile();
            int amountToTransport = Math.min(goodsInSourceStockpile, capacityAvailableOnRailway);

            if (amountToTransport > 0) {
                sourceTown.consumeGoodsFromStockpile(amountToTransport); // Remove from source
                sourceTown.addGoodsTransported(amountToTransport); // Track usage
                railwayUsageToday.put(railwayContext, alreadyUsedOnThisRailway + amountToTransport);  // Update usage
                LOGGER.info(() ->"Railway " + getRailwayId(railwayContext) + " (Single Track): Transported " + amountToTransport + 
                            " goods from " + sourceTown.getName() + " to " + destinationTown.getName());
            }
        }
    }

    @Override
    public String getStatusDescription() {
        return "Operational (Single Track)";
    }

    @Override
    public boolean isOperational() {
        return true;
    }

    @Override
    public int getTracks() {
        return 1;
    }

    @Override
public String getDotEdgeAttributes() {
    return ""; 
}
}