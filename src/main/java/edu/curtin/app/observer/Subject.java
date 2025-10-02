package edu.curtin.app.observer;


/**
 * Defines the contract for an object (Subject) that maintains a list of
 * dependents (Observers) and notifies them automatically of any state changes,
 * typically by calling one of their methods. In this simulation, it's used by
 * DayTicker to notify observers of daily progression.
 */

public interface Subject {
    void addObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}