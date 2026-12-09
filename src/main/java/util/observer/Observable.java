package util.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for objects that tell their observers when their data changes.
 */
public class Observable {
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Registers an observer.
     *
     * @param observer the observer to add
     */
    public void addObserver(Observer observer){
        observers.add(observer);
    }

    /**
     * Unregisters an observer.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Observer observer){
        observers.remove(observer);
    }

    /**
     * Tells all observers that the data changed.
     */
    protected void notifyObservers(){
        new ArrayList<>(observers).forEach(Observer::update);
    }
}
