package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.dto.MatchDto;
import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.model.MatchRow;
import g62415.prj4.BrawlArena.repository.MatchRepository;
import g62415.prj4.BrawlArena.repository.TeamRepository;
import g62415.prj4.BrawlArena.util.DatabaseService;
import g62415.prj4.BrawlArena.util.SceneManager;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Controller for managing and displaying match history in a table.
 * It loads match data from the database and formats it for the UI.
 */
public class MatchHistoryController {

    public ImageView backgroundImage;
    public Button btnRefresh;
    public Button btnBack;

    @FXML private AnchorPane rootPane;
    @FXML private TableView<MatchRow> recentMatchesTable;
    @FXML private TableColumn<MatchRow, String> colTeam1;
    @FXML private TableColumn<MatchRow, Integer> colScore1;
    @FXML private TableColumn<MatchRow, String> colTeam2;
    @FXML private TableColumn<MatchRow, Integer> colScore2;
    @FXML private TableColumn<MatchRow, String> colWinner;
    @FXML private TableColumn<MatchRow, String> colDate;

    private final MatchRepository matchRepository = new DatabaseService().getMatchRepository();
    private final TeamRepository teamRepository = new DatabaseService().getTeamRepository();

    /**
     * Called automatically after FXML loading. Initializes table and data.
     */
    @FXML
    private void initialize() {
        setupTableColumns();
        loadMatchData();
        fadeInContent();
    }

    /**
     * Configures table columns to display match data.
     * Includes styling the "winner" column for emphasis.
     */
    private void setupTableColumns() {
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTeam1.setCellValueFactory(new PropertyValueFactory<>("team1"));
        colScore1.setCellValueFactory(new PropertyValueFactory<>("score1"));
        colTeam2.setCellValueFactory(new PropertyValueFactory<>("team2"));
        colScore2.setCellValueFactory(new PropertyValueFactory<>("score2"));
        colWinner.setCellValueFactory(new PropertyValueFactory<>("winner"));

        // Custom style for the winner column (gold text and bold font)
        colWinner.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String winnerName, boolean empty) {
                super.updateItem(winnerName, empty);
                if (empty || winnerName == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(winnerName);
                    setStyle("-fx-text-fill: gold; -fx-font-weight: bold;");
                }
            }
        });

        // Automatically adjusts column widths to fit table
        recentMatchesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    /**
     * Loads match data from the repository and displays it in the table.
     * Matches are sorted from newest to oldest.
     */
    private void loadMatchData() {
        List<MatchDto> matchDtos = matchRepository.findAll();
        ObservableList<MatchRow> matchRows = FXCollections.observableArrayList();

        for (MatchDto dto : matchDtos) {
            Optional<TeamDto> team1Opt = teamRepository.findById(dto.team1Id());
            Optional<TeamDto> team2Opt = teamRepository.findById(dto.team2Id());
            Optional<TeamDto> winnerOpt = teamRepository.findById(dto.winnerId());

            if (team1Opt.isEmpty() || team2Opt.isEmpty()) continue;

            String name1 = team1Opt.get().name();
            String name2 = team2Opt.get().name();
            String winnerName = winnerOpt.map(TeamDto::name).orElse("N/A");

            MatchRow row = new MatchRow(
                    dto.date(),
                    name1,
                    dto.scoreTeam1(),
                    name2,
                    dto.scoreTeam2(),
                    winnerName
            );

            matchRows.add(row);
        }

        // Sort matches from most recent to oldest
        matchRows.sort(Comparator.comparing(MatchRow::getDate).reversed());
        recentMatchesTable.setItems(matchRows);
    }

    /**
     * Navigates back to the main menu when the back button is clicked.
     */
    @FXML
    private void goBack() {
        SceneManager.switchScene("Menu.fxml");
    }

    /**
     * Adds a fade-in animation to the match table for visual effect.
     */
    private void fadeInContent() {
        FadeTransition fade = new FadeTransition(Duration.millis(400), recentMatchesTable);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}
