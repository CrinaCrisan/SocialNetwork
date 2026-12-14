package repository;
import domain.FriendRequest;
import domain.RequestStatus;

import java.time.LocalDateTime;
import java.util.List;

/** Repository of friend requests that can answer report queries. */
public interface FriendRequestReportRepository {
    /**
     * Returns the requests sent or received by a user in a time interval.
     *
     * @param userId the id of the user
     * @param from   start of the interval (inclusive)
     * @param to     end of the interval (exclusive)
     * @return the requests, empty if there are none
     * @throws IllegalArgumentException if an argument is null
     * @throws RepositoryException      if the data can't be read
     */
    List<FriendRequest> findByUserAndPeriod(Long userId, LocalDateTime from, LocalDateTime to);

    /**
     * Returns the statuses of all the requests sent or received by a user.
     * It is a light query: only one column is read.
     *
     * @param userId the id of the user
     * @return one status for each request, empty if there are none
     * @throws IllegalArgumentException if {@code userId} is null
     * @throws RepositoryException      if the data can't be read
     */
    List<RequestStatus> findStatusesByUser(Long userId);
}