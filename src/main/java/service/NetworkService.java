package service;

import domain.Friendship;
import domain.Network;
import domain.Pair;
import domain.User;
import repository.PagingRepository;
import repository.Repository;
import repository.FriendsPagingRepository;
import util.observer.Observable;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Application logic of the social network: manages users and friendships
 * and delegates the community computations to {@link Network}.
 */
public class NetworkService extends Observable {
    private final Repository<Long, User> users;
    private final Repository<Pair, Friendship> friendships;

    /**
     * Creates the service.
     *
     * @param users       the repository of users
     * @param friendships the repository of friendships
     */
    public NetworkService(Repository<Long, User> users, Repository<Pair, Friendship> friendships) {
        this.users = users;
        this.friendships = friendships;

    }

    /**
     * Adds a new user. The id is generated automatically.
     *
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     * @return the added user, with its id set
     * @throws domain.validators.ValidationException if the names are invalid
     */
    public User addUser(String firstName, String lastName) {
        User u = new User(firstName, lastName);
        u.setId(newId());
        users.save(u);
        notifyObservers();
        return u;
    }

    /**
     * Removes a user together with all of his friendships.
     *
     * @param id the id of the user to remove
     * @return the removed user
     * @throws ServiceException if the user doesn't exist
     */
    public User removeUser(Long id) {
        User user = verifyUser(id);
        List<Pair> friendshipsToDelete = friendships.findAll().stream()
                .filter(f->f.involves(id))
                .map(Friendship::getId)
                .collect(Collectors.toList());
        friendshipsToDelete.forEach(friendships::delete);
        users.delete(id);
        notifyObservers();
        return user;
    }


    /**
     * Updates the names of an existing user.
     *
     * @param id        the id of the user to update
     * @param firstName the new first name
     * @param lastName  the new last name
     * @return the updated user
     * @throws ServiceException                      if the user doesn't exist
     * @throws domain.validators.ValidationException if the new names are invalid
     */
    public User updateUser(Long id, String firstName, String lastName){
        verifyUser(id);
        User updated = new User(firstName, lastName);
        updated.setId(id);
        if(users.update(updated).isPresent()){
            throw new ServiceException("User doesn't exist");
        }
        notifyObservers();
        return updated;
    }



    /**
     * Returns all users.
     *
     * @return a list with all users
     */
    public List<User> getUsers() {
        return users.findAll();
    }


    /**
     * Returns the users that satisfy a criterion.
     *
     * @param filter the criterion, e.g. one of the predicates from
     *               {@link domain.UserCriteria} or a lambda; can be combined
     *               with {@code and}, {@code or}, {@code negate}
     * @return the matching users, empty if none matches
     * @throws IllegalArgumentException if {@code filter} is null
     */
    public List<User> findUsers(Predicate<User> filter){
        return users.findAll(filter);
    }

