package domain.validators;
/**
 * Strategy interface for validating entities.
 *
 * @param <T> the type of the validated entity
 */
@FunctionalInterface
public interface Validator <T>{
    /**
     * Validates the given entity.
     *
     * @param entity the entity to validate
     * @throws ValidationException if the entity is not valid
     */
    void validate(T entity);



    /**
     * Composes this validator with another one. The returned validator runs
     * this validator first and, only if it passes, runs {@code other}.
     * The first rule that fails stops the validation.
     *
     * @param other the validator applied after this one (can be a lambda)
     * @return a validator that applies both rules, in order
     * @throws IllegalArgumentException if {@code other} is null
     */
    default Validator<T> andThen(Validator<T> other){
        if(other == null){
            throw new IllegalArgumentException("The other validator is null");
        }
        return entity -> {
            this.validate(entity);
            other.validate(entity);
        };
    }
}
