package repository;

import domain.Friendship;
import domain.Pair;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Repository of friendships that can answer report queries. */
public interface FriendshipReportRepository {
    /**
     * Returns the friendships of a user created in a time interval.
     *
     * @param userId the id of the user
     * @param from   start of the interval (inclusive)
     * @param to     end of the interval (exclusive)
     * @return the friendships, empty if there are none
     * @throws IllegalArgumentException if an argument is null
     * @throws RepositoryException      if the data can't be read
     */
    List<Friendship> findByUserAndPeriod(Long userId, LocalDateTime from, LocalDateTime to);

    /**
     * Returns the ids of all friendships, without dates.
     * It is a light query, used by reports that count friends.
     *
     * @return the pairs of user ids, empty if there are no friendships
     * @throws RepositoryException if the data can't be read
     */
    List<Pair> findAllPairs();

    /**
     * Returns the friendships (only the ids) in which at least one of the given users appears.
     *
     * @param userIds the ids of the users
     * @return the pairs of user ids, empty if {@code userIds} is empty or there are none
     * @throws IllegalArgumentException if {@code userIds} is null
     * @throws RepositoryException      if the data can't be read
     */
    List<Pair> findPairsInvolving(Collection<Long> userIds);

    /**
     * Returns the creation dates of all the friendships of a user.
     * It is a light query: only one column is read.
     *
     * @param userId the id of the user
     * @return one date for each friendship, empty if there are none
     * @throws IllegalArgumentException if {@code userId} is null
     * @throws RepositoryException      if the data can't be read
     */
    List<LocalDateTime> findDatesByUser(Long userId);
}
