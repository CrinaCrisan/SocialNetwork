package controller;

import domain.User;
import dto.report.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Duration;
import repository.RepositoryException;
import service.ReportService;
import service.ServiceException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import java.util.stream.Collectors;

/**
 * Controller of the reports window: one tab for each report, all of them
 * computed for the current user.
 */
public class ReportsController {
    @FXML private Label titleLabel;
    @FXML private TabPane tabPane;
    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private TableView<HistoryEntry> historyTable;
    @FXML private TableColumn<HistoryEntry, String> historyDateColumn;
    @FXML private TableColumn<HistoryEntry, String> historyTypeColumn;
    @FXML private TableColumn<HistoryEntry, String> historyUserColumn;
    @FXML private TableColumn<HistoryEntry, String> historyStatusColumn;
    @FXML private Spinner<Integer> topSpinner;
    @FXML private TableView<UserStat> topTable;
    @FXML private TableColumn<UserStat, Integer> topRankColumn;
    @FXML private TableColumn<UserStat, String> topUserColumn;
    @FXML private TableColumn<UserStat, Long> topFriendsColumn;
    @FXML private TableView<Suggestion> suggestionsTable;
    @FXML private TableColumn<Suggestion, String> suggestionUserColumn;
    @FXML private TableColumn<Suggestion, Long> suggestionCommonColumn;
    @FXML private Tab statsTab;
    @FXML private PieChart statusChart;
    @FXML private BarChart<String, Number> monthChart;

    private final PauseTransition topDelay = new PauseTransition(Duration.millis(300));
    private Task<List<UserStat>> topTask;
    private Task<List<HistoryEntry>> historyTask;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


    private ReportService reportService;
    private User currentUser;

    /**
     * Connects the controller to the service and to the current user.
     *
     * @param reportService the service that computes the reports
     * @param currentUser   the user whose window this is
     */
    public void setData(ReportService reportService, User currentUser){
        this.reportService = reportService;
        this.currentUser = currentUser;
        titleLabel.setText("Reports: " + currentUser.getFirstName() + " " +currentUser.getLastName());
        loadHistory(false);
        loadTop();
        loadSuggestions();
    }

