package repository;

import domain.User;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository of friendships that can return the friends of a user page by page.
 */
public interface FriendsPagingRepository {
    /**
     * Returns one page of the friends of a user, sorted by last name, then by first name.
     *
     * @param userId   the id of the user
     * @param pageable the requested page (number starts from 0) and its size
     * @return the friends on that page and the total number of friends;
     *         the list is empty if the user has no friends or the page is after the last one
     * @throws IllegalArgumentException if {@code userId} or {@code pageable} is null
     * @throws RepositoryException      if the data can't be read
     */
    Page<User> findFriendsOnPage(Long userId, Pageable pageable);
}