    /**
     * Returns the friends of a user, sorted by last name, then by first name.
     *
     * @param id the id of the user
     * @return the friends of the user, empty if he has none
     * @throws ServiceException if the user doesn't exist
     */
    public List<User> getFriends(Long id){
        verifyUser(id);
        return friendships.findAll().stream()
                .filter(f->f.involves(id))
                .map(f->f.getIdUser1().equals(id) ? f.getIdUser2() : f.getIdUser1())
                .map(this::findUser)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(User::getLastName).thenComparing(User::getFirstName))
                .collect(Collectors.toList());
    }

    /**
     * Creates a friendship between two existing users. The date is the current time.
     *
     * @param id1 the id of the first user
     * @param id2 the id of the second user
     * @throws ServiceException                      if a user doesn't exist or they are already friends
     * @throws domain.validators.ValidationException if the friendship is invalid (e.g. same user twice)
     */
    public void addFriendship(Long id1, Long id2) {
        verifyUser(id1);
        verifyUser(id2);
        Friendship f = new Friendship(id1, id2, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        if (friendships.save(f).isPresent()) {
            throw new ServiceException("They are already friends");
        }
        notifyObservers();
    }

    /**
     * Removes the friendship between two users.
     *
     * @param id1 the id of the first user
     * @param id2 the id of the second user
     * @throws ServiceException if they are not friends
     */
    public void removeFriendship(Long id1, Long id2) {
        friendships.delete(Friendship.createId(id1, id2))
                .orElseThrow(() -> new ServiceException("They are not friends"));
        notifyObservers();
    }



    /**
     * Changes the date of an existing friendship.
     *
     * @param id1     the id of the first user
     * @param id2     the id of the second user
     * @param newDate the new date of the friendship
     * @return the updated friendship
     * @throws IllegalArgumentException              if {@code newDate} is null
     * @throws ServiceException                      if they are not friends
     * @throws domain.validators.ValidationException if the friendship is invalid
     */
    public Friendship updateFriendship(Long id1, Long id2, LocalDateTime newDate){
        if(newDate == null){
            throw new IllegalArgumentException("Date can't be null");
        }
        Friendship updated = new Friendship (id1, id2, newDate.truncatedTo(ChronoUnit.SECONDS));
        if(friendships.update(updated).isPresent()){
            throw new ServiceException("They are not friends");
        }
        notifyObservers();
        return updated;
    }


    /**
     * Returns all friendships.
     *
     * @return a list with all friendships
     */
    public List<Friendship> getFriendships() {
        return friendships.findAll();
    }

    /**
     * Returns the number of communities, i.e. the number of connected
     * components of the friendship graph.
     *
     * @return the number of communities
     */
    public int numberOfCommunities() {
        return buildNetwork().numberOfCommunities();
    }

    /**
     * Finds the most sociable community, i.e. the connected component
     * that contains the longest path.
     *
     * @return the users of that community (empty if there are no users)
     */
    public List<User> mostSociableCommunity() {
        return buildNetwork().mostSociableCommunity().stream()
                .map(this::findUser)
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }

    /**
     * Builds the current state of the network from the repositories.
     *
     * @return the network graph
     */
    private Network buildNetwork() {
        return new Network(users.findAll(), friendships.findAll());
    }

    /**
     * Generates a new user id, one greater than the current maximum.
     *
     * @return the new id
     */
    private Long newId() {
        return users.findAll().stream()
                .map(User::getId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max().orElse(0L) + 1;
    }

    /**
     * Checks that a user exists.
     *
     * @param id the id of the user
     * @return the user
     * @throws ServiceException if the user doesn't exist
     */
    private User verifyUser(Long id) {
        return findUser(id).orElseThrow(() -> new ServiceException("User doesn't exist"));
    }

    /**
     * Looks for a user.
     *
     * @param id the id of the user
     * @return the user, or an empty {@code Optional} if he doesn't exist
     */
    private Optional<User> findUser(Long id){
        return users.findOne(id);
    }


    /**
     * Returns one page of users, ordered by id.
     *
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of users on a page
     * @return the users on the page and the total number of users;
     *         the page is empty if it is after the last one
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     * @throws ServiceException         if the persistence doesn't support pagination
     */
    public Page<User> getUsersOnPage(int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if(!(users instanceof PagingRepository<Long, User> pagingUsers)){
            throw new ServiceException("Pagination is available only for the database");
        }
        return pagingUsers.findAllOnPage(pageable);
    }


    /**
     * Returns one page of the friends of a user, sorted by last name, then by first name.
     *
     * @param userId     the id of the user
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize   the number of friends on a page
     * @return the friends on the page and the total number of friends;
     *         the page is empty if the user has no friends or the page is after the last one
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     * @throws ServiceException         if the user doesn't exist or pagination is not supported
     */
    public Page<User> getFriendsOnPage(Long userId, int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if(!(friendships instanceof FriendsPagingRepository pagingFriends)){
            throw new ServiceException("Pagination is available only for the database");
        }
        verifyUser(userId);
        return pagingFriends.findFriendsOnPage(userId, pageable);
    }

    /**
     * Computes the number of pages needed for a number of elements.
     *
     * @param totalElements the total number of elements
     * @param pageSize      the number of elements on a page
     * @return the number of pages (0 if there are no elements)
     * @throws IllegalArgumentException if {@code pageSize <= 0}
     */
    public int numberOfPages(int totalElements, int pageSize){
        if(pageSize <= 0){
            throw new IllegalArgumentException("Page size must be positive");
        }
        return (totalElements + pageSize - 1) / pageSize;
    }


    /**
     * Checks if two users are friends.
     *
     * @param id1 the id of the first user
     * @param id2 the id of the second user
     * @return {@code true} if there is a friendship between them
     */
    public boolean areFriends(Long id1, Long id2){
        return friendships.findOne(Friendship.createId(id1, id2)).isPresent();
    }

    /**
     * Returns a user by id.
     *
     * @param id the id of the user
     * @return the user
     * @throws ServiceException if the user doesn't exist
     */
    public User getUser(Long id){
        return verifyUser(id);
    }

}