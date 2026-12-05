package game.gui;

import java.io.File;
import java.net.URL;

import game.engine.Game;
import game.engine.Role;
import game.gui.view.CountdownView;
import game.gui.view.GameView;
import game.gui.view.IntroView;
import game.gui.view.StartView;
import game.gui.view.WinView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;
    private MediaPlayer boardMusicPlayer;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("DoorDasH: Scare vs Laugh Touchdown");
        primaryStage.setFullScreenExitHint("");
        showIntroScene();
        primaryStage.show();
    }

    private void applyScene(Scene scene) {
        boolean wasFullScreen = primaryStage.isFullScreen();
        primaryStage.setScene(scene);
        primaryStage.setFullScreenExitHint("");
        primaryStage.setFullScreen(wasFullScreen);
    }

    public void showIntroScene() {
        stopBoardMusic();

        IntroView introView = new IntroView(this);
        Scene scene = new Scene(introView.getRoot(), 1400, 900);
        scene.setFill(Color.web("#2a1145"));
        applyScene(scene);
    }

    public void showStartScene() {
        stopBoardMusic();

        StartView startView = new StartView(this);
        Scene scene = new Scene(startView.getRoot(), 1400, 900);
        scene.setFill(Color.web("#2a1145"));
        applyScene(scene);
    }

    public void showCountdownScene(Role selectedRole) {
        stopBoardMusic();

        CountdownView countdownView = new CountdownView(this, selectedRole);
        Scene scene = new Scene(countdownView.getRoot(), 1400, 900);
        scene.setFill(Color.web("#2a1145"));
        applyScene(scene);
    }

    public void showGameScene(Role selectedRole) {
        try {
            Game game = new Game(selectedRole);
            GameView gameView = new GameView(this, game);
            Scene scene = new Scene(gameView.getRoot(), 1400, 900);
            scene.setFill(Color.web("#2a1145"));
            applyScene(scene);

            playBoardMusic();
        } catch (Exception e) {
            DialogUtil.showError("Failed to start game", e.getMessage());
        }
    }

    public void showWinScene(Game game) {
        stopBoardMusic();

        WinView winView = new WinView(this, game);
        Scene scene = new Scene(winView.getRoot(), 1400, 900);
        scene.setFill(Color.web("#2a1145"));
        applyScene(scene);
    }

    private String loadAudioPath(String relativePath) {
        try {
            URL classpathUrl = getClass().getClassLoader().getResource(relativePath);
            if (classpathUrl != null) {
                return classpathUrl.toExternalForm();
            }

            File file = new File("src/" + relativePath);
            if (file.exists()) {
                return file.toURI().toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void playBoardMusic() {
        try {
            stopBoardMusic();

            String audioPath = loadAudioPath("assets/audio/game music.MP3");
            if (audioPath == null) {
                System.out.println("Board music not found: assets/audio/game music.MP3");
                return;
            }

            boardMusicPlayer = new MediaPlayer(new Media(audioPath));
            boardMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            boardMusicPlayer.setVolume(0.38);
            boardMusicPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopBoardMusic() {
        if (boardMusicPlayer != null) {
            try {
                boardMusicPlayer.stop();
                boardMusicPlayer.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
            boardMusicPlayer = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}