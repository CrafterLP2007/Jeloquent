package de.crafterlp.jeloquent.observer;

/**
 * Interface for table observers.
 * Observers can be used to listen to events on a specific table.
 * <p>
 * Example usage:
 * <pre>
 * {@code
 *     @Observe(on = Observe.EventType.CREATED)
 *     public void on(TestTable testTable) {
 *          // Handle the creation of a TestTable instance
 *     }
 * }
 *
 * @param <T> the type of the table this observer is observing
 */
public interface TableObserver<T> { }
