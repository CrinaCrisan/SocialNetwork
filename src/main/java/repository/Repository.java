package repository;

import domain.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * CRUD interface for storing entities.
 *
 * @param <ID> the type of the entity id
 * @param <E>  the type of the stored entity
 */
public interface Repository <ID, E extends Entity<ID>>{
    /**
     * Finds an entity by id.
     *
     * @param id the id to search for
     * @return the entity, or  {@code null} if it doesn't exist
     */
    E findOne(ID id);


    /**
     * Returns all stored entities.
     *
     * @return a list with all entities
     */
    List<E> findAll();


    /**
     * Returns the entities that satisfy a criterion. The criterion is a
     * {@link Predicate}, so criteria can be written as lambdas and combined
     * with {@code and}, {@code or}, {@code negate}.
     *
     * @param filter the criterion that an entity must satisfy to be returned
     * @return a list with the matching entities, empty if none matches
     * @throws IllegalArgumentException if {@code filter} is null
     */
    default List<E> findAll(Predicate<E> filter) {
        if (filter == null)
            throw new IllegalArgumentException("Filter can't be null");
        return findAll().stream().filter(filter).collect(Collectors.toList());
    }



    /**
     * Validates and saves an entity.
     *
     * @param entity the entity to save
     * @return {@code null} if the entity was saved, or the given entity
     *         if one with the same id already exists
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the entity is not valid
     * @throws RepositoryException                   if the data can't be stored
     */
    E save(E entity);


    /**
     * Deletes an entity by id.
     *
     * @param id the id of the entity to delete
     * @return the removed entity, or {@code null} if it didn't exist
     * @throws IllegalArgumentException if {@code id} is null
     * @throws RepositoryException      if the data can't be stored
     */
    E delete(ID id);

    /**
     * Validates and updates an existing entity.
     *
     * @param entity the entity with the new values
     * @return {@code null} if the entity was updated, or the given entity
     *         if no entity with that id exists
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the entity is not valid
     * @throws RepositoryException                   if the data can't be stored
     */
    E update(E entity);
}
