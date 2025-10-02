package edu.curtin.app.model;

import edu.curtin.app.observer.Observer;
import edu.curtin.app.generic.Identifiable;
import java.util.logging.Logger;

/**
 * Represents a town in the simulation.
 * A Town has a name, population, a stockpile of goods it produces, and tracks goods
 * it transports out on a given day. It acts as an observer to perform daily
 * actions like goods production and resetting transport counters. It is also
 * identifiable by its name.
 */

public class Town implements Observer, Identifiable {
 
    private static final Logger LOGGER = Logger.getLogger(Town.class.getName());

    private String name;
    private int population;
    private int goodsStockpile;
    private int goodsTransportedToday;

    public Town(String name, int initialPopulation) {
        if (name == null || name.trim().isEmpty()) {
            // This exception is caught by MessageProcessor (via factory), which logs it.
            throw new IllegalArgumentException("Town name cannot be null or empty.");
        }
        if (initialPopulation <= 0) {
            // This exception is caught by MessageProcessor (via factory), which logs it.
            throw new IllegalArgumentException("Initial population must be positive. Received: " + initialPopulation);
        }
        this.name = name;
        this.population = initialPopulation;
        this.goodsStockpile = 0;
        this.goodsTransportedToday = 0;
        
    }

     @Override
    public String getId() {
        return getName(); // Town name is its unique ID
    }

    @Override
    public void dailyTick() {
        
        produceGoods(); // Generate goods based on population
        resetGoodsTransportedToday(); // Reset daily transport counter
    }

    public void resetGoodsTransportedToday() {
        
        this.goodsTransportedToday = 0; // Reset counter at start of each day
    }

    public void addGoodsTransported(int amount) {
        if (amount > 0) {
            this.goodsTransportedToday += amount; // Track how much was transported
        }
    }

    public int getGoodsTransportedToday() {
        return this.goodsTransportedToday;
    }

    public String getName() {
        return name;
    }

    public int getPopulation() {
        return population;
    }

    public void setPopulation(int newPopulation) {
        if (newPopulation <= 0) {
            // Don't allow population to drop below 1
            LOGGER.warning(() ->"Attempt to set non-positive population " + newPopulation + " for town " + this.name + 
                           ". Population not changed. Message for this update should have been validated by MessageProcessor.");
            return;
        }
        if (this.population != newPopulation) {
            int oldPopulation = this.population;
            this.population = newPopulation;
            LOGGER.info(() ->"Town " + this.name + " population changed from " + oldPopulation + " to " + this.population);
        }
    }

    public int getGoodsStockpile() {
        return this.goodsStockpile;
    }

    public void produceGoods() {
        if (this.population > 0) {
            int goodsProducedToday = this.population;
            this.goodsStockpile += goodsProducedToday;
            
            LOGGER.fine(() ->"Town " + name + " produced " + goodsProducedToday + 
                        " goods. New stockpile: " + this.goodsStockpile);
        }
    }

    public void consumeGoodsFromStockpile(int amount) {
        if (amount < 0) {
            
            LOGGER.warning(() ->"Town " + name + ": Attempt to consume negative amount of goods (" + amount + "). Consumption ignored.");
            return;
        }
        if (amount == 0) { 
            return;
        }
        if (amount > this.goodsStockpile) {
             // Not enough goods — consume what's available
            LOGGER.warning(() ->"Town " + name + " attempting to consume " + amount + " goods, but only has " +
                           this.goodsStockpile + ". Consuming all available (" + this.goodsStockpile + ").");
            int consumedAmount = this.goodsStockpile;
            this.goodsStockpile = 0;
            if (consumedAmount > 0) { 
                LOGGER.fine(() ->"Town " + name + " consumed " + consumedAmount + " goods. Stockpile remaining: " + this.goodsStockpile);
            }
        } else {
            // Normal consumption
            this.goodsStockpile -= amount;
            LOGGER.fine(() ->"Town " + name + " consumed " + amount + " goods. Stockpile remaining: " + this.goodsStockpile);
        }
    }

    
    //public int getCompletedSingleTrackRailways() { return 0; }
    //public int getCompletedDualTrackRailways() { return 0; }
    
    @Override
    public String toString() {
        return "Town{name='" + name + "', population=" + population + ", stockpile=" + goodsStockpile + "}";
    }
}