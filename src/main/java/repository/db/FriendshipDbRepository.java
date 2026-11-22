package repository.db;

import domain.Friendship;
import domain.Pair;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryException;

import java.awt.desktop.PreferencesEvent;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * Repository that stores the friendships in the PostgreSQL table
 * {@code friendships}. The id of a friendship is the pair of user ids.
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


    /**
     * Builds a friendship from the current row of a result set.
     *
     * @param row the result set, positioned on a row
     * @return the friendship
     * @throws SQLException if a column can't be read
     */
    private Friendship fromRow(ResultSet row) throws SQLException{
        Timestamp timestamp = row.getTimestamp("friends_from");
        LocalDateTime localDateTime = timestamp.toLocalDateTime();
        Friendship f = new Friendship(row.getLong("id1"), row.getLong("id2"), localDateTime);
        return  f;
    }



    /**
     * Finds a friendship by the pair of user ids.
     *
     * @param pair the id of the friendship
     * @return the friendship, or an empty {@code Optional} if it doesn't exist
     * @throws IllegalArgumentException if {@code pair} is null
     * @throws RepositoryException      if the database can't be read
     */
    @Override
    public Optional<Friendship> findOne(Pair pair) {
        if(pair == null){
            throw new IllegalArgumentException("id can't be null");
        }
        String sql = "SELECT id1, id2, friends_from FROM friendships WHERE id1=? AND id2=?";
        try(Connection c = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = c.prepareStatement(sql)) {
            statement.setLong(1, pair.getId1());
            statement.setLong(2, pair.getId2());
            try(ResultSet resultSet = statement.executeQuery()){
                return resultSet.next() ? Optional.of(fromRow(resultSet)) :Optional.empty();
            }
        }catch(SQLException e){
            throw new RepositoryException("Error finding the friendship " + pair, e);
        }
    }


    /**
     * Returns all friendships, ordered by the two ids.
     *
     * @return the list of friendships, empty if there are none
     * @throws RepositoryException if the database can't be read
     */
    @Override
    public List<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT id1, id2, friends_from FROM friendships ORDER BY id1, id2";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){
            while(resultSet.next()){
                friendships.add(fromRow(resultSet));
            }
            return friendships;
        }catch (SQLException e){
            throw new RepositoryException("Error loading the friendships" + e.getMessage(), e);
        }
    }


    /**
     * Saves a friendship.
     *
     * @param entity the friendship to save
     * @return an empty {@code Optional} if it was saved, the entity if the
     *         friendship already exists
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the friendship is invalid
     * @throws RepositoryException                   if the database can't save it
     *                                               (server unavailable, a user doesn't exist, etc.)
     */
    @Override
    public Optional<Friendship>  save(Friendship entity) {
        if(entity == null)
            throw new IllegalArgumentException("entity can't be null");
        validator.validate(entity);
        String sql = "INSERT INTO friendships(id1, id2, friends_from) VALUES (?, ? ,?)";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, entity.getIdUser1());
            statement.setLong(2, entity.getIdUser2());
            statement.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
            statement.executeUpdate();
            return Optional.empty();
        }catch (SQLException e){
            if("23505".equals(e.getSQLState()))
                return Optional.of(entity);
            throw new RepositoryException("Error saving the friendships" + e.getMessage(), e);
        }
    }



    /**
     * Deletes a friendship.
     *
     * @param pair the id of the friendship
     * @return the deleted friendship, or an empty {@code Optional} if it didn't exist
     * @throws IllegalArgumentException if {@code pair} is null
     * @throws RepositoryException      if the database can't delete it
     */
    @Override
    public Optional<Friendship>  delete(Pair pair) {
        if(pair == null)
            throw new IllegalArgumentException("id can't be null");
        String sql = "DELETE FROM friendships WHERE id1=? AND id2=? RETURNING id1, id2, friends_from";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1,pair.getId1());
            statement.setLong(2,pair.getId2());
            try(ResultSet resultSet = statement.executeQuery()){
                return resultSet.next() ? Optional.of(fromRow(resultSet)) : Optional.empty();
            }
        }catch (SQLException e){
            throw new RepositoryException("Error deleting the friendships" +e.getMessage(), e);
        }
    }

    /**
     * Updates the date of an existing friendship.
     *
     * @param entity the friendship with the new date
     * @return an empty {@code Optional} if it was updated, the entity if the
     *         friendship doesn't exist
     * @throws IllegalArgumentException              if {@code entity} is null
     * @throws domain.validators.ValidationException if the friendship is invalid
     * @throws RepositoryException                   if the database can't update it
     */
    @Override
    public Optional<Friendship>  update(Friendship entity) {
        if(entity == null)
            throw new IllegalArgumentException("entity can't be null");
        validator.validate(entity);
        String sql = "UPDATE friendships SET friends_from = ? WHERE id1=? AND id2=?";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
          statement.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
          statement.setLong(2, entity.getIdUser1());
          statement.setLong(3, entity.getIdUser2());
          return statement.executeUpdate() == 0 ? Optional.of(entity) : Optional.empty();
        }catch (SQLException e){
            throw new RepositoryException("Error updating the friendships" + e.getMessage(), e);
        }
    }
}
