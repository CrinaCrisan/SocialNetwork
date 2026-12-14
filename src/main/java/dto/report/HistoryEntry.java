package dto.report;

import domain.RequestStatus;
import domain.User;

import java.time.LocalDateTime;

/**
 * One event from the history of a user (report R1).
 *
 * @param date   when it happened
 * @param type   friendship, request sent or request received
 * @param otherUser  the other user involved
 * @param status the status of the request; {@code null} for a friendship
 */
public record HistoryEntry(LocalDateTime date, HistoryType type, User otherUser, RequestStatus status){

}
