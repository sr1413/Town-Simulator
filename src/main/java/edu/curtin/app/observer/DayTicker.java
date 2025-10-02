package edu.curtin.app.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * This class represents the "Subject" in the Observer pattern for daily simulation ticks.
 * It maintains a list of Observer objects and notifies them when a new
 * simulation day begins, triggering their dailyTick() method.
 * This allows various simulation entities like Town and Railway
 * to perform their daily updates without the engine needing to know their specific types.
 */

public class DayTicker implements Subject {
    private List<Observer> observers = new ArrayList<>();

    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        // Create a copy in case observers try to modify the list during notification
        for (Observer observer : new ArrayList<>(observers)) {
            observer.dailyTick();
        }
    }

    public void advanceOneDay() {
        notifyObservers();
    }
}