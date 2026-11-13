package domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A friendship between two users. The id is a {@link Pair} of user ids,
 * always ordered (smaller id first), so the friendships (1,2) and (2,1)
 * are the same.
 */
public class Friendship extends Entity<Pair> {
    private final LocalDateTime date;

    /**
     * Creates a friendship between two users.
     *
     * @param idUser1 the id of the first user
     * @param idUser2 the id of the second user
     * @param date    the moment when the friendship was created
     */
    public Friendship(Long idUser1, Long idUser2, LocalDateTime date) {
        setId(createId(idUser1, idUser2));
        this.date = date;
    }


    /**
     * Builds the ordered id of a friendship.
     *
     * @param x the id of a user
     * @param y the id of the other user
     * @return the pair (min, max)
     */
    public static Pair createId(Long x, Long y){
        if (x == null || y == null) return new Pair(x, y);
        if(x < y){
            return new Pair(x, y);
        }
        return new Pair(y, x);
    }


    /**
     * Returns the smaller of the two user ids.
     *
     * @return the id of the first user
     */
    public Long getIdUser1(){
        return getId().getId1();
    }

    /**
     * Returns the larger of the two user ids.
     *
     * @return the id of the second user
     */
    public Long getIdUser2(){
        return getId().getId2();
    }

    /**
     * Returns the date when the friendship was created.
     *
     * @return the creation date
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Returns a readable representation of the friendship.
     *
     * @return the string representation
     */
    @Override
    public String toString() {
        return "Friendship between: " + getIdUser1() + " and " + getIdUser2() +
                " since " + date;
    }

    /**
     * Checks if a user is one of the two friends.
     *
     * @param userId the id of the user
     * @return {@code true} if the user is part of this friendship
     */
    public boolean involves(Long userId) {
        return Objects.equals(getIdUser1(), userId) || Objects.equals(getIdUser2(), userId);
    }
}