    @FXML
    private void initialize(){
        toPicker.setValue(LocalDate.now());
        fromPicker.setValue(LocalDate.now().minusMonths(1));
        fromPicker.valueProperty().addListener((obs, oldValue, newValue) -> onPeriodChanged());
        toPicker.valueProperty().addListener((obs, oldValue, newValue) -> onPeriodChanged());
        historyDateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().date().format(DATE_TIME)));
        historyTypeColumn.setCellValueFactory(data -> new SimpleStringProperty(typeText(data.getValue().type())));
        historyUserColumn.setCellValueFactory(data -> {
            User other = data.getValue().otherUser();
            return new SimpleStringProperty(other == null ? "?" : other.getFirstName() + " " + other.getLastName());
        });
        historyStatusColumn.setCellValueFactory(data -> {
            var status = data.getValue().status();
            return new SimpleStringProperty(status == null ? "-" : status.name());
        });
        topSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 5));

        topRankColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(topTable.getItems().indexOf(data.getValue()) + 1));
        topUserColumn.setCellValueFactory(data -> {
            User u = data.getValue().user();
            return new SimpleStringProperty(u.getFirstName() + " " + u.getLastName());
        });
        topFriendsColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().friendCount()));

        topDelay.setOnFinished(e -> loadTop());
        topSpinner.valueProperty().addListener((obs, oldValue, newValue) -> topDelay.playFromStart());

        // when the user types a number and leaves the field, the value is committed too
        topSpinner.getEditor().focusedProperty().addListener((obs, was, isFocused) -> {
            if (!isFocused) commitSpinnerText();
        });

        suggestionUserColumn.setCellValueFactory(data -> {
            User u = data.getValue().user();
            return new SimpleStringProperty(u.getFirstName() + " " + u.getLastName());
        });
        suggestionCommonColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().commonFriends()));

        statsTab.setOnSelectionChanged(e -> {
            if (statsTab.isSelected() && reportService != null)
                loadStats();
        });

    }

    private void onPeriodChanged() {
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();
        if (from == null || to == null) {
            Platform.runLater(() ->
                    MessageAlert.showError(fromPicker, "Invalid period", "Choose both dates"));
            return;
        }
        if (from.isAfter(to)) {
            Platform.runLater(() ->
                    MessageAlert.showError(fromPicker, "Invalid period",
                            "The start date must not be after the end date"));
            return;
        }
        loadHistory(true);
    }

    private void loadHistory(boolean alertIfEmpty) {
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();

        if (historyTask != null)
            historyTask.cancel();

        Task<List<HistoryEntry>> task = new Task<>() {
            @Override
            protected List<HistoryEntry> call() {
                return reportService.history(currentUser.getId(), from, to);
            }
        };
        historyTask = task;
        task.setOnSucceeded(e -> {
            if (task != historyTask) return;
            List<HistoryEntry> entries = task.getValue();
            historyTable.setItems(FXCollections.observableArrayList(entries));
            if (entries.isEmpty() && alertIfEmpty)
                MessageAlert.showInfo(historyTable, "No activity", "There is no activity in this period");
        });
        task.setOnFailed(e -> {
            if (task != historyTask) return;
            Throwable error = task.getException();
            MessageAlert.showError(historyTable, "History failed",
                    error instanceof ServiceException || error instanceof RepositoryException
                            || error instanceof IllegalArgumentException
                            ? error.getMessage() : String.valueOf(error));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private static String typeText(HistoryType type) {
        return switch (type) {
            case FRIENDSHIP -> "Friendship created";
            case REQUEST_SENT -> "Request sent";
            case REQUEST_RECEIVED -> "Request received";
        };
    }

    /** Forces the spinner to read the typed text; invalid text goes back to the last valid value. */
    private void commitSpinnerText() {
        try {
            int typed = Integer.parseInt(topSpinner.getEditor().getText().trim());
            topSpinner.getValueFactory().setValue(typed);
            topSpinner.getEditor().setText(String.valueOf(topSpinner.getValue()));
        } catch (NumberFormatException e) {
            topSpinner.getEditor().setText(String.valueOf(topSpinner.getValue()));
            MessageAlert.showError(topSpinner, "Invalid number", "N must be a whole number");
        }
    }

    private void loadTop() {
        Integer n = topSpinner.getValue();
        if (n == null || n <= 0)
            return;

        if (topTask != null)
            topTask.cancel();

        Task<List<UserStat>> task = new Task<>() {
            @Override
            protected List<UserStat> call() {
                return reportService.topByFriends(n);
            }
        };
        topTask = task;
        task.setOnSucceeded(e -> {
            if (task != topTask) return;
            topTable.setItems(FXCollections.observableArrayList(task.getValue()));
        });
        task.setOnFailed(e -> {
            if (task != topTask) return;
            Throwable error = task.getException();
            MessageAlert.showError(topTable, "Top failed",
                    error instanceof ServiceException || error instanceof RepositoryException
                            || error instanceof IllegalArgumentException
                            ? error.getMessage() : String.valueOf(error));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadSuggestions() {
        Task<List<Suggestion>> task = new Task<>() {
            @Override
            protected List<Suggestion> call() {
                return reportService.suggestions(currentUser.getId());
            }
        };
        task.setOnSucceeded(e ->
                suggestionsTable.setItems(FXCollections.observableArrayList(task.getValue())));
        task.setOnFailed(e -> {
            Throwable error = task.getException();
            MessageAlert.showError(suggestionsTable, "Suggestions failed",
                    error instanceof ServiceException || error instanceof RepositoryException
                            || error instanceof IllegalArgumentException
                            ? error.getMessage() : String.valueOf(error));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadStats() {
        Task<StatsReport> task = new Task<>() {
            @Override
            protected StatsReport call() {
                return reportService.statistics(currentUser.getId());
            }
        };
        task.setOnSucceeded(e -> {
            StatsReport report = task.getValue();

            statusChart.setData(FXCollections.observableArrayList(
                    report.byStatus().stream()
                            .filter(s -> s.count() > 0)
                            .map(s -> new PieChart.Data(s.status() + " (" + s.count() + ")", s.count()))
                            .collect(Collectors.toList())));

            long totalRequests = report.byStatus().stream().mapToLong(StatusCount::count).sum();
            statusChart.setTitle(totalRequests == 0 ? "No requests" : "Requests by status");

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().addAll(report.friendshipsByMonth().stream()
                    .map(m -> new XYChart.Data<String, Number>(m.month().toString(), m.count()))
                    .collect(Collectors.toList()));
            monthChart.getData().setAll(List.of(series));

            if (report.isEmpty())
                MessageAlert.showInfo(statsTab.getTabPane(), "No data",
                        "This user has no requests and no friendships");
        });
        task.setOnFailed(e -> {
            Throwable error = task.getException();
            MessageAlert.showError(statsTab.getTabPane(), "Statistics failed",
                    error instanceof ServiceException || error instanceof RepositoryException
                            || error instanceof IllegalArgumentException
                            ? error.getMessage() : String.valueOf(error));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


}
