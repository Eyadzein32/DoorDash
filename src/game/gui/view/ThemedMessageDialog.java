package game.gui.view;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

public class ThemedMessageDialog {

    public enum DialogKind {
        INFO, WARNING, ERROR
    }

    public static void show(Window owner, DialogKind kind, String title, String message) {
        new ThemedMessageDialog().open(owner, kind, title, message);
    }

    private void open(Window owner, DialogKind kind, String titleText, String bodyText) {
        Stage stage = new Stage();

        if (owner != null) {
            stage.initOwner(owner);
        }

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle(titleText);

        StackPane overlay = new StackPane();
        overlay.setAlignment(Pos.CENTER);
        overlay.setPadding(new Insets(30));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.38);");

        VBox panel = new VBox(18);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(24, 28, 24, 28));
        panel.setPrefWidth(760);
        panel.setMaxWidth(760);
        panel.setStyle(
                "-fx-background-color: rgba(41, 14, 76, 0.95);" +
                "-fx-background-radius: 28;" +
                "-fx-border-color: rgba(114, 255, 245, 0.72);" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 28;"
        );
        panel.setEffect(new DropShadow(32, Color.rgb(112, 255, 240, 0.30)));

        StackPane doodleFrame = new StackPane();
        doodleFrame.setPadding(new Insets(14));
        doodleFrame.setStyle(
                "-fx-background-color: rgba(78, 33, 122, 0.34);" +
                "-fx-background-radius: 24;" +
                "-fx-border-color: rgba(255, 222, 173, 0.24);" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 24;" +
                "-fx-border-style: segments(8, 6, 2, 6);"
        );

        VBox contentBox = new VBox(18);
        contentBox.setFillWidth(true);

        HBox header = createHeader(kind, titleText);
        VBox messageBox = createMessageBox(kind, bodyText);
        Button okButton = createOkButton(stage, panel);

        VBox.setVgrow(messageBox, Priority.ALWAYS);

        contentBox.getChildren().addAll(header, messageBox, okButton);
        doodleFrame.getChildren().add(contentBox);
        panel.getChildren().add(doodleFrame);
        overlay.getChildren().add(panel);

        Scene scene = new Scene(overlay, 860, 420);
        scene.setFill(Color.TRANSPARENT);

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                closeWithAnimation(stage, panel);
            }
        });

        stage.setScene(scene);

        panel.setOpacity(0);
        panel.setScaleX(0.94);
        panel.setScaleY(0.94);

        stage.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(260), panel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(260), panel);
        scaleIn.setFromX(0.94);
        scaleIn.setFromY(0.94);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);

        fadeIn.play();
        scaleIn.play();
    }

    private HBox createHeader(DialogKind kind, String titleText) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(14);

        VBox titleBox = new VBox(4);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFF0D7;"
        );
        title.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.45)));

        Label subtitle = new Label(getSubtitle(kind));
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getAccentCss(kind) + ";"
        );

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconPane = createIcon(kind);

        header.getChildren().addAll(titleBox, spacer, iconPane);
        return header;
    }

    private VBox createMessageBox(DialogKind kind, String bodyText) {
        VBox messageBox = new VBox(8);
        messageBox.setPadding(new Insets(18, 20, 18, 20));
        messageBox.setMinHeight(170);
        messageBox.setAlignment(Pos.TOP_LEFT);
        messageBox.setStyle(
                "-fx-background-color: rgba(93, 41, 140, 0.26);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(118, 255, 240, 0.16);" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 18;"
        );

        Label sectionTitle = new Label(getSectionTitle(kind));
        sectionTitle.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getAccentCss(kind) + ";"
        );
        sectionTitle.setEffect(new Glow(0.22));

        Label body = new Label(bodyText == null ? "" : bodyText);
        body.setWrapText(true);
        body.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-line-spacing: 4px;" +
                "-fx-text-fill: #FFF2DA;"
        );

        messageBox.getChildren().addAll(sectionTitle, body);
        return messageBox;
    }

    private StackPane createIcon(DialogKind kind) {
        StackPane iconPane = new StackPane();
        iconPane.setMinSize(62, 62);
        iconPane.setPrefSize(62, 62);
        iconPane.setMaxSize(62, 62);

        Circle iconCircle = new Circle(31);
        iconCircle.setFill(getIconFill(kind));
        iconCircle.setStroke(Color.rgb(235, 245, 255, 0.92));
        iconCircle.setStrokeWidth(3);
        iconCircle.setEffect(new DropShadow(14, getGlow(kind)));

        Label iconLabel = new Label(getIconText(kind));
        iconLabel.setStyle(
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        iconPane.getChildren().addAll(iconCircle, iconLabel);
        return iconPane;
    }

    private Button createOkButton(Stage stage, VBox panel) {
        Button button = new Button("OK");
        button.setPrefWidth(240);
        button.setPrefHeight(52);
        button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #78FFF1, #45D6C9);" +
                "-fx-background-radius: 18;" +
                "-fx-text-fill: #2D124F;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: rgba(255, 245, 225, 0.75);" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;"
        );

        DropShadow normalShadow = new DropShadow(12, Color.rgb(118, 255, 240, 0.25));
        DropShadow hoverShadow = new DropShadow(22, Color.rgb(118, 255, 240, 0.55));

        button.setEffect(normalShadow);

        button.setOnMouseEntered(e -> {
            button.setScaleX(1.04);
            button.setScaleY(1.04);
            button.setEffect(hoverShadow);
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #93FFF4, #58E7D7);" +
                    "-fx-background-radius: 18;" +
                    "-fx-text-fill: #2D124F;" +
                    "-fx-font-size: 20px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-border-color: rgba(255, 245, 225, 0.95);" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 18;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            button.setEffect(normalShadow);
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #78FFF1, #45D6C9);" +
                    "-fx-background-radius: 18;" +
                    "-fx-text-fill: #2D124F;" +
                    "-fx-font-size: 20px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-border-color: rgba(255, 245, 225, 0.75);" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 18;"
            );
        });

        button.setOnAction(e -> closeWithAnimation(stage, panel));
        return button;
    }

    private void closeWithAnimation(Stage stage, VBox panel) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(180), panel);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(180), panel);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.96);
        scaleOut.setToY(0.96);

        fadeOut.setOnFinished(e -> stage.close());

        fadeOut.play();
        scaleOut.play();
    }

    private String getSubtitle(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return "Monster-Lab Critical Alert";
            case WARNING:
                return "Monster-Lab Warning Signal";
            default:
                return "Monster-Lab Information";
        }
    }

    private String getSectionTitle(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return "System Error";
            case WARNING:
                return "Warning";
            default:
                return "Information";
        }
    }

    private String getIconText(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return "×";
            case WARNING:
                return "!";
            default:
                return "i";
        }
    }

    private String getAccentCss(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return "#FF8FB9";
            case WARNING:
                return "#FFE57A";
            default:
                return "#76FFF0";
        }
    }

    private Color getIconFill(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return Color.rgb(203, 69, 124, 0.96);
            case WARNING:
                return Color.rgb(224, 164, 52, 0.96);
            default:
                return Color.rgb(71, 132, 224, 0.96);
        }
    }

    private Color getGlow(DialogKind kind) {
        switch (kind) {
            case ERROR:
                return Color.rgb(255, 143, 185, 0.50);
            case WARNING:
                return Color.rgb(255, 229, 122, 0.45);
            default:
                return Color.rgb(115, 255, 245, 0.35);
        }
    }
}