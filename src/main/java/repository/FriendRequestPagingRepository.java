package repository;

import domain.FriendRequest;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository of friend requests that can return the requests received by a user page by page.
 */
public interface FriendRequestPagingRepository {
    /**
     * Returns one page of the requests received by a user, newest first.
     *
     * @param userId   the id of the receiver
     * @param pageable the requested page (number starts from 0) and its size
     * @return the requests on that page and the total number of received requests;
     *         the list is empty if there are none or the page is after the last one
     * @throws IllegalArgumentException if {@code userId} or {@code pageable} is null
     * @throws RepositoryException      if the data can't be read
     */
    Page<FriendRequest> findReceivedOnPage(Long userId, Pageable pageable);
}
