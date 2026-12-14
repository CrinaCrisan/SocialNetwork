package dto.report;

import domain.RequestStatus;

/**
 * The number of friend requests that have a given status.
 *
 * @param status the status of the requests
 * @param count  how many requests have this status
 */
public record StatusCount(RequestStatus status, long count) {}
