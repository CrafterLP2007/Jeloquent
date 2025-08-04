package de.crafterlp.jeloquent.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface PrimaryKey {
    /**
     * Specifies whether the primary key is auto-incremented.
     * Default is true, meaning the primary key will automatically increment.
     *
     * @return true if auto-increment is enabled, false otherwise
     */
    boolean autoIncrement() default true;
}
