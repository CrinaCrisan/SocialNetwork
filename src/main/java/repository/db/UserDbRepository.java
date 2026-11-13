package repository.db;
import domain.User;
import domain.validators.Validator;
import repository.Repository;

import java.util.List;


/**
 * Skeleton of the database repository for users. The methods are
 * implemented at laboratory 4, until then they throw
 * {@link UnsupportedOperationException}.
 */
public class UserDbRepository implements Repository<Long, User> {
    private Validator<User>  validator;
    private final String url;
    private final String user;
    private final String password;


    /**
     * Creates the repository.
     *
     * @param validator the user validator
     * @param url       the database url
     * @param user      the database user
     * @param password  the database password
     */
    public UserDbRepository(Validator<User> validator, String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.validator = validator;
    }


    @Override
    public List<User> findAll() {
        throw new UnsupportedOperationException("findAll() not implemented");
    }


    @Override
    public User findOne(Long aLong) {
        throw new UnsupportedOperationException("findOne() not implemented");
    }

    @Override
    public User save(User entity) {
        throw new UnsupportedOperationException("save() not implemented");
    }

    @Override
    public User delete(Long aLong) {
        throw new UnsupportedOperationException("delete() not implemented");
    }

    @Override
    public User update(User entity) {
        throw new UnsupportedOperationException("update() not implemented");
    }
}
