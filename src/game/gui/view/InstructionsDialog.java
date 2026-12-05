package game.gui.view;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

public class InstructionsDialog {

    public static void show(Window owner) {
        new InstructionsDialog().open(owner);
    }

    private void open(Window owner) {
        Stage stage = new Stage();

        if (owner != null) {
            stage.initOwner(owner);
        }

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("Instructions");

        StackPane overlay = new StackPane();
        overlay.setAlignment(Pos.CENTER);
        overlay.setPadding(new Insets(30));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.35);");

        VBox panel = new VBox(18);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(24, 28, 24, 28));
        panel.setPrefWidth(820);
        panel.setMaxWidth(820);
        panel.setStyle(
                "-fx-background-color: rgba(41, 14, 76, 0.93);" +
                "-fx-background-radius: 28;" +
                "-fx-border-color: rgba(114, 255, 245, 0.70);" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 28;"
        );
        panel.setEffect(new DropShadow(30, Color.rgb(112, 255, 240, 0.28)));

        StackPane doodleFrame = new StackPane();
        doodleFrame.setPadding(new Insets(14));
        doodleFrame.setStyle(
                "-fx-background-color: rgba(78, 33, 122, 0.35);" +
                "-fx-background-radius: 24;" +
                "-fx-border-color: rgba(255, 222, 173, 0.25);" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 24;" +
                "-fx-border-style: segments(8, 6, 2, 6);"
        );

        VBox contentBox = new VBox(18);
        contentBox.setFillWidth(true);

        HBox header = createHeader();
        ScrollPane scrollPane = createInstructionsScrollPane();
        Button gotItButton = createGotItButton(stage, panel);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentBox.getChildren().addAll(header, scrollPane, gotItButton);
        doodleFrame.getChildren().add(contentBox);
        panel.getChildren().add(doodleFrame);
        overlay.getChildren().add(panel);

        Scene scene = new Scene(overlay, 920, 720);
        scene.setFill(Color.TRANSPARENT);

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeWithAnimation(stage, panel);
            }
        });

        stage.setScene(scene);

        panel.setOpacity(0);
        panel.setScaleX(0.94);
        panel.setScaleY(0.94);

        stage.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(280), panel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(280), panel);
        scaleIn.setFromX(0.94);
        scaleIn.setFromY(0.94);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);

        fadeIn.play();
        scaleIn.play();
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(14);

        VBox titleBox = new VBox(4);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Instructions");
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFF0D7;"
        );
        title.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.45)));

        Label subtitle = new Label("Monster-Lab Game Guide");
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #76FFF0;"
        );

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconPane = new StackPane();
        iconPane.setMinSize(56, 56);
        iconPane.setPrefSize(56, 56);
        iconPane.setMaxSize(56, 56);

        Circle iconCircle = new Circle(28);
        iconCircle.setFill(Color.rgb(71, 132, 224, 0.95));
        iconCircle.setStroke(Color.rgb(235, 245, 255, 0.9));
        iconCircle.setStrokeWidth(3);
        iconCircle.setEffect(new DropShadow(12, Color.rgb(115, 255, 245, 0.35)));

        Label iconLabel = new Label("i");
        iconLabel.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        iconPane.getChildren().addAll(iconCircle, iconLabel);

        header.getChildren().addAll(titleBox, spacer, iconPane);
        return header;
    }

    private ScrollPane createInstructionsScrollPane() {
        VBox content = new VBox(16);
        content.setPadding(new Insets(10, 8, 10, 8));
        content.setFillWidth(true);

        content.getChildren().addAll(
                createSection("Goal",
                        "Reach the final cell and collect enough energy to win.\n\n" +
                        "To win, your monster must satisfy BOTH of these conditions:\n" +
                        "• Reach position 99\n" +
                        "• Have at least 1000 energy"),

                createSection("How to Play",
                        "• Choose a side: SCARER or LAUGHER.\n" +
                        "• Start the game and take turns with the opponent.\n" +
                        "• On your turn, you may use your powerup first if you have enough energy.\n" +
                        "• Then roll the dice and move across the board.\n" +
                        "• The landed cell automatically triggers its effect.\n" +
                        "• Keep building energy while trying to reach the last cell before your opponent."),

                createSection("Cell Types",
                        "• Normal Cell: no special effect.\n" +
                        "• Door Cell: gives or removes energy depending on role and activation state.\n" +
                        "• Card Cell: draws a card and applies its effect.\n" +
                        "• Conveyor Belt: moves the monster forward.\n" +
                        "• Contamination Sock: moves the monster backward and applies a penalty.\n" +
                        "• Monster Cell: interacts with the stationed monster on that cell."),

                createSection("Monster Effects",
                        "• Shield can block the next negative energy effect.\n" +
                        "• Frozen monsters lose a turn.\n" +
                        "• Confused monsters may temporarily behave with reversed role logic.\n" +
                        "• Different monster types have different passive abilities and powerups."),

                createSection("Cards",
                        "Cards can help or hurt players depending on the type drawn.\n\n" +
                        "Examples include:\n" +
                        "• Swapping positions\n" +
                        "• Stealing energy\n" +
                        "• Granting shields\n" +
                        "• Resetting position\n" +
                        "• Causing confusion"),

                createSection("Win Condition",
                        "A winner exists only when a monster reaches the final position AND has enough energy.\n\n" +
                        "So arriving at cell 99 alone is not enough.\n" +
                        "Likewise, having 1000 energy alone is not enough.\n" +
                        "You need both together."),

                createSection("Intro Doors",
                        "• Left door → Exit Game\n" +
                        "• Middle door → Start Game\n" +
                        "• Right door → Open Instructions")
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setPrefViewportHeight(430);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;"
        );

        content.setStyle(
                "-fx-background-color: rgba(26, 8, 49, 0.35);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(118, 255, 240, 0.18);" +
                "-fx-border-radius: 18;" +
                "-fx-border-width: 1.2;"
        );

        return scrollPane;
    }

    private VBox createSection(String titleText, String bodyText) {
        VBox section = new VBox(6);
        section.setPadding(new Insets(10, 12, 10, 12));
        section.setStyle(
                "-fx-background-color: rgba(93, 41, 140, 0.26);" +
                "-fx-background-radius: 16;"
        );

        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #76FFF0;"
        );
        title.setEffect(new Glow(0.25));

        Label body = new Label(bodyText);
        body.setWrapText(true);
        body.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-line-spacing: 3px;" +
                "-fx-text-fill: #FFF2DA;"
        );

        section.getChildren().addAll(title, body);
        return section;
    }

    private Button createGotItButton(Stage stage, VBox panel) {
        Button button = new Button("Got it");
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
}