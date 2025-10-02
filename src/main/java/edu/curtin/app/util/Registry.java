package edu.curtin.app.util;

import edu.curtin.app.generic.Identifiable; // IMPORT Identifiable
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger; 

/**
 * A generic registry for managing collections of Identifiable objects.
 * This class allows for type-safe storage and retrieval of entities based on their
 * unique string IDs. It is used in the simulation to manage collections like
 * Towns and Railways.
 */

public class Registry<T extends Identifiable> {

    private static final Logger LOGGER = Logger.getLogger(Registry.class.getName());

    // Internal map to hold items by their unique ID
    private Map<String, T> items = new HashMap<>();

    public void register(T item) {
        if (item == null) {
            LOGGER.warning(() -> "Attempted to register a null item.");
            return;
        }

        String id = item.getId();
        if (id == null || id.trim().isEmpty()) {
            LOGGER.warning(() -> "Attempted to register an item with a null or empty ID: " + item.getClass().getSimpleName());
            return;
        }
        
        if (items.containsKey(id)) {
            LOGGER.warning(() -> "Item with ID '" + id + "' already exists in this registry. Registration of " + item.getClass().getSimpleName() + " skipped.");
        } else {
            items.put(id, item);
            LOGGER.fine(() -> "Registered item with ID '" + id + "' (" + item.getClass().getSimpleName() + ")");
        }
    }

    public T get(String id) {
        return items.get(id);
    }

    public boolean exists(String id) {
        return items.containsKey(id);
    }

    public Collection<T> getAll() {
        return Collections.unmodifiableCollection(items.values());
    }

    
}