package domain.validators;

import domain.FriendRequest;

/**
 * Validates {@link FriendRequest} objects: sender, receiver, status and
 * date must not be null, and a user can't send a request to himself.
 */
public class FriendRequestValidator implements Validator<FriendRequest>{
    /**
     * Validates a friend request.
     *
     * @param fr the request to validate
     * @throws ValidationException if the request is null or breaks a rule
     */
    @Override
    public void validate(FriendRequest fr) {
        if(fr == null){
            throw new ValidationException("Friend request can't be null");
        }

        StringBuilder errors = new StringBuilder();
        if(fr.getFrom() == null)
            errors.append("Sender can't be null. ");
        if(fr.getTo() == null)
            errors.append("Receiver can't be null. ");
        if(fr.getFrom() != null && fr.getFrom().equals(fr.getTo()))
            errors.append("A user can't send a request to himself. ");
        if(fr.getStatus() == null)
            errors.append("Status can't be null. ");
        if(fr.getDate() == null)
            errors.append("Date can't be null. ");

        if(!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }
}
