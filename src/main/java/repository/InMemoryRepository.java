package repository;

import domain.Entity;
import domain.validators.Validator;

import java.util.*;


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
    public Optional<E> findOne(ID id) {
        return Optional.ofNullable(repo.get(id));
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
    public Optional<E> save(E entity) {
        if(entity == null){
            throw new IllegalArgumentException("Entity can't be null");
        }
        validator.validate(entity);
        if(repo.containsKey(entity.getId())){
            return Optional.of(entity); //it already exists
        }
        repo.put(entity.getId(), entity);
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code id} is null
     */
    @Override
    public Optional<E> delete(ID id) {
        if(id == null){
            throw new IllegalArgumentException("Id can't be null");
        }
        return Optional.ofNullable(repo.remove(id));
    }


    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the entity is not valid
     */
    @Override
    public Optional<E> update(E entity) {
        if(entity == null){
            throw new IllegalArgumentException("Entity can't be null");
        }
        validator.validate(entity);
        if(!repo.containsKey(entity.getId())){
            return Optional.of(entity);
        }
        repo.put(entity.getId(), entity);
        return Optional.empty();

    }
}