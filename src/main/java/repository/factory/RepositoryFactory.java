package repository.factory;

import domain.*;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.Repository;
import repository.RepositoryException;
import repository.db.FriendRequestDbRepository;
import repository.db.FriendshipDbRepository;
import repository.db.UserDbRepository;
import repository.file.FileRepository;
import repository.file.LineConverters;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Simple Factory that creates the repositories. It is the only class that
 * knows the concrete repository classes. The persistence type and its
 * parameters are read from the given properties.
 */
public class RepositoryFactory {
    private final Properties properties;
    private final RepositoryType type;
    private final List<String> loadWarnings = new ArrayList<>();
    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userCreators =
            new EnumMap<>(RepositoryType.class);
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Pair, Friendship>>> friendshipCreators =
            new EnumMap<>(RepositoryType.class);


    /**
     * Creates the factory and reads the persistence type.
     *
     * @param properties the loaded configuration
     * @throws RepositoryException if {@code repository.type} is missing or unknown
     */
    public RepositoryFactory(Properties properties){
        this.properties = properties;
        this.type = type();

        userCreators.put(RepositoryType.MEMORY, InMemoryRepository::new);
        userCreators.put(RepositoryType.FILE, v-> fileRepository(v, "file.users", "users",
                LineConverters::userFromLine, LineConverters::userToLine));
        userCreators.put(RepositoryType.DATABASE, v-> new UserDbRepository(v, property("db.url"),
                property("db.user"), property("db.password")));

        friendshipCreators.put(RepositoryType.MEMORY, InMemoryRepository::new);
        friendshipCreators.put(RepositoryType.FILE, v->fileRepository(v, "file.friendships", "friendships",
                LineConverters::friendshipFromLine, LineConverters::friendshipToLine));
        friendshipCreators.put(RepositoryType.DATABASE, v->new FriendshipDbRepository(v, property("db.url"),
                property("db.user"), property("db.password")));
    }


    /**
     * Reads {@code repository.type} and finds the matching {@link RepositoryType}
     * (case insensitive).
     *
     * @return the configured type
     * @throws RepositoryException if the property is missing or has an unknown value
     */
    private RepositoryType type() {
        String value = properties.getProperty("repository.type");
        if(value == null || value.isBlank())
            throw new IllegalArgumentException("'repository.type' is missing from config.properties");
        return Arrays.stream(RepositoryType.values())
                .filter( t-> t.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new RepositoryException("Factory error: Unknown value for repository.type: " + value));
    }

    /**
     * Returns the value of a configuration property.
     *
     * @param key the name of the property
     * @return the value, without spaces at the ends
     * @throws RepositoryException if the property is missing or empty
     */

    public String property(String key){
        return Optional.ofNullable(properties.getProperty(key))
                .filter(value -> !value.isBlank())
                .map(String::trim)
                .orElseThrow(() -> new RepositoryException(
                        "Factory error: Property missing " + key + " from config.properties "));
    }

    /**
     * Creates the repository of users, for the configured persistence type.
     * For files, the data is also loaded.
     *
     * @param validator the validator used by the repository
     * @return the repository of users
     * @throws RepositoryException if a property is missing or the file can't be read
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator){
        return userCreators.get(type).apply(validator);
    }


    /**
     * Creates the repository of friendships, for the configured persistence type.
     * For files, the data is also loaded.
     *
     * @param validator the validator used by the repository
     * @return the repository of friendships
     * @throws RepositoryException if a property is missing or the file can't be read
     */
    public Repository<Pair, Friendship> createFriendshipRepository(Validator<Friendship> validator){
        return friendshipCreators.get(type).apply(validator);
    }


    /**
     * Creates the repository of friend requests. Requests are stored only in the database.
     *
     * @param validator the validator used by the repository
     * @return the repository of friend requests
     * @throws RepositoryException if the type is not DATABASE or a property is missing
     */
    public Repository<Long, FriendRequest> createFriendRequestRepository(Validator<FriendRequest> validator){
        if(type != RepositoryType.DATABASE)
            throw new RepositoryException("Friend requests need repository.type=DATABASE");
        return new FriendRequestDbRepository(validator, property("db.url"),
                property("db.user"), property("db.password"));
    }


    /**
     * Creates a file repository and loads its data.
     *
     * @param validator    the validator used by the repository
     * @param fileProperty the key from config.properties that holds the file path
     * @param name         a short name used in the load warnings (e.g. "users")
     * @param lineToEntity converts a line of the file into an entity
     * @param entityToLine converts an entity into a line of the file
     * @param <ID>         the type of the entity id
     * @param <E>          the type of the stored entity
     * @return the loaded repository
     * @throws RepositoryException if the property is missing or the file can't be read
     */
    private<ID, E extends Entity<ID>> Repository<ID, E> fileRepository(
        Validator<E> validator, String fileProperty, String name,
        Function<String, E> lineToEntity, Function<E, String> entityToLine){
        FileRepository<ID, E> repo = new FileRepository<>(validator, property(fileProperty),
                lineToEntity, entityToLine);
        load(repo, name);
        return repo;
    }



    // <?,?> the method works for every type of repo
    private void load(FileRepository<?,?> repo, String name){
        repo.load();
        loadWarnings.addAll(repo.getLoadErrors().stream()
                .map(error -> name +" file: " + error)
                .collect(Collectors.toList()));
    }


    /**
     * Returns the problems found while loading the files, one message for each
     * ignored line.
     *
     * @return an unmodifiable list of messages, empty if there were no problems
     */
    public List<String> getLoadWarnings() {
        return List.copyOf(loadWarnings);
    }
}
