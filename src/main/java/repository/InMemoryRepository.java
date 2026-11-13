package repository;

import domain.Entity;
import domain.validators.Validator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Repository that keeps the entities in memory, in a {@link HashMap}.
 * Entities are validated before being saved or updated.
 *
 * @param <ID> the type of the entity id
 * @param <E>  the type of the stored entity
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID,E>{
    private final Validator<E> validator;
    private final Map<ID, E> repo = new HashMap<>();


    /**
     * Creates an empty repository.
     *
     * @param validator the validator used for saved and updated entities
     */
    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
    }


    @Override
    public E findOne(ID id) {
        return repo.get(id);
    }

    @Override
    public List<E> findAll() {
        return new ArrayList<>(repo.values());
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the entity is not valid
     */
    @Override
    public E save(E entity) {
        if(entity == null){
            throw new IllegalArgumentException("Entity can't be null");
        }
        validator.validate(entity);
        if(repo.containsKey(entity.getId())){
            return entity; //it already exists
        }
        repo.put(entity.getId(), entity);
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code id} is null
     */
    @Override
    public E delete(ID id) {
        if(id == null){
            throw new IllegalArgumentException("Id can't be null");
        }
        return repo.remove(id);
    }


    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the entity is not valid
     */
    @Override
    public E update(E entity) {
        if(entity == null){
            throw new IllegalArgumentException("Entity can't be null");
        }
        validator.validate(entity);
        if(repo.get(entity.getId()) == null){
            return entity;
        }
        repo.put(entity.getId(), entity);
        return null;

    }
}
