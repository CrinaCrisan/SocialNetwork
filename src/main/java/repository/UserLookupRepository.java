package repository;

import domain.User;
import java.util.Collection;
import java.util.List;

/** Repository of users that can load several users with one query. */
public interface UserLookupRepository {
    /**
     * Returns the users with the given ids, using a single query.
     *
     * @param ids the ids to look for
     * @return the users found (ids that don't exist are ignored), empty if {@code ids} is empty
     * @throws IllegalArgumentException if {@code ids} is null
     * @throws RepositoryException      if the data can't be read
     */
    List<User> findByIds(Collection<Long> ids);
}