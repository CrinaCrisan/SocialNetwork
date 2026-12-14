package repository.db;

import domain.Friendship;
import domain.Pair;
import domain.User;
import domain.validators.Validator;
import org.postgresql.core.SqlCommand;
import repository.FriendsPagingRepository;
import repository.FriendshipReportRepository;
import repository.Repository;
import repository.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Repository that stores the friendships in the PostgreSQL table
 * {@code friendships}. The id of a friendship is the pair of user ids.
 */
public class FriendshipDbRepository implements Repository<Pair, Friendship>, FriendsPagingRepository, FriendshipReportRepository {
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


    /**
     * Counts the friends of a user, using an already open connection.
     *
     * @param connection the open connection
     * @param userId     the id of the user
     * @return the number of friends
     * @throws SQLException if the query fails
     */
    private int countFriends(Connection connection, Long userId) throws SQLException{
        String sql = "SELECT COUNT(*) AS countF FROM friendships WHERE id1 = ? OR id2 =?";
        try(PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            try(ResultSet resultSet = statement.executeQuery()){
                int totalNumberOfFriends = 0;
                if(resultSet.next()){
                    totalNumberOfFriends = resultSet.getInt("countF");
                }
                return totalNumberOfFriends;
            }
        }
    }

    /**
     * Reads the friends of a user for one page, using an already open connection.
     * A single SELECT joins {@code friendships} with {@code users}, and the
     * pagination is done in SQL with {@code LIMIT} and {@code OFFSET}.
     *
     * @param connection the open connection
     * @param userId     the id of the user
     * @param pageable   the requested page and its size
     * @return the friends on that page, sorted by last name, then by first name
     * @throws SQLException if the query fails
     */
    private List<User> findFriendsOnPage(Connection connection, Long userId, Pageable pageable) throws SQLException{
        List<User> friends = new ArrayList<>();
        String sql = "SELECT u.id, u.first_name, u.last_name " +
                "FROM friendships f " +
                "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END "+
                "WHERE f.id1 = ? OR f.id2 = ? " +
                "ORDER BY u.last_name, u.first_name, u.id "+
                "LIMIT ? OFFSET ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            statement.setLong(3, userId);
            statement.setInt(4, pageable.getPageSize());
            statement.setLong(5, (long) pageable.getPageNumber() * pageable.getPageSize());
            try (ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    User friend = new User(resultSet.getString("first_name"),
                            resultSet.getString("last_name"));
                    friend.setId(resultSet.getLong("id"));
                    friends.add(friend);
                }
            }
        }
        return friends;
    }


    /**
     * Returns one page of the friends of a user, sorted by last name,
     * then by first name. The pagination is done in SQL.
     *
     * @param userId   the id of the user
     * @param pageable the requested page (number starts from 0) and its size
     * @return the friends on that page and the total number of friends;
     *         the list is empty if the user has no friends or the page is after the last one
     * @throws IllegalArgumentException if {@code userId} or {@code pageable} is null
     * @throws RepositoryException      if the database can't be read
     */
    @Override
    public Page<User> findFriendsOnPage(Long userId, Pageable pageable){
        if(userId == null || pageable == null)
            throw new IllegalArgumentException("userId and pageable can't be null");
        try (Connection connection = DriverManager.getConnection(url, user, password)){
            int total = countFriends(connection, userId);
            List<User> friends = total > 0
                    ? findFriendsOnPage(connection, userId, pageable)
                    : new ArrayList<>();
            return new Page<>(friends, total);
        }catch (SQLException e){
            throw new RepositoryException("Error loading the friends page: "+e.getMessage(), e);
        }
    }


    @Override
    public List<Friendship> findByUserAndPeriod(Long userId, LocalDateTime from, LocalDateTime to) {
        if(userId == null || from == null || to == null){
            throw new IllegalArgumentException("arguments can't be null");
        }
        List<Friendship> result = new ArrayList<>();
        String sql = "SELECT id1, id2, friends_from FROM friendships " +
            "WHERE (id1 = ? OR id2 = ?)  AND friends_from >= ? AND friends_from < ?";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            statement.setTimestamp(3, Timestamp.valueOf(from));
            statement.setTimestamp(4, Timestamp.valueOf(to));
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    result.add(fromRow(resultSet));
                }
            }
            return result;
        }catch(SQLException e){
            throw new RepositoryException("Error loading the friendships of the period: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pair> findAllPairs() {
        List<Pair> pairs = new ArrayList<>();
        String sql = "SELECT id1, id2 FROM friendships";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){
            while(resultSet.next()){
                pairs.add(new Pair(resultSet.getLong("id1"), resultSet.getLong("id2")));
            }
            return pairs;
        }catch (SQLException e){
            throw new RepositoryException("Error loading the friendship pairs: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pair> findPairsInvolving(Collection<Long> userIds) {
        if(userIds == null){
            throw new IllegalArgumentException("userIds can't be null");
        }
        if(userIds.isEmpty()){
            return new ArrayList<>();
        }
        List<Pair> pairs = new ArrayList<>();
        String sql = "SELECT id1, id2 FROM friendships WHERE id1 = ANY(?) OR id2 = ANY(?)";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
            Array ids = connection.createArrayOf("bigint", userIds.toArray());
            statement.setArray(1, ids);
            statement.setArray(2, ids);
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    pairs.add(new Pair(resultSet.getLong("id1"), resultSet.getLong("id2")));
                }
            }
            return pairs;
        }catch(SQLException e){
            throw new RepositoryException("Error loading the friendships of the users: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LocalDateTime> findDatesByUser(Long userId) {
        if(userId == null){
            throw new IllegalArgumentException("userId can't be null");
        }
        List<LocalDateTime> dates = new ArrayList<>();
        String sql = "SELECT friends_from FROM friendships WHERE id1 = ? OR id2 = ?";
        try(Connection connection = DriverManager.getConnection(url, user, password);
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    dates.add(resultSet.getTimestamp("friends_from").toLocalDateTime());
                }
            }
            return dates;
        }catch (SQLException e){
            throw new RepositoryException("Error loading the friendship dates: " + e.getMessage(), e);
        }
    }
}
