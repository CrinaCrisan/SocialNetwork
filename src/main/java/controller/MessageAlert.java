package controller;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Themed message boxes, owned by the window of the given node.
 */
public final class MessageAlert {
    private MessageAlert() {}

    private static Optional<ButtonType> show(Node owner, Alert.AlertType type, String header, String message, ButtonType... buttons){
        Alert alert = new Alert(type, message, buttons);
        alert.setHeaderText(header);
        alert.getDialogPane().getStyleClass()
                .add(MessageAlert.class.getResource("/view/style.css").toExternalForm());
        Window window = (owner == null || owner.getScene() == null) ? null : owner.getScene().getWindow();
        if(window != null)
            alert.initOwner(window);
        return alert.showAndWait();
    }

    /**
     * Shows an error message.
     *
     * @param owner   a node of the owner window (can be null)
     * @param header  the title of the message
     * @param message the text of the message
     */
    public static void showError(Node owner, String header, String message){
        show(owner, Alert.AlertType.ERROR, header, message);
    }

    /**
     * Shows an information message.
     *
     * @param owner   a node of the owner window (can be null)
     * @param header  the title of the message
     * @param message the text of the message
     */
    public static void showInfo(Node owner, String header, String message){
        show(owner, Alert.AlertType.INFORMATION, header, message);
    }


    /**
     * Asks the user to confirm an action.
     *
     * @param owner   a node of the owner window (can be null)
     * @param header  the title of the message
     * @param message the question
     * @return {@code true} if the user pressed Yes
     */
    public static boolean confirm(Node owner, String header, String message){
        return show(owner, Alert.AlertType.CONFIRMATION, header, message, ButtonType.YES, ButtonType.NO)
                .orElse(ButtonType.NO) == ButtonType.YES;
    }

}
