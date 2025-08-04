package de.crafterlp.jeloquent.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Observe {

    /**
     * Specifies the event type that this method should observe.
     * The method will be called when the specified event occurs.
     *
     * @return The event type to observe.
     */
    EventType on();

    enum EventType { SAVED, UPDATED, DELETED, CREATED, BOOTED, BEFORE_BOOTED }
}