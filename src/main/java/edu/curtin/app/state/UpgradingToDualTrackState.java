package edu.curtin.app.state;

import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Represents the state of a Railway that is currently being upgraded to a dual track.
 * During this state, the railway continues to function as an operational single-track line,
 * with its direction reversing daily and allowing transport of 100 goods in one direction.
 * It maintains a countdown for the upgrade process, and upon completion, transitions
 * the railway to an OperationalDualTrackState.
 */

public class UpgradingToDualTrackState implements RailwayState {
    
    private static final Logger LOGGER = Logger.getLogger(UpgradingToDualTrackState.class.getName());

    private static final int UPGRADE_TIME_DAYS = 5; // Duration of the upgrade
    private int upgradeDaysRemaining;               // Countdown to completion
    private boolean flowsFromTown1ToTown2;          // Direction of transport flow

    public UpgradingToDualTrackState(boolean currentFlowsFromTown1ToTown2) {
        this.upgradeDaysRemaining = UPGRADE_TIME_DAYS;
        this.flowsFromTown1ToTown2 = currentFlowsFromTown1ToTown2;
        
    }
    
    private String getRailwayId(Railway context) {
        if (context == null || context.getTown1() == null || context.getTown2() == null) {
            return "[Unknown Railway]";
        }
        return context.getTown1().getName() + "-" + context.getTown2().getName();
    }

    @Override
    public void dailyUpdate(Railway context) {
         // Reverse flow direction each day
        this.flowsFromTown1ToTown2 = !this.flowsFromTown1ToTown2;

        Town source = flowsFromTown1ToTown2 ? context.getTown1() : context.getTown2();
        Town dest = flowsFromTown1ToTown2 ? context.getTown2() : context.getTown1();
        if(source != null && dest != null) {
             LOGGER.fine(() ->"Railway " + getRailwayId(context) + " (Upgrading - Single Track Mode) direction reversed to: " +
                        source.getName() + " -> " + dest.getName());
        } else {
            LOGGER.warning(() ->"Railway " + getRailwayId(context) + " (Upgrading - Single Track Mode) direction reversed, but town information is incomplete.");
        }


        this.upgradeDaysRemaining--;

        if (this.upgradeDaysRemaining <= 0) {
            LOGGER.info(() ->"Upgrade to dual track complete for railway " + getRailwayId(context) +
                        ". Transitioning to OperationalDualTrackState.");
            // Upgrade complete, transition to dual track
            context.setState(new OperationalDualTrackState());
        } else {
            //Log remaining upgrade days
            LOGGER.fine(() ->"Railway " + getRailwayId(context) + " upgrade: " + upgradeDaysRemaining + " days remaining.");
        }
    }

    public void attemptTransport(Railway railwayContext, Map<Railway, Integer> railwayUsageToday) {
        Town sourceTown = flowsFromTown1ToTown2 ? railwayContext.getTown1() : railwayContext.getTown2();
        Town destinationTown = flowsFromTown1ToTown2 ? railwayContext.getTown2() : railwayContext.getTown1();

        if (sourceTown == null || destinationTown == null) {
            LOGGER.warning(() ->"Attempting transport on upgrading railway " + getRailwayId(railwayContext) + " with null town(s). Aborting transport for this direction.");
            return;
        }

        int railwayCapacity = 100; // Max goods per day in one direction
        int alreadyUsedOnThisRailway = railwayUsageToday.getOrDefault(railwayContext, 0);
        int capacityAvailableOnRailway = railwayCapacity - alreadyUsedOnThisRailway;

        if (capacityAvailableOnRailway > 0) {
            int goodsInSourceStockpile = sourceTown.getGoodsStockpile();
            int amountToTransport = Math.min(goodsInSourceStockpile, capacityAvailableOnRailway);

            if (amountToTransport > 0) {
                 // Transport goods and update stats
                sourceTown.consumeGoodsFromStockpile(amountToTransport);
                sourceTown.addGoodsTransported(amountToTransport);
                railwayUsageToday.put(railwayContext, alreadyUsedOnThisRailway + amountToTransport);
                LOGGER.info(() ->"Railway " + getRailwayId(railwayContext) + " (Upgrading - Single Track Mode): Transported " + amountToTransport + 
                            " goods from " + sourceTown.getName() + " to " + destinationTown.getName());
            }
        }
    }

    @Override
    public String getStatusDescription() {
        return "Upgrading to Dual Track (" + Math.max(0, upgradeDaysRemaining) + " days left), Single Track Operational";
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
    return "[style=\"dashed\",color=\"black:black\"]";
}
}