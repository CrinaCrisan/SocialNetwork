package domain;

import java.util.Objects;

/**
 * Base class for all domain entities. Two entities of the same class
 * are equal if they have the same id.
 *
 * @param <ID> the type of the entity identifier
 */
public class Entity<ID>{
    private ID id;

    /** Creates an entity without an id. The id can be set later with {@link #setId(Object)}. */
    public Entity() {}

    /**
     * Creates an entity with the given id.
     *
     * @param id the identifier of the entity
     */
    public Entity(ID id){
        this.id = id;
    }

    /**
     * Returns the identifier of the entity.
     *
     * @return the id, or {@code null} if it was not set
     */
    public ID getId() {
        return id;
    }

    /**
     * Sets the identifier of the entity.
     *
     * @param id the new id
     */
    public void setId(ID id) {
        this.id = id;
    }


    /**
     * Compares this entity with another object. They are equal if they have
     * the same class and the same id.
     *
     * @param obj the object to compare with
     * @return {@code true} if the objects are equal
     */
    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;
        if(obj == null || obj.getClass() != this.getClass())
            return false;
        return Objects.equals(((Entity<?>) obj).getId(), id);
    }


    /**
     * Returns a hash code based on the id.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
