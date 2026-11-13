package domain;

import java.util.Objects;

/**
 * An immutable pair of two user ids. It is used as the identifier of a
 * {@link Friendship}.
 */
public class Pair {
    private final Long id1;
    private final Long id2;


    /**
     * Creates a pair.
     *
     * @param id1 the first id
     * @param id2 the second id
     */
    public Pair(Long id1, Long id2){
        this.id1 = id1;
        this.id2 = id2;
    }


    /**
     * Returns the first id of the pair.
     *
     * @return the first id
     */
    public Long getId1() {
        return id1;
    }

    /**
     * Returns the second id of the pair.
     *
     * @return the second id
     */
    public Long getId2() {
        return id2;
    }


    /**
     * Two pairs are equal if both ids are equal, in the same order.
     *
     * @param obj the object to compare with
     * @return {@code true} if the pairs are equal
     */
    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;
        if(obj == null || obj.getClass() != this.getClass())
            return false;
        Pair o = (Pair)obj;
        return(Objects.equals(id1, o.id1) && Objects.equals(id2, o.id2));
    }

    /**
     * Returns a hash code computed from both ids.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id1,id2);
    }

    /**
     * Returns the pair as {@code (id1, id2)}.
     *
     * @return the string representation
     */
    @Override
    public String toString() {
        return "(" + id1 + ", "+ id2 + ")";
    }
}
