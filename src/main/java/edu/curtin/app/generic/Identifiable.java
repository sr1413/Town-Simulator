package edu.curtin.app.generic;

/**
 * This interface is used to abstract the concept of identity, allowing
 * generic components like a Registry to manage different types
 * of identifiable objects.
 */

public interface Identifiable {
    String getId();
}