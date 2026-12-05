package game.gui.view;

import java.io.File;
import java.net.URL;

import game.gui.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class IntroView {

    private StackPane root;
    private MainApp appRef;

    private MediaPlayer mediaPlayer;
    private MediaPlayer doorSfxPlayer;

    private ImageView backgroundView;

    private Image closedImage;
    private Image leftOpenImage;
    private Image middleOpenImage;
    private Image rightOpenImage;

    private Label hoverText;

    public IntroView(MainApp app) {
        this.appRef = app;

        root = new StackPane();
        root.setStyle("-fx-background-color: #2a1145;");

        loadImages();

        backgroundView = createBackgroundView();
        Rectangle overlay = createOverlay();
        VBox titleBox = createTitleBox();
        Pane clickLayer = createDoorClickLayer();

        hoverText = createHoverText();

        root.getChildren().addAll(backgroundView, overlay, titleBox, hoverText, clickLayer);
        StackPane.setAlignment(titleBox, Pos.TOP_CENTER);
        StackPane.setAlignment(hoverText, Pos.CENTER);

        setupMusic();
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

    private void animateToStartScene() {
        FadeTransition fade = new FadeTransition(Duration.millis(320), root);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(320), root);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.04);
        scale.setToY(1.04);

        fade.setOnFinished(ev -> {
            stopMusic();

            StartView startView = new StartView(appRef);
            Scene scene = new Scene(startView.getRoot(), 1400, 900);
            scene.setFill(Color.web("#2a1145"));

            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(scene);

            startView.playEnterAnimation();
        });

        fade.play();
        scale.play();
    }

    private void loadImages() {
        closedImage = loadImageFile("assets/images/intro/intro.png");
        leftOpenImage = loadImageFile("assets/images/intro/left door opened.png");
        middleOpenImage = loadImageFile("assets/images/intro/middle door opened.png");
        rightOpenImage = loadImageFile("assets/images/intro/right door opened.png");
    }

    private ImageView createBackgroundView() {
        ImageView imageView = new ImageView();

        if (closedImage != null) {
            imageView.setImage(closedImage);
        }

        imageView.setPreserveRatio(false);
        imageView.fitWidthProperty().bind(root.widthProperty());
        imageView.fitHeightProperty().bind(root.heightProperty());

        return imageView;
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

    private Rectangle createOverlay() {
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(Color.rgb(20, 5, 35, 0.08));
        return overlay;
    }

    private VBox createTitleBox() {
        Label title = new Label("DoorDasH");
        title.setTextFill(Color.web("#fff7dc"));
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 56));
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 8, 0.6, 0, 3);");

        VBox box = new VBox(title);
        box.setAlignment(Pos.TOP_CENTER);
        box.setMouseTransparent(true);
        box.setTranslateY(70);

        return box;
    }

    private Label createHoverText() {
        Label label = new Label("");
        label.setTextFill(Color.web("#fff7dc"));
        label.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        label.setStyle(
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 10, 0.6, 0, 3);" +
                "-fx-background-color: rgba(30,10,50,0.35);" +
                "-fx-background-radius: 14;" +
                "-fx-padding: 10 18 10 18;"
        );
        label.setVisible(false);
        label.setMouseTransparent(true);
        label.setTranslateY(215);

        return label;
    }

    private Pane createDoorClickLayer() {
        Pane clickLayer = new Pane();

        clickLayer.prefWidthProperty().bind(root.widthProperty());
        clickLayer.prefHeightProperty().bind(root.heightProperty());

        Rectangle leftDoorZone = new Rectangle();
        leftDoorZone.setFill(Color.TRANSPARENT);
        leftDoorZone.setWidth(230);
        leftDoorZone.setHeight(360);
        leftDoorZone.layoutXProperty().bind(root.widthProperty().multiply(0.16).subtract(115));
        leftDoorZone.layoutYProperty().bind(root.heightProperty().multiply(0.58).subtract(180));

        leftDoorZone.setOnMouseEntered(e -> {
            if (backgroundView.getImage() != leftOpenImage && leftOpenImage != null) {
                backgroundView.setImage(leftOpenImage);
                playDoorSound();
            }
            showHoverText("Exit Game");
        });

        leftDoorZone.setOnMouseExited(e -> {
            resetBackground();
            hideHoverText();
        });

        leftDoorZone.setOnMouseClicked(e -> {
            stopMusic();
            Platform.exit();
        });

        Rectangle middleDoorZone = new Rectangle();
        middleDoorZone.setFill(Color.TRANSPARENT);
        middleDoorZone.setWidth(260);
        middleDoorZone.setHeight(390);
        middleDoorZone.layoutXProperty().bind(root.widthProperty().multiply(0.50).subtract(130));
        middleDoorZone.layoutYProperty().bind(root.heightProperty().multiply(0.59).subtract(195));

        middleDoorZone.setOnMouseEntered(e -> {
            if (backgroundView.getImage() != middleOpenImage && middleOpenImage != null) {
                backgroundView.setImage(middleOpenImage);
                playDoorSound();
            }
            showHoverText("Start Game");
        });

        middleDoorZone.setOnMouseExited(e -> {
            resetBackground();
            hideHoverText();
        });

        middleDoorZone.setOnMouseClicked(e -> animateToStartScene());

        Rectangle rightDoorZone = new Rectangle();
        rightDoorZone.setFill(Color.TRANSPARENT);
        rightDoorZone.setWidth(240);
        rightDoorZone.setHeight(360);
        rightDoorZone.layoutXProperty().bind(root.widthProperty().multiply(0.82).subtract(120));
        rightDoorZone.layoutYProperty().bind(root.heightProperty().multiply(0.58).subtract(180));

        rightDoorZone.setOnMouseEntered(e -> {
            if (backgroundView.getImage() != rightOpenImage && rightOpenImage != null) {
                backgroundView.setImage(rightOpenImage);
                playDoorSound();
            }
            showHoverText("Instructions");
        });

        rightDoorZone.setOnMouseExited(e -> {
            resetBackground();
            hideHoverText();
        });

        rightDoorZone.setOnMouseClicked(e -> {
            if (root.getScene() != null) {
                InstructionsDialog.show(root.getScene().getWindow());
            } else {
                InstructionsDialog.show(null);
            }
        });

        clickLayer.getChildren().addAll(leftDoorZone, middleDoorZone, rightDoorZone);
        return clickLayer;
    }

    private void showHoverText(String text) {
        hoverText.setText(text);
        hoverText.setVisible(true);
        playBreathingEffect(hoverText);
    }

    private void hideHoverText() {
        hoverText.setVisible(false);
        hoverText.setOpacity(1.0);
        hoverText.setScaleX(1.0);
        hoverText.setScaleY(1.0);
    }

    private void resetBackground() {
        if (closedImage != null) {
            backgroundView.setImage(closedImage);
        }
    }

    private void playBreathingEffect(Node node) {
        FadeTransition fade = new FadeTransition(Duration.seconds(1.0), node);
        fade.setFromValue(0.82);
        fade.setToValue(1.0);
        fade.setAutoReverse(true);
        fade.setCycleCount(2);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(1.0), node);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.04);
        scale.setToY(1.04);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);

        fade.play();
        scale.play();
    }

    private void setupMusic() {
        try {
            String audioPath = loadAudioPath();

            if (audioPath != null) {
                Media media = new Media(audioPath);
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setVolume(0.45);
                mediaPlayer.play();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playDoorSound() {
        try {
            String doorAudioPath = loadDoorAudioPath();

            if (doorAudioPath != null) {
                if (doorSfxPlayer != null) {
                    doorSfxPlayer.stop();
                    doorSfxPlayer.dispose();
                }

                Media media = new Media(doorAudioPath);
                doorSfxPlayer = new MediaPlayer(media);
                doorSfxPlayer.setVolume(0.85);
                doorSfxPlayer.setStartTime(Duration.millis(120));
                doorSfxPlayer.play();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String loadAudioPath() {
        try {
            URL classpathUrl = getClass().getClassLoader().getResource("assets/audio/scene1_theme.mp3");
            if (classpathUrl != null) {
                return classpathUrl.toExternalForm();
            }

            File file = new File("src/assets/audio/scene1_theme.mp3");
            if (file.exists()) {
                return file.toURI().toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private String loadDoorAudioPath() {
        try {
            URL classpathUrl = getClass().getClassLoader().getResource("assets/audio/door.mp3");
            if (classpathUrl != null) {
                return classpathUrl.toExternalForm();
            }

            File file = new File("src/assets/audio/door.mp3");
            if (file.exists()) {
                return file.toURI().toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        if (doorSfxPlayer != null) {
            doorSfxPlayer.stop();
        }
    }

    public Parent getRoot() {
        return root;
    }
}