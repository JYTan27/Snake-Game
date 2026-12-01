package com.comp2042;

import com.comp2042.view.ViewManager;
import com.comp2042.service.audio.BackgroundMusic;
import com.comp2042.service.audio.JavaFxSoundService;
import com.comp2042.service.audio.SoundService;
import com.comp2042.service.leaderboard.LeaderboardService;
import com.comp2042.service.leaderboard.XmlLeaderboardRepository;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Starts the JavaFX application and provides its shared services to the view manager.
 * Owns the soundtrack and sound effects for the life of the application.
 */
public class Main extends Application {
    /** Application-wide view manager made available to FXML controllers after startup. */
    private static ViewManager viewManager;
    /** Sound service owned by this application instance and closed at shutdown. */
    private SoundService sounds;
    /** Run history and its disk writer, closed after the active run is finalised. */
    private LeaderboardService leaderboards;
    /** Soundtrack shared by the main menu and related screens. */
    private final BackgroundMusic backgroundMusic = new BackgroundMusic();

    /** Creates the application instance; shared services are initialised by JavaFX startup. */
    public Main() {}

    /**
     * Initialises application resources and shows the menu on the JavaFX application thread.
     *
     * @param primaryStage the single application stage supplied by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        // Load the fonts programmatically to bypass the CSS path bug
        Font.loadFont(getClass().getResourceAsStream("/com/comp2042/fonts/SFPixelate.ttf"), 14);
        Font.loadFont(getClass().getResourceAsStream("/com/comp2042/fonts/SFPixelateShaded-Bold.ttf"), 14);

        sounds = new JavaFxSoundService();
        // Load the saved run history once and share it with every screen.
        leaderboards = new LeaderboardService(new XmlLeaderboardRepository(XmlLeaderboardRepository.defaultPath()));
        viewManager = new ViewManager(primaryStage, sounds, backgroundMusic, leaderboards);
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX application lifecycle.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /** Finalises any active run, releases audio resources, and drains pending leaderboard saves. */
    @Override
    public void stop() {
        try (LeaderboardService history = leaderboards; SoundService effects = sounds; BackgroundMusic music = backgroundMusic) {
            if (viewManager != null) viewManager.close();
        }
    }

    /**
     * Returns the shared view manager, or {@code null} before startup creates it.
     *
     * @return the shared view manager, or {@code null} before startup creates it
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
