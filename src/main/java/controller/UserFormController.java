package controller;

import domain.Network;
import domain.User;
import domain.validators.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.NetworkService;
import service.ServiceException;

/**
 * Form used both for adding (user == null) and updating a user.
 * The id is never editable: it is generated on add and kept on update.
 */
public class UserFormController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;

    private NetworkService service;
    private User user;

    /**
     * Connects the form to the service and fills the fields when editing.
     *
     * @param service the service of users and friendships
     * @param user    the user to edit, or {@code null} to add a new one
     */
    public void setService(NetworkService service, User user){
        this.service = service;
        this.user = user;
        if(user != null){
            firstNameField.setText(user.getFirstName());
            lastNameField.setText((user.getLastName()));
        }
    }

    @FXML
    private void onSave(){
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        try{
            User result = user == null
                    ? service.addUser(firstName, lastName)
                    : service.updateUser(user.getId(),firstName, lastName);
            MessageAlert.showInfo(firstNameField, user == null ? "User saved" : "Users updated",
                    result.getFirstName() + " " + result.getLastName() + " was "+
                            (user == null ? "saved" : "updated") + " (id " + result.getId() + ").");
            close();
        }catch (ValidationException e){
            MessageAlert.showError(firstNameField, "Invalid user", e.getMessage());
        }catch(ServiceException | RepositoryException| IllegalArgumentException e){
            MessageAlert.showError(firstNameField, "Save failed", e.getMessage());
        }
    }

    @FXML
    private void onCancel(){
        close();
    }

    private void close(){
        ((Stage) firstNameField.getScene().getWindow()).close();
    }
}
