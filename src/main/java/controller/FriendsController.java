package controller;

import domain.FriendRequest;
import domain.RequestStatus;
import domain.User;
import domain.validators.ValidationException;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import repository.Repository;
import repository.RepositoryException;
import service.FriendRequestService;
import service.NetworkService;
import service.ServiceException;
import util.observer.Observer;
import util.paging.Page;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendsController implements Observer {
    @FXML private Label titleLabel;
    @FXML private TableView<User> friendsTable;
    @FXML private TableColumn<User, String> friendFirstNameColumn;
    @FXML private TableColumn<User, String> friendLastNameColumn;
    @FXML private Button friendsPreviousButton;
    @FXML private Button friendsNextButton;
    @FXML private Label friendsPageLabel;
    @FXML private TableView<FriendRequest> requestTable;
    @FXML private TableColumn<FriendRequest, String> fromColumn;
    @FXML private TableColumn<FriendRequest, RequestStatus> statusColumn;
    @FXML private TableColumn<FriendRequest, LocalDateTime> dateColumn;
    @FXML private Button requestsPreviousButton;
    @FXML private Button requestsNextButton;
    @FXML private Label requestsPageLabel;
    @FXML private Button approveButton;
    @FXML private Button rejectButton;
    @FXML private ComboBox<User> usersBox;
    @FXML private Button sendButton;

    private NetworkService networkService;
    private FriendRequestService requestService;
    private User currentUser;
    private int pageSize;
    private int friendsPage = 0;
    private int requestsPage = 0;
    private final Map<Long, String> senderNames = new HashMap<>();

    /**
     * Connects the controller to the services, registers it as an observer
     * and loads the data of the current user.
     *
     * @param networkService the service of users and friendships
     * @param requestService the service of friend requests
     * @param currentUser    the user whose window this is
     * @param pageSize       the number of rows on a page
     */
    public void setData(NetworkService networkService, FriendRequestService requestService,
                        User currentUser, int pageSize){
        this.networkService = networkService;
        this.requestService = requestService;
        this.currentUser = currentUser;
        this.pageSize = pageSize;
        titleLabel.setText(currentUser.getFirstName() + " " + currentUser.getLastName());
        networkService.addObserver(this);
        requestService.addObserver(this);
        loadAll();
    }

    /**
     * Stops listening to the services. Called when the window is closed.
     */
    public void detach(){
        networkService.removeObserver(this);
        requestService.removeObserver(this);
    }

    @FXML
    private void initialize(){
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        fromColumn.setCellValueFactory(data->
                new SimpleStringProperty(senderNames.getOrDefault(data.getValue().getFrom(), "?")));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        var cannotAnswer = Bindings.createBooleanBinding(()->{
            FriendRequest r = requestTable.getSelectionModel().getSelectedItem();
            return r == null || r.getStatus() != RequestStatus.PENDING;
        }, requestTable.getSelectionModel().selectedItemProperty());
        approveButton.disableProperty().bind(cannotAnswer);
        rejectButton.disableProperty().bind(cannotAnswer);

        sendButton.disableProperty().bind(usersBox.valueProperty().isNull());
        usersBox.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User u) {
                return u == null ? "" : u.getFirstName() + " "+ u.getLastName();
            }

            @Override
            public User fromString(String s) {
                return null;
            }
        });
    }


    /**
     * Controller of the window of the current user: shows his friends and the
     * requests he received (both page by page), lets him answer a request and
     * send a new one. It is an {@link Observer}, so the tables are reloaded
     * after every change made through the services.
     */
    @Override
    public void update() {
        loadAll();
    }

    @FXML
    private void onFriendsPrevious(){
        friendsPage --;
        loadFriends();
    }

    @FXML
    private void onFriendsNext(){
        friendsPage ++;
        loadFriends();
    }

    @FXML
    private void onRequestsPrevious(){
        requestsPage --;
        loadRequests();
    }

    @FXML
    private void onRequestsNext(){
        requestsPage ++;
        loadRequests();
    }


    @FXML
    private void onSend(){
        User receiver = usersBox.getValue();
        if(receiver == null)
            return;
        try{
            requestService.sendRequest(currentUser.getId(), receiver.getId());
            MessageAlert.showInfo(sendButton, "Request sent",
                    "Request sent to "+receiver.getFirstName() + " " + receiver.getLastName());
        }catch (ValidationException e) {
            MessageAlert.showError(sendButton, "Invalid request", e.getMessage());
        } catch (ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showError(sendButton, "Request failed", e.getMessage());
        }
    }

    @FXML
    private void onApprove(){
        answer(true);
    }

    @FXML
    private void onReject(){
        answer(false);
    }

    private void answer(boolean approve){
        FriendRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if(selected == null)
            return;
        try{
            if(approve)
                requestService.approve(selected.getId(), currentUser.getId());
            else
                requestService.reject(selected.getId(), currentUser.getId());
        }catch (ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showError(requestTable, "Answer failed", e.getMessage());
        }
    }

    private void loadAll(){
        loadFriends();
        loadRequests();
        loadUserBox();
    }

    private void loadFriends(){
        int totalPages = 1;
        try{
            Page<User> page = networkService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
            totalPages = Math.max(1, networkService.numberOfPages(page.getTotalNumberOfElements(), pageSize));
            if(friendsPage >= totalPages){
                friendsPage = totalPages - 1;
                page = networkService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
            }
            List<User> friends = new ArrayList<>();
            page.getElementsOnPage().forEach(friends::add);
            friendsTable.setItems(FXCollections.observableList(friends));
            friendsTable.refresh();
        }catch (ServiceException | RepositoryException | IllegalArgumentException e){
            MessageAlert.showError(friendsTable, "Error", "Error while loading friends: " + e.getMessage());
        }
        friendsPageLabel.setText("Page " +(friendsPage+1) + " of " + totalPages);
        friendsPreviousButton.setDisable(friendsPage == 0);
        friendsNextButton.setDisable(friendsPage >= totalPages - 1);
    }


    private void loadRequests() {
        int totalPages = 1;
        try{
            Page<FriendRequest> page = requestService.getReceivedOnPage(currentUser.getId(), requestsPage, pageSize);
            totalPages = Math.max(1, networkService.numberOfPages(page.getTotalNumberOfElements(), pageSize));
            if(requestsPage >= totalPages){
                requestsPage = totalPages - 1;
                page = requestService.getReceivedOnPage(currentUser.getId(), requestsPage, pageSize);
            }
            List<FriendRequest> received = new ArrayList<>();
            page.getElementsOnPage().forEach(received::add);
            senderNames.clear();
            for(FriendRequest r: received){
                User sender = networkService.getUser(r.getFrom());
                senderNames.put(r.getFrom(), sender.getFirstName()+" "+sender.getLastName());
            }
            requestTable.setItems(FXCollections.observableList(received));
            requestTable.refresh();
        }catch (ServiceException | RepositoryException | IllegalArgumentException e){
            MessageAlert.showError(requestTable, "Error", "Error while loading requests: " + e.getMessage());
        }
        requestsPageLabel.setText("Page " +(requestsPage+1) + " of " + totalPages);
        requestsPreviousButton.setDisable(requestsPage == 0);
        requestsNextButton.setDisable(requestsPage >= totalPages - 1);
    }

    private void loadUserBox(){
        try{
            List<User> others = new ArrayList<>(networkService.getUsers());
            others.removeIf(u->u.getId().equals(currentUser.getId()));
            usersBox.getItems().setAll(others);
        }catch(RepositoryException e){
            MessageAlert.showError(usersBox, "Error", "Error while loading users: " + e.getMessage());
        }
    }

}
