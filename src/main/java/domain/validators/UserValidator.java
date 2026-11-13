package domain.validators;

import domain.User;

/**
 * Validates {@link User} objects: both names must contain only letters
 * and must start with an uppercase letter.
 */
public class UserValidator implements Validator<User> {

    /**
     * Validates a user.
     *
     * @param u the user to validate
     * @throws ValidationException if the user is null or a name is invalid
     */
    @Override
    public void validate(User u){
        if (u == null)
            throw new ValidationException("User can't be null");

        StringBuilder errors = new StringBuilder();

        if (u.getId() == null || u.getId() <= 0)
            errors.append("Id invalid. ");

        if (!isValidName(u.getFirstName()))
            errors.append("First name invalid. ");

        if (!isValidName(u.getLastName()))
            errors.append("Last name invalid. ");

        if (!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }

    private boolean isValidName(String name) {
        return name != null &&
                !name.isBlank() &&
                Character.isUpperCase(name.charAt(0)) &&
                name.chars().allMatch(Character::isLetter);
    }
}