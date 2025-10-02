package edu.curtin.app.state;

import java.util.Map;
import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import java.util.logging.Logger;

/**
 * Represents the state of a Railway that is fully operational with dual tracks.
 * In this state, the railway allows transport of goods in both directions simultaneously,
 * each with a capacity of 100 units per day.
 */

public class OperationalDualTrackState implements RailwayState {
    
    private static final Logger LOGGER = Logger.getLogger(OperationalDualTrackState.class.getName());

    public OperationalDualTrackState() {
        
    }
    
    private String getRailwayId(Railway context) {
        if (context == null || context.getTown1() == null || context.getTown2() == null) {
            return "[Unknown Railway]";
        }
        return context.getTown1().getName() + "-" + context.getTown2().getName();
    }

    @Override
    public void dailyUpdate(Railway context) {
        
    }

    // Handles daily transport of goods in both directions
    public void attemptTransport(Railway railwayContext, Map<Railway, Integer> railwayUsageToday) {
        Town town1 = railwayContext.getTown1();
        Town town2 = railwayContext.getTown2();
        int capacityPerDirection = 100;

        // Avoid transport if either town is not initialized
        if (town1 == null || town2 == null) {
            LOGGER.warning(() ->"Attempting transport on dual-track railway " + getRailwayId(railwayContext) + " with null town(s). Aborting transport.");
            return;
        }

        // Direction 1: Town1 -> Town2
        int goodsInTown1 = town1.getGoodsStockpile();
        int amountToTransportFromTown1 = Math.min(goodsInTown1, capacityPerDirection);

        if (amountToTransportFromTown1 > 0) {
            town1.consumeGoodsFromStockpile(amountToTransportFromTown1);
            town1.addGoodsTransported(amountToTransportFromTown1);
            LOGGER.info(() ->"Railway " + getRailwayId(railwayContext) + " (Dual Track): Transported " + amountToTransportFromTown1 + 
                        " goods from " + town1.getName() + " to " + town2.getName());
        }

        // Direction 2: Town2 -> Town1 (independent of the first direction)
        int goodsInTown2 = town2.getGoodsStockpile();
        int amountToTransportFromTown2 = Math.min(goodsInTown2, capacityPerDirection);

        if (amountToTransportFromTown2 > 0) {
            town2.consumeGoodsFromStockpile(amountToTransportFromTown2);
            town2.addGoodsTransported(amountToTransportFromTown2);
            LOGGER.info(() ->"Railway " + getRailwayId(railwayContext) + " (Dual Track): Transported " + amountToTransportFromTown2 + 
                        " goods from " + town2.getName() + " to " + town1.getName());
        }
    }
    
    @Override
    public String getStatusDescription() {
        return "Operational (Dual Track)";
    }

    @Override
    public boolean isOperational() {
        return true;
    }

    @Override
    public int getTracks() {
        return 2;
    }

    @Override
public String getDotEdgeAttributes() {
    return "[color=\"black:black\"]"; // DOT file styling for bidirectional connection
}
}