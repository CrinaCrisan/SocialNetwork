package domain;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Search criteria for users. Each method returns a {@link Predicate} that
 * can be passed to {@link repository.Repository#findAll(Predicate)} and
 * combined with {@link Predicate#and}, {@link Predicate#or},
 * {@link Predicate#negate()} or {@link Predicate#not(Predicate)}.
 */
public final class UserCriteria {
    private UserCriteria() {}

    /**
     * Users whose first name starts with the given prefix.
     *
     * @param prefix the prefix of the first name (case sensitive)
     * @return the predicate; users without a first name never match
     */
    public static Predicate<User> firstNameBeginsWith(String prefix) {
        return u -> u.getFirstName() != null && u.getFirstName().startsWith(prefix);
    }

    /**
     * Users that have exactly the given last name.
     *
     * @param lastName the last name to look for (case sensitive)
     * @return the predicate
     */
    public static Predicate<User> hasLastName(String lastName) {
        return u -> Objects.equals(u.getLastName(), lastName);
    }

    /**
     * Users that have at least a given number of friends.
     *
     * @param friendships the friendships used to count the friends of a user
     * @param number      the minimal number of friends
     * @return the predicate
     */
    public static Predicate<User> hasAtLeastFriends(List<Friendship> friendships, int number) {
        return u -> friendships.stream().filter(f -> f.involves(u.getId())).count() >= number;
    }

    /**
     * Users that have no friends at all.
     *
     * @param friendships the friendships used to check the friends of a user
     * @return the predicate
     */
    public static Predicate<User> withoutFriends(List<Friendship> friendships) {
        return u -> friendships.stream().noneMatch(f -> f.involves(u.getId()));
    }

}
