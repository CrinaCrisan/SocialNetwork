package controller;

import domain.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.FriendRequestService;
import service.NetworkService;
import service.ReportService;
import service.ServiceException;
import util.observer.Observer;
import util.paging.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller of the main window: shows the users page by page and
 * deletes the selected user. It is an {@link Observer}, so the table
 * is reloaded after every change made through the services.
 */
public class UserController implements Observer {
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, Long> firstNameColumn;
    @FXML private TableColumn<User, Long> lastNameColumn;
    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private Button friendsButton;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    @FXML private Button reportsButton;

    private NetworkService networkService;
    private FriendRequestService requestService;
    private int pageSize;
    private int pageNumber = 0;
    private int totalPages = 1;
    private ReportService reportService;

    /**
     * Connects the controller to the services, registers it as an observer
     * and loads the first page.
     *
     * @param networkService the service of users and friendships
     * @param requestService the service of friend requests
     * @param reportService the service of reports
     * @param pageSize       the number of users on a page
     */
    public void setServices(NetworkService networkService, FriendRequestService requestService, ReportService reportService, int pageSize){
        this.networkService = networkService;
        this.requestService = requestService;
        this.reportService = reportService;
        this.pageSize = pageSize;
        networkService.addObserver(this);
        requestService.addObserver(this);
        loadPage();
    }

    @FXML
    private void initialize(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        var noSelection = userTable.getSelectionModel().selectedItemProperty().isNull();
        deleteButton.disableProperty().bind(noSelection);
        updateButton.disableProperty().bind(noSelection);
        friendsButton.disableProperty().bind(noSelection);
        reportsButton.disableProperty().bind(noSelection);
    }

    /**
     * Reloads the table after a change in the services.
     */
    @Override
    public void update(){
        loadPage();
    }

    @FXML
    private void onPrevious(){
        pageNumber --;
        loadPage();
    }

    @FXML
    private void onNext(){
        pageNumber ++;
        loadPage();
    }

    @FXML
    private void onAdd(){
        openForm(null, "Add user");
    }

    @FXML
    private void onUpdate(){
        User selected = userTable.getSelectionModel().getSelectedItem();
        if(selected != null)
            openForm(selected, "Update user");
    }

    /**
     * Opens the add/edit window and waits until it is closed.
     *
     * @param user  the user to edit, or {@code null} to add
     * @param title the title of the window
     */
    private void openForm(User user, String title){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/user-form-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UserFormController controller = loader.getController();
            controller.setService(networkService, user);
            Stage owner = (Stage) userTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
            MessageAlert.showError(userTable, "Error", "Cannot open the form: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        if (!MessageAlert.confirm(userTable, "Delete user",
                "Delete " + selected.getFirstName() + " " + selected.getLastName() + "?"))
            return;
        try {
            networkService.removeUser(selected.getId());
        } catch (ServiceException | RepositoryException | IllegalArgumentException e){
            MessageAlert.showError(userTable, "Delete failed", e.getMessage());
        }
    }

    private void loadPage(){
        try{
            Page<User> page = networkService.getUsersOnPage(pageNumber, pageSize);
            totalPages = Math.max(1, networkService.numberOfPages(page.getTotalNumberOfElements(), pageSize));
            if(pageNumber >= totalPages){
                pageNumber = totalPages - 1;
                page = networkService.getUsersOnPage(pageNumber, pageSize);
            }
            List<User> users = new ArrayList<>();
            page.getElementsOnPage().forEach(users::add);
            userTable.setItems(FXCollections.observableList(users));
            userTable.refresh();
        }catch (ServiceException | RepositoryException | IllegalArgumentException e){
            MessageAlert.showError(userTable, "Error", "Error while loading users: "+e.getMessage());
        }
        pageLabel.setText("Page " + (pageNumber + 1) + " of " + totalPages);
        previousButton.setDisable(pageNumber == 0);
        nextButton.setDisable(pageNumber >= totalPages - 1);
    }

    @FXML
    private void onFriends(){
        User selected = userTable.getSelectionModel().getSelectedItem();
        if(selected == null)
            return;
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/friends-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            FriendsController controller = loader.getController();
            controller.setData(networkService, requestService, selected, pageSize);
            dialog.setOnHidden(e->controller.detach());
            dialog.initOwner((Stage) userTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Friends and requests");
            dialog.showAndWait();
        }catch (IOException e) {
            MessageAlert.showError(userTable, "Error", "Cannot open the window: " + e.getMessage());
        }
    }

    @FXML
    private void onReports(){
        User selected = userTable.getSelectionModel().getSelectedItem();
        if(selected==null)
            return;
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/reports-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReportsController controller = loader.getController();
            controller.setData(reportService, selected);
            dialog.initOwner((Stage) userTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Reports");
            dialog.showAndWait();
        }catch (IOException e){
            MessageAlert.showError(userTable, "Error", "Cannot open the window: " + e);
        }
    }
}
