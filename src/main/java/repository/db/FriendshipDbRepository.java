package repository.db;

import domain.Friendship;
import domain.Pair;
import domain.validators.Validator;
import repository.Repository;

import java.util.List;


/**
 * Skeleton of the database repository for friendships. The methods are
 * implemented at laboratory 4, until then they throw
 * {@link UnsupportedOperationException}.
 */
public class FriendshipDbRepository implements Repository<Pair, Friendship> {
    private Validator<Friendship> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates the repository.
     *
     * @param validator the friendship validator
     * @param url       the database url
     * @param user      the database user
     * @param password  the database password
     */
    public FriendshipDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.validator = validator;
    }

    @Override
    public Friendship findOne(Pair pair) {
        throw new UnsupportedOperationException("findOne() not implemented");
    }

    @Override
    public List<Friendship> findAll() {
        throw new UnsupportedOperationException("findAll() not implemented");
    }

    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("save() not implemented");
    }

    @Override
    public Friendship delete(Pair pair) {
        throw new UnsupportedOperationException("delete() not implemented");
    }

    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("update() not implemented");
    }
}
