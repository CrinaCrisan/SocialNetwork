package repository.db;

import domain.User;
import util.paging.Page;
import util.paging.Pageable;

public interface FriendsPagingRepository {
    Page<User> findFriendsOnPage(Long userId, Pageable pageable);
}
