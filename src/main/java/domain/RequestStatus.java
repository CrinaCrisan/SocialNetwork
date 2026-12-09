package domain;

/**
* The status of a friend request.
*/
public enum RequestStatus {
    /** The request was sent and it waits for an answer. */
    PENDING,
    /** The receiver accepted the request. */
    APPROVED,
    /** The receiver rejected the request. */
    REJECTED
}
