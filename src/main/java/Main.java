import domain.Friendship;
import domain.Pair;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactory;
import service.NetworkService;
import service.ServiceException;
import ui.ConsoleUI;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Entry point of the application. It reads the configuration, creates the
 * repositories through the factory and starts the console interface.
 */
public class Main {

    /**
     * Starts the application. Startup errors (bad configuration, unreadable
     * files, unimplemented repositories) are printed and the program stops.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        try {
            Properties properties = loadConfiguration("/config.properties");
            RepositoryFactory factory = new RepositoryFactory(properties);

            Validator<User> userValidator = new UserValidator().andThen(u->{
                if(u.getFirstName().equalsIgnoreCase(u.getLastName())){
                    throw new ValidationException("First name and last name can't be the same ");
                }
            });

            Repository<Long, User> userRepository = factory.createUserRepository(userValidator);
            Repository<Pair, Friendship> friendshipRepository = factory.createFriendshipRepository(new FriendshipValidator());

            List<String> orphanWarnings = findOrphanFriendships(userRepository, friendshipRepository);
            Stream.concat(factory.getLoadWarnings().stream(), orphanWarnings.stream())
                    .forEach(warning -> System.out.println("Warning: " + warning));
            NetworkService service = new NetworkService(userRepository, friendshipRepository);

            int pageSize = Integer.parseInt(factory.property("page.size"));
            ConsoleUI ui = new ConsoleUI(service, pageSize);
            ui.run();
        } catch (RepositoryException | ServiceException | UnsupportedOperationException e) {
            System.out.println("App can't start: " + e.getMessage());
            if (e.getCause() != null)
                System.out.println("Cause: " + e.getCause().getMessage());
        }
    }

    /**
     * Loads a properties file from the classpath.
     *
     * @param resource the path of the resource, e.g. {@code /config.properties}
     * @return the loaded properties
     * @throws RepositoryException if the file is missing or can't be read
     */
    private static Properties loadConfiguration(String resource) {
        Properties properties = new Properties();
        try (InputStream in = Main.class.getResourceAsStream(resource)) {
            if (in == null)
                throw new RepositoryException("Configuration file not found: " + resource);
            properties.load(in);
        } catch (IOException e) {
            throw new RepositoryException("Error reading the resource " + resource, e);
        }
        return properties;
    }


    /**
     * Finds the friendships that refer to a user that doesn't exist
     * (for example after the friendships file was edited by hand).
     * They are only reported, not deleted, so the data file is not rewritten
     * at startup. {@link domain.Network} ignores them anyway.
     *
     * @param users       the repository of users
     * @param friendships the repository of friendships
     * @return a message for each such friendship, empty if there is none
     */
    private static List<String> findOrphanFriendships(Repository<Long, User> users,
                                                      Repository<Pair, Friendship> friendships) {
        return friendships.findAll().stream()
                .filter(f -> users.findOne(f.getIdUser1()).isEmpty()
                        || users.findOne(f.getIdUser2()).isEmpty())
                .map(Friendship::getId)
                .map(id -> "friendship " + id + " refers to a user that doesn't exist, ignored")
                .collect(Collectors.toList());
    }
}