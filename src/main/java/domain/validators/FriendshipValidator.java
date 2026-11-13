package domain.validators;

import domain.Friendship;

/**
 * Validates {@link Friendship} objects: ids and date must not be null,
 * and a user can't be friend with himself.
 */
public class FriendshipValidator implements Validator<Friendship>{
    /**
     * Validates a friendship.
     *
     * @param f the friendship to validate
     * @throws ValidationException if the friendship is null or breaks a rule
     */
    @Override
    public void validate(Friendship f)  {
        if(f == null)
            throw new ValidationException("Friendship can't be null");
        StringBuilder errors = new StringBuilder();
        if(f.getIdUser1() == null)
            errors.append("Id user 1 can't be null. ");
        if(f.getIdUser2() == null)
            errors.append("Id user 2 can't be null. ");
        if(f.getIdUser1() != null && f.getIdUser1().equals(f.getIdUser2()))
            errors.append("A user can't be friend with himself. ");
        if(f.getDate() == null)
            errors.append("Date can't be null. ");

        if(!errors.isEmpty()){
            throw new ValidationException(errors.toString().trim());
        }
    }
}
