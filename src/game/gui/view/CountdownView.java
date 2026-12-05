package game.gui.view;

import java.io.File;
import java.net.URL;

import game.engine.Role;
import game.gui.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class CountdownView {

    private StackPane root;
    private Label countLabel;
    private Label subtitleLabel;
    private Circle glowCircle;

    private MainApp app;
    private Role selectedRole;
    private int currentCount = 3;

    private MediaPlayer countdownPlayer;

    public CountdownView(MainApp app, Role selectedRole) {
        this.app = app;
        this.selectedRole = selectedRole;

        root = new StackPane();
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #2a1145;");

        Color accent = selectedRole == Role.LAUGHER
                ? Color.web("#76FFF0")
                : Color.web("#FF7BEA");

        glowCircle = new Circle(170);
        glowCircle.setFill(accent.deriveColor(0, 1, 1, 0.18));
        glowCircle.setStyle("-fx-effect: dropshadow(gaussian, rgba(118,255,240,0.45), 60, 0.7, 0, 0);");

        if (selectedRole == Role.SCARER) {
            glowCircle.setStyle("-fx-effect: dropshadow(gaussian, rgba(255,123,234,0.45), 60, 0.7, 0, 0);");
        }

        countLabel = new Label("3");
        countLabel.setTextFill(Color.web("#FFF2DA"));
        countLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 160));
        countLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 18, 0.6, 0, 4);");

        subtitleLabel = new Label(selectedRole == Role.LAUGHER ? "Laughter Door Selected" : "Scarer Door Selected");
        subtitleLabel.setTextFill(accent);
        subtitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        subtitleLabel.setTranslateY(135);

        root.getChildren().addAll(glowCircle, countLabel, subtitleLabel);

        playEnterAnimation();
        playTickSound();
        startCountdown();
    }

    private void playEnterAnimation() {
        root.setOpacity(0);

        FadeTransition fade = new FadeTransition(Duration.millis(300), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    private void startCountdown() {
        playCountPulse();

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateCount()),
                new KeyFrame(Duration.seconds(2), e -> updateCount()),
                new KeyFrame(Duration.seconds(3), e -> updateCount())
        );
        timeline.play();
    }

    private void updateCount() {
        currentCount--;

        if (currentCount > 0) {
            countLabel.setText(String.valueOf(currentCount));
            playCountPulse();
            playTickSound();
        } else {
            countLabel.setText("GO!");
            subtitleLabel.setText("Enter the Game");
            playCountPulse();
            playGoSound();

            Timeline endTimeline = new Timeline(
                    new KeyFrame(Duration.seconds(0.85), e -> app.showGameScene(selectedRole))
            );
            endTimeline.play();
        }
    }

    private void playCountPulse() {
        countLabel.setScaleX(0.72);
        countLabel.setScaleY(0.72);
        countLabel.setOpacity(0.30);

        ScaleTransition scale = new ScaleTransition(Duration.millis(320), countLabel);
        scale.setFromX(0.72);
        scale.setFromY(0.72);
        scale.setToX(1.0);
        scale.setToY(1.0);

        FadeTransition fade = new FadeTransition(Duration.millis(320), countLabel);
        fade.setFromValue(0.30);
        fade.setToValue(1.0);

        glowCircle.setScaleX(0.90);
        glowCircle.setScaleY(0.90);

        ScaleTransition glowPulse = new ScaleTransition(Duration.millis(320), glowCircle);
        glowPulse.setFromX(0.90);
        glowPulse.setFromY(0.90);
        glowPulse.setToX(1.04);
        glowPulse.setToY(1.04);

        scale.play();
        fade.play();
        glowPulse.play();
    }

    private void playTickSound() {
        String audioPath = loadAudioPath("assets/audio/countdown.mp3");

        if (audioPath == null) {
            return;
        }

        try {
            if (countdownPlayer != null) {
                countdownPlayer.stop();
                countdownPlayer.dispose();
            }

            countdownPlayer = new MediaPlayer(new Media(audioPath));
            countdownPlayer.setVolume(0.75);

            // Tik part
            countdownPlayer.setStartTime(Duration.millis(0));
            countdownPlayer.setStopTime(Duration.millis(350));

            countdownPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playGoSound() {
        String audioPath = loadAudioPath("assets/audio/countdown.mp3");

        if (audioPath == null) {
            return;
        }

        try {
            if (countdownPlayer != null) {
                countdownPlayer.stop();
                countdownPlayer.dispose();
            }

            countdownPlayer = new MediaPlayer(new Media(audioPath));
            countdownPlayer.setVolume(0.75);

            // Peeeeep part
            countdownPlayer.setStartTime(Duration.millis(3500));
            countdownPlayer.setStopTime(Duration.millis(5000));

            countdownPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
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

    public Parent getRoot() {
        return root;
    }
}