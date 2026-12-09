package domain;

import java.time.LocalDateTime;

/**
 * A friend request sent by a user to another user. Its id is generated
 * by the database when the request is saved.
 */
public class FriendRequest extends Entity<Long>{
    private final Long from;
    private final Long to;
    private RequestStatus status;
    private final LocalDateTime date;

    /**
     * Creates a request.
     *
     * @param from   the id of the user who sends the request
     * @param to     the id of the user who receives the request
     * @param status the status of the request
     * @param date   the moment when the request was sent
     */
    public FriendRequest(Long from, Long to, RequestStatus status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }


    /**
     * Returns the id of the sender.
     *
     * @return the id of the user who sent the request
     */
    public Long getFrom() {
        return from;
    }


    /**
     * Returns the id of the receiver.
     *
     * @return the id of the user who received the request
     */
    public Long getTo() {
        return to;
    }


    /**
     * Returns the status.
     *
     * @return the current status
     */
    public RequestStatus getStatus() {
        return status;
    }

    /**
     * Returns the date when the request was sent.
     *
     * @return the sending date
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the status.
     *
     * @param newStatus the new status
     */
    public void setStatus(RequestStatus newStatus){
        this.status = newStatus;
    }

    @Override
    public String toString(){
        return "Request from " + from + "to" + to + " [" + status + "] at "+ date;
    }
}
