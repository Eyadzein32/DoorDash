package game.gui.view;

import java.io.File;
import java.net.URL;

import game.engine.Role;
import game.gui.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class StartView {

    private static final double BASE_WIDTH = 1400;
    private static final double BASE_HEIGHT = 900;

    private final MainApp app;
    private final Pane root;

    private ImageView backgroundView;

    private Image bothClosedImage;
    private Image leftOpenImage;
    private Image rightOpenImage;
    private Image bothOpenImage;

    private Rectangle leftHitbox;
    private Rectangle rightHitbox;

    private Rectangle leftGlow;
    private Rectangle rightGlow;

    private Label laugherLabel;
    private Label scarerLabel;

    private ProgressIndicator loadingIndicator;
    private Rectangle fadeOverlay;
    private Button mainMenuButton;

    private MediaPlayer selectionPlayer;
    private MediaPlayer glowPlayer;

    private boolean transitioning = false;

    public StartView(MainApp app) {
        this.app = app;

        root = new Pane();
        root.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        root.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        root.setStyle("-fx-background-color: #2a1145;");

        loadImages();

        backgroundView = new ImageView();
        backgroundView.setImage(bothClosedImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());

        Rectangle softTint = new Rectangle();
        softTint.widthProperty().bind(root.widthProperty());
        softTint.heightProperty().bind(root.heightProperty());
        softTint.setFill(Color.rgb(20, 5, 35, 0.05));
        softTint.setMouseTransparent(true);

        laugherLabel = createDoorLabel("LAUGHER");
        scarerLabel = createDoorLabel("SCARER");
        laugherLabel.setRotate(6);
        scarerLabel.setRotate(-7);

        leftGlow = createGlow();
        rightGlow = createGlow();

        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(60, 60);
        loadingIndicator.setVisible(false);
        loadingIndicator.setMouseTransparent(true);
        loadingIndicator.setStyle("-fx-progress-color: #76FFF0;");

        mainMenuButton = new Button("Main Menu");
        styleCornerButton(mainMenuButton);
        mainMenuButton.setOnAction(e -> animateBackToIntro());

        leftHitbox = new Rectangle();
        leftHitbox.setFill(Color.rgb(255, 0, 0, 0.001));

        rightHitbox = new Rectangle();
        rightHitbox.setFill(Color.rgb(0, 255, 0, 0.001));

        leftHitbox.setOnMouseEntered(e -> hoverLeft());
        rightHitbox.setOnMouseEntered(e -> hoverRight());

        leftHitbox.setOnMouseExited(e -> resetHover());
        rightHitbox.setOnMouseExited(e -> resetHover());

        leftHitbox.setOnMouseClicked(e -> clickLeft());
        rightHitbox.setOnMouseClicked(e -> clickRight());

        fadeOverlay = new Rectangle();
        fadeOverlay.widthProperty().bind(root.widthProperty());
        fadeOverlay.heightProperty().bind(root.heightProperty());
        fadeOverlay.setFill(Color.web("#2a1145"));
        fadeOverlay.setOpacity(0.0);
        fadeOverlay.setMouseTransparent(true);

        root.getChildren().addAll(
                backgroundView,
                softTint,
                leftGlow,
                rightGlow,
                laugherLabel,
                scarerLabel,
                loadingIndicator,
                leftHitbox,
                rightHitbox,
                mainMenuButton,
                fadeOverlay
        );

        root.widthProperty().addListener((obs, oldVal, newVal) -> layoutScene());
        root.heightProperty().addListener((obs, oldVal, newVal) -> layoutScene());
        layoutScene();
    }

    private void layoutScene() {
        double w = root.getWidth() <= 0 ? BASE_WIDTH : root.getWidth();
        double h = root.getHeight() <= 0 ? BASE_HEIGHT : root.getHeight();

        double leftX = w * 0.075;
        double leftY = h * 0.19;
        double leftW = w * 0.28;
        double leftH = h * 0.62;

        double rightX = w * 0.645;
        double rightY = h * 0.19;
        double rightW = w * 0.28;
        double rightH = h * 0.62;

        double glowW = leftW * 0.90;
        double glowH = leftH * 0.84;

        leftGlow.setWidth(glowW);
        leftGlow.setHeight(glowH);
        leftGlow.setLayoutX(leftX + leftW * 0.05);
        leftGlow.setLayoutY(leftY + leftH * 0.04);

        rightGlow.setWidth(glowW);
        rightGlow.setHeight(glowH);
        rightGlow.setLayoutX(rightX + rightW * 0.05);
        rightGlow.setLayoutY(rightY + rightH * 0.04);

        leftHitbox.setX(leftX);
        leftHitbox.setY(leftY);
        leftHitbox.setWidth(leftW);
        leftHitbox.setHeight(leftH);

        rightHitbox.setX(rightX);
        rightHitbox.setY(rightY);
        rightHitbox.setWidth(rightW);
        rightHitbox.setHeight(rightH);

        laugherLabel.setLayoutX(w * 0.1786);
        laugherLabel.setLayoutY(h * 0.2556);

        scarerLabel.setLayoutX(w * 0.7286);
        scarerLabel.setLayoutY(h * 0.2556);

        mainMenuButton.setLayoutX(w - 205);
        mainMenuButton.setLayoutY(28);

        if (loadingIndicator.isVisible()) {
            updateLoadingPosition(lastSelectedRole);
        }
    }

    private Role lastSelectedRole = null;

    private void hoverLeft() {
        if (transitioning) {
            return;
        }

        if (leftOpenImage != null) {
            backgroundView.setImage(leftOpenImage);
        }

        setGlow(leftGlow, true);
        setGlow(rightGlow, false);

        laugherLabel.setTextFill(Color.web("#76FFF0"));
        scarerLabel.setTextFill(Color.web("#FFF2DA"));

        animateLabel(laugherLabel);
        playGlowSound();
    }

    private void hoverRight() {
        if (transitioning) {
            return;
        }

        if (rightOpenImage != null) {
            backgroundView.setImage(rightOpenImage);
        }

        setGlow(leftGlow, false);
        setGlow(rightGlow, true);

        laugherLabel.setTextFill(Color.web("#FFF2DA"));
        scarerLabel.setTextFill(Color.web("#FF9BF1"));

        animateLabel(scarerLabel);
        playGlowSound();
    }

    private void resetHover() {
        if (transitioning) {
            return;
        }

        if (bothClosedImage != null) {
            backgroundView.setImage(bothClosedImage);
        }

        setGlow(leftGlow, false);
        setGlow(rightGlow, false);

        laugherLabel.setTextFill(Color.web("#FFF2DA"));
        scarerLabel.setTextFill(Color.web("#FFF2DA"));

        laugherLabel.setScaleX(1.0);
        laugherLabel.setScaleY(1.0);
        scarerLabel.setScaleX(1.0);
        scarerLabel.setScaleY(1.0);
    }

    private void clickLeft() {
        if (transitioning) {
            return;
        }

        transitioning = true;
        lastSelectedRole = Role.LAUGHER;

        if (leftOpenImage != null) {
            backgroundView.setImage(leftOpenImage);
        }

        setGlow(leftGlow, true);
        setGlow(rightGlow, false);

        showLoading(Role.LAUGHER);
        mainMenuButton.setDisable(true);

        playSoundThenTransition("assets/audio/Md7katy.mp3", Role.LAUGHER);
    }

    private void clickRight() {
        if (transitioning) {
            return;
        }

        transitioning = true;
        lastSelectedRole = Role.SCARER;

        if (rightOpenImage != null) {
            backgroundView.setImage(rightOpenImage);
        }

        setGlow(leftGlow, false);
        setGlow(rightGlow, true);

        showLoading(Role.SCARER);
        mainMenuButton.setDisable(true);

        playSoundThenTransition("assets/audio/m5wfaty.mp3", Role.SCARER);
    }

    private void playSoundThenTransition(String relativeAudioPath, Role role) {
        String audioPath = loadAudioPath(relativeAudioPath);

        if (audioPath == null) {
            animateThroughDoor(role);
            return;
        }

        try {
            if (selectionPlayer != null) {
                selectionPlayer.stop();
                selectionPlayer.dispose();
            }

            selectionPlayer = new MediaPlayer(new Media(audioPath));
            selectionPlayer.setVolume(1.0);

            selectionPlayer.setOnReady(selectionPlayer::play);
            selectionPlayer.setOnEndOfMedia(() -> animateThroughDoor(role));
            selectionPlayer.setOnError(() -> animateThroughDoor(role));

        } catch (Exception e) {
            e.printStackTrace();
            animateThroughDoor(role);
        }
    }

    private void playGlowSound() {
        String audioPath = loadAudioPath("assets/audio/glow.mp3");

        if (audioPath == null) {
            return;
        }

        try {
            if (glowPlayer != null) {
                glowPlayer.stop();
                glowPlayer.dispose();
            }

            glowPlayer = new MediaPlayer(new Media(audioPath));
            glowPlayer.setVolume(0.55);
            glowPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void animateThroughDoor(Role role) {
        if (bothOpenImage != null) {
            backgroundView.setImage(bothOpenImage);
        }

        double w = root.getWidth() <= 0 ? BASE_WIDTH : root.getWidth();
        double h = root.getHeight() <= 0 ? BASE_HEIGHT : root.getHeight();

        double targetX = role == Role.LAUGHER ? w * 0.215 : w * 0.785;
        double targetY = h * 0.56;

        double translateX = -2.3 * (targetX - w / 2.0);
        double translateY = -2.3 * (targetY - h / 2.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(700), root);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(2.3);
        scale.setToY(2.3);

        TranslateTransition move = new TranslateTransition(Duration.millis(700), root);
        move.setFromX(0);
        move.setFromY(0);
        move.setToX(translateX);
        move.setToY(translateY);

        FadeTransition fade = new FadeTransition(Duration.millis(700), fadeOverlay);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ParallelTransition transition = new ParallelTransition(scale, move, fade);
        transition.setOnFinished(e -> app.showCountdownScene(role));
        transition.play();
    }

    public void playEnterAnimation() {
        root.setOpacity(0);
        root.setScaleX(0.96);
        root.setScaleY(0.96);

        FadeTransition fade = new FadeTransition(Duration.millis(320), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(320), root);
        scale.setFromX(0.96);
        scale.setFromY(0.96);
        scale.setToX(1.0);
        scale.setToY(1.0);

        fade.play();
        scale.play();
    }

    private void animateBackToIntro() {
        if (transitioning) {
            return;
        }

        FadeTransition fade = new FadeTransition(Duration.millis(320), root);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(320), root);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.04);
        scale.setToY(1.04);

        fade.setOnFinished(ev -> app.showIntroScene());

        fade.play();
        scale.play();
    }

    private Rectangle createGlow() {
        Rectangle glow = new Rectangle();
        glow.setArcWidth(90);
        glow.setArcHeight(90);
        glow.setFill(Color.rgb(118, 255, 240, 0.10));
        glow.setStroke(Color.rgb(118, 255, 240, 0.95));
        glow.setStrokeWidth(3.0);
        glow.setVisible(false);
        glow.setMouseTransparent(true);
        glow.setStyle("-fx-effect: dropshadow(gaussian, rgba(118,255,240,0.45), 28, 0.7, 0, 0);");
        return glow;
    }

    private void setGlow(Rectangle glow, boolean active) {
        glow.setVisible(active);

        if (!active) {
            glow.setScaleX(1.0);
            glow.setScaleY(1.0);
            return;
        }

        glow.setScaleX(1.0);
        glow.setScaleY(1.0);

        ScaleTransition st = new ScaleTransition(Duration.millis(140), glow);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.05);
        st.setToY(1.05);
        st.play();
    }

    private void animateLabel(Label label) {
        label.setScaleX(1.0);
        label.setScaleY(1.0);

        ScaleTransition st = new ScaleTransition(Duration.millis(140), label);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.06);
        st.setToY(1.06);
        st.play();
    }

    private Label createDoorLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 30));
        label.setTextFill(Color.web("#FFF2DA"));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 10, 0.6, 0, 3);");
        return label;
    }

    private void styleCornerButton(Button button) {
        button.setPrefWidth(170);
        button.setPrefHeight(46);
        button.setStyle(
                "-fx-background-color: rgba(40, 18, 72, 0.86);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(118,255,240,0.78);" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;" +
                "-fx-text-fill: #FFF2DA;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(118,255,240,0.22), 18, 0.6, 0, 0);"
        );

        button.setOnMouseEntered(e -> {
            button.setScaleX(1.04);
            button.setScaleY(1.04);
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
    }

    private void showLoading(Role role) {
        loadingIndicator.setVisible(true);
        updateLoadingPosition(role);
    }

    private void updateLoadingPosition(Role role) {
        double w = root.getWidth() <= 0 ? BASE_WIDTH : root.getWidth();
        double h = root.getHeight() <= 0 ? BASE_HEIGHT : root.getHeight();

        double centerX = role == Role.LAUGHER ? w * 0.215 : w * 0.785;
        double centerY = h * 0.56;

        loadingIndicator.setLayoutX(centerX - 30);
        loadingIndicator.setLayoutY(centerY - 30);
    }

    private void loadImages() {
        bothClosedImage = loadImageFile("assets/images/menu/doors closed.png");
        leftOpenImage = loadImageFile("assets/images/menu/right door closed.png");
        rightOpenImage = loadImageFile("assets/images/menu/left door closed.png");
        bothOpenImage = loadImageFile("assets/images/menu/doors opened.png");
    }

    private Image loadImageFile(String relativePath) {
        try {
            URL classpathUrl = getClass().getClassLoader().getResource(relativePath);
            if (classpathUrl != null) {
                return new Image(classpathUrl.toExternalForm());
            }

            File file = new File("src/" + relativePath);
            if (file.exists()) {
                return new Image(file.toURI().toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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