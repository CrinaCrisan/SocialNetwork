import controller.MessageAlert;
import controller.UserController;
import domain.*;
import domain.validators.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactory;
import service.FriendRequestService;
import service.NetworkService;
import service.ReportService;
import service.ServiceException;

import javax.swing.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * JavaFX application. It builds the repositories and the services and
 * gives the services to the controllers through setters.
 */
public class StartApplication extends Application {
    /**
     * Builds the services and opens the main window.
     *
     * @param stage the primary stage
     */
    @Override
    public void start(Stage stage) throws IOException{
        try{
            Properties properties = loadConfigurations("/config.properties");
            RepositoryFactory factory = new RepositoryFactory(properties);

            Validator<User> userValidator = new UserValidator().andThen(u->{
                if(u.getFirstName().equalsIgnoreCase(u.getLastName())){
                    throw new ValidationException("First name abd last name can't be the same");
                }
            });

            Repository<Long, User> users = factory.createUserRepository(userValidator);
            Repository<Pair, Friendship> friendships = factory.createFriendshipRepository(new FriendshipValidator());
            Repository<Long, FriendRequest> requests = factory.createFriendRequestRepository(new FriendRequestValidator());

            NetworkService networkService = new NetworkService(users, friendships);
            FriendRequestService friendRequestService =
                    new FriendRequestService(requests, users, networkService);
            ReportService reportService = new ReportService(users, friendships, requests);
            int pageSize = Integer.parseInt(factory.property("page.size"));

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/view/user-view.fxml"));
            stage.setScene(new Scene(loader.load()));
            UserController controller = loader.getController();
            controller.setServices(networkService, friendRequestService, reportService, pageSize);
            stage.setTitle("Social Network");
            stage.show();

        }catch (RepositoryException | ServiceException | IllegalArgumentException | IOException e){
            MessageAlert.showError(null, "App can't start", e.getMessage());
        }
    }


    /**
     * Loads a properties file from the classpath.
     *
     * @param resource the path of the resource, e.g. {@code /config.properties}
     * @return the loaded properties
     * @throws RepositoryException if the file is missing or can't be read
     */
    private static Properties loadConfigurations(String resource){
        Properties properties = new Properties();
        try(InputStream in = StartApplication.class.getResourceAsStream(resource)){
            if(in == null){
                throw new RepositoryException("Configuration file not found: " + resource);
            }
            properties.load(in);
        }catch(IOException e){
            throw new RepositoryException("Error reading the resource "+resource, e);
        }
        return properties;
    }
}
