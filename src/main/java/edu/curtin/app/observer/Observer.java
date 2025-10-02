package edu.curtin.app.observer;

/**
 * Defines the contract for objects (Observers) that wish to be notified
 * of daily updates or ticks from a Subject.
 */

public interface Observer {
    void dailyTick(); // Method called each day
}