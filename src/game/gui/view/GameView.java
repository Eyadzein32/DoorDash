package game.gui.view;

import java.io.File;
import java.io.FileInputStream;
import java.net.URL;

import game.engine.Game;
import game.engine.Role;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Dasher;
import game.engine.monsters.Monster;
import game.engine.monsters.MultiTasker;
import game.gui.DialogUtil;
import game.gui.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class GameView {

    private static final double SCENE_WIDTH = 1400;
    private static final double SCENE_HEIGHT = 900;

    private final Pane root;

    private final MainApp app;
    private final Game game;

    private final BoardView boardView;

    private final Label turnLabel;
    private final Label diceLabel;
    private final Label cardLabel;

    private final TextArea eventLog;

    private final VBox playerInfo;
    private final VBox opponentInfo;

    private final ImageView backgroundView;
    private final ImageView boardFrameView;
    private final ImageView playerPanelView;
    private final ImageView opponentPanelView;
    private final ImageView logPanelView;

    private final ImageView playerEnergyBarView;
    private final ImageView playerShieldBarView;
    private final ImageView opponentEnergyBarView;
    private final ImageView opponentShieldBarView;

    private final ImageButton rollButton;
    private final ImageButton backButton;
    private final ImageButton powerupButton;

    private VBox cellInfoBox;
    private Label cellInfoTitle;
    private Label cellInfoBody;

    private Font themeHeaderFont;
    private Font themeBodyFont;

    private boolean usePowerupBeforeRoll = false;

    private StackPane dialogOverlay;
    private VBox dialogPanel;

    public GameView(MainApp app, Game game) {
        this.app = app;
        this.game = game;

        root = new Pane();
        root.setPrefSize(SCENE_WIDTH, SCENE_HEIGHT);
        root.setMinSize(SCENE_WIDTH, SCENE_HEIGHT);
        root.setMaxSize(SCENE_WIDTH, SCENE_HEIGHT);
        root.setStyle("-fx-background-color: #2a1145;");

        loadThemeFonts();

        boardView = new BoardView();

        turnLabel = new Label();
        diceLabel = new Label("Last Dice Roll: -");
        cardLabel = new Label("Last Card: -");

        eventLog = new TextArea();

        playerInfo = new VBox(7);
        opponentInfo = new VBox(7);

        backgroundView = createImageView("assets/images/board/ChatGPT Image May 16, 2026, 01_29_06 AM.png");
        boardFrameView = createImageView("assets/images/board/board container.png");
        playerPanelView = createImageView("assets/images/board/player panel.png");
        opponentPanelView = createImageView("assets/images/board/opponent panel.png");
        logPanelView = createImageView("assets/images/board/event log panel.png");

        playerEnergyBarView = new ImageView();
        playerShieldBarView = new ImageView();
        opponentEnergyBarView = new ImageView();
        opponentShieldBarView = new ImageView();

        rollButton = new ImageButton(
                "assets/images/board/roll dice normal.png",
                "assets/images/board/roll dice hover.png",
                "assets/images/board/roll dice pressed.png",
                "assets/images/board/roll dice disabled.png",
                235, 72
        );

        backButton = new ImageButton(
                "assets/images/board/back to start normal.png",
                "assets/images/board/back to start hover.png",
                "assets/images/board/back to start pressed.png",
                "assets/images/board/back to start disabled.png",
                220, 68
        );

        powerupButton = new ImageButton(
                "assets/images/board/powerup normal.png",
                "assets/images/board/powerup hover.png",
                "assets/images/board/powerup pressed.png",
                "assets/images/board/powerup disabled.png",
                220, 68
        );

        buildUI();

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null && newScene.getWindow() != null) {
                DialogUtil.setOwner(newScene.getWindow());
            }
        });

        setupCheatKeys();
        refreshAll("Game started.");
        updateCellInfoForMonster(game.getPlayer());

        root.widthProperty().addListener((obs, oldVal, newVal) -> layoutScene());
        root.heightProperty().addListener((obs, oldVal, newVal) -> layoutScene());

        layoutScene();
    }

    private void loadThemeFonts() {
        themeHeaderFont = loadFontFromAssets(24, "assets/fonts/Monster.ttf");
        themeBodyFont = loadFontFromAssets(15, "assets/fonts/Monster.ttf");

        if (themeHeaderFont == null) {
            themeHeaderFont = Font.font("Trebuchet MS", FontWeight.EXTRA_BOLD, 24);
        }
        if (themeBodyFont == null) {
            themeBodyFont = Font.font("Trebuchet MS", FontWeight.BOLD, 15);
        }
    }

    private Font loadFontFromAssets(double size, String relativePath) {
        try {
            URL classpathUrl = getClass().getClassLoader().getResource(relativePath);
            if (classpathUrl != null) {
                return Font.loadFont(classpathUrl.toExternalForm(), size);
            }

            File file = new File("src/" + relativePath);
            if (file.exists()) {
                return Font.loadFont(new FileInputStream(file), size);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void buildUI() {
        if (backgroundView != null) {
            backgroundView.fitWidthProperty().bind(root.widthProperty());
            backgroundView.fitHeightProperty().bind(root.heightProperty());
            root.getChildren().add(backgroundView);
        }

        styleHudLabel(turnLabel, 26, "#FFF2DA");
        styleHudLabel(diceLabel, 17, "#76FFF0");
        styleHudLabel(cardLabel, 17, "#FFB8E9");

        playerInfo.setMouseTransparent(true);
        opponentInfo.setMouseTransparent(true);

        eventLog.setEditable(false);
        eventLog.setWrapText(true);
        eventLog.setFocusTraversable(false);
        eventLog.setMouseTransparent(true);
        eventLog.setStyle(
                "-fx-control-inner-background: rgba(18,10,34,0.55);" +
                "-fx-background-color: transparent;" +
                "-fx-background-insets: 0;" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;" +
                "-fx-padding: 8;" +
                "-fx-text-fill: #FFF2DA;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: transparent;"
        );

        eventLog.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                eventLog.applyCss();

                if (eventLog.lookup(".content") != null) {
                    eventLog.lookup(".content").setStyle(
                            "-fx-background-color: rgba(18,10,34,0.55);" +
                            "-fx-background-radius: 22;"
                    );
                }

                if (eventLog.lookup(".viewport") != null) {
                    eventLog.lookup(".viewport").setStyle("-fx-background-color: transparent;");
                }
            }
        });

        styleBarView(playerEnergyBarView, 230, 50);
        styleBarView(playerShieldBarView, 225, 50);
        styleBarView(opponentEnergyBarView, 230, 50);
        styleBarView(opponentShieldBarView, 225, 50);

        buildCellInfoBox();

        rollButton.setOnAction(this::handleTurn);

        backButton.setOnAction(() -> {
            app.stopBoardMusic();
            app.showStartScene();
        });

        powerupButton.setOnAction(() -> {
            usePowerupBeforeRoll = !usePowerupBeforeRoll;
            refreshPowerupVisual();
            appendLog(usePowerupBeforeRoll ? "Powerup toggled ON." : "Powerup toggled OFF.");
            root.requestFocus();
        });

        root.getChildren().addAll(
                playerPanelView,
                opponentPanelView,
                logPanelView,
                boardView,
                boardFrameView,
                playerInfo,
                opponentInfo,
                playerEnergyBarView,
                playerShieldBarView,
                opponentEnergyBarView,
                opponentShieldBarView,
                cellInfoBox,
                eventLog,
                turnLabel,
                diceLabel,
                cardLabel,
                powerupButton,
                rollButton,
                backButton
        );

        dialogOverlay = new StackPane();
        dialogOverlay.setPrefSize(SCENE_WIDTH, SCENE_HEIGHT);
        dialogOverlay.prefWidthProperty().bind(root.widthProperty());
        dialogOverlay.prefHeightProperty().bind(root.heightProperty());
        dialogOverlay.setVisible(false);
        dialogOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.35);");

        root.getChildren().add(dialogOverlay);

        root.setFocusTraversable(true);
    }

    private void buildCellInfoBox() {
        cellInfoTitle = new Label("Current Cell");
        cellInfoTitle.setFont(Font.font(themeHeaderFont.getFamily(), FontWeight.EXTRA_BOLD, 20));
        cellInfoTitle.setTextFill(Color.web("#76FFF0"));
        cellInfoTitle.setWrapText(true);
        cellInfoTitle.setEffect(new DropShadow(10, Color.rgb(118, 255, 240, 0.20)));

        cellInfoBody = new Label("Cell information will appear here.");
        cellInfoBody.setFont(Font.font(themeBodyFont.getFamily(), FontWeight.BOLD, 13));
        cellInfoBody.setTextFill(Color.web("#FFF2DA"));
        cellInfoBody.setWrapText(true);
        cellInfoBody.setLineSpacing(4);

        cellInfoBox = new VBox(10, cellInfoTitle, cellInfoBody);
        cellInfoBox.setPadding(new Insets(14, 16, 14, 16));
        cellInfoBox.setStyle(
                "-fx-background-color: rgba(41, 14, 76, 0.96);" +
                "-fx-background-radius: 24;" +
                "-fx-border-color: rgba(114, 255, 245, 0.52);" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 24;" +
                "-fx-effect: dropshadow(gaussian, rgba(112,255,240,0.22), 20, 0.35, 0, 0);"
        );
        cellInfoBox.setMouseTransparent(true);
    }

    private void styleBarView(ImageView barView, double width, double height) {
        barView.setFitWidth(width);
        barView.setFitHeight(height);
        barView.setPreserveRatio(false);
        barView.setMouseTransparent(true);
    }

    private void layoutScene() {
        double w = root.getWidth() <= 0 ? SCENE_WIDTH : root.getWidth();
        double h = root.getHeight() <= 0 ? SCENE_HEIGHT : root.getHeight();

        double boardFrameW = 1000;
        double boardFrameH = 800;
        double boardX = (w - boardFrameW) / 2.0;
        double boardY = 92;

        double sidePanelW = 280;
        double sidePanelH = 520;
        double sideMargin = -10;
        double panelY = 95;

        double leftPanelX = sideMargin;
        double rightPanelX = w - sideMargin - sidePanelW;

        double logPanelW = 270;
        double logPanelH = 275;
        double logX = rightPanelX - 5;
        double logY = 600;

        boardFrameView.setFitWidth(boardFrameW);
        boardFrameView.setFitHeight(boardFrameH);
        boardFrameView.setLayoutX(boardX);
        boardFrameView.setLayoutY(boardY);

        playerPanelView.setFitWidth(sidePanelW);
        playerPanelView.setFitHeight(sidePanelH);
        playerPanelView.setLayoutX(leftPanelX);
        playerPanelView.setLayoutY(panelY);

        opponentPanelView.setFitWidth(310);
        opponentPanelView.setFitHeight(500);
        opponentPanelView.setLayoutX(rightPanelX - 16);
        opponentPanelView.setLayoutY(panelY);

        logPanelView.setFitWidth(logPanelW);
        logPanelView.setFitHeight(logPanelH);
        logPanelView.setLayoutX(logX);
        logPanelView.setLayoutY(logY);

        boardView.setLayoutX(boardX + 167);
        boardView.setLayoutY(boardY + 138);

        turnLabel.setPrefWidth(560);
        turnLabel.setAlignment(Pos.CENTER);
        turnLabel.setLayoutX((w - 560) / 2.0);
        turnLabel.setLayoutY(18);

        diceLabel.setPrefWidth(420);
        diceLabel.setAlignment(Pos.CENTER);
        diceLabel.setLayoutX((w - 420) / 2.0);
        diceLabel.setLayoutY(63);

        cardLabel.setPrefWidth(480);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setLayoutX((w - 480) / 2.0);
        cardLabel.setLayoutY(96);

        playerInfo.setLayoutX(leftPanelX + 55);
        playerInfo.setLayoutY(panelY + 110);
        playerInfo.setPrefWidth(sidePanelW - 60);

        opponentInfo.setLayoutX(rightPanelX + 55);
        opponentInfo.setLayoutY(panelY + 103);
        opponentInfo.setPrefWidth(sidePanelW - 60);

        playerEnergyBarView.setLayoutX(leftPanelX + 20);
        playerEnergyBarView.setLayoutY(panelY + 380);

        playerShieldBarView.setLayoutX(leftPanelX + 20);
        playerShieldBarView.setLayoutY(panelY + 415);

        opponentEnergyBarView.setLayoutX(rightPanelX + 20);
        opponentEnergyBarView.setLayoutY(panelY + 342);

        opponentShieldBarView.setLayoutX(rightPanelX + 22);
        opponentShieldBarView.setLayoutY(panelY + 380);

        cellInfoBox.setPrefWidth(240);
        cellInfoBox.setLayoutX(leftPanelX + 18);
        cellInfoBox.setLayoutY(panelY + sidePanelH + 18);

        eventLog.setPrefSize(logPanelW - 80, logPanelH - 85);
        eventLog.setLayoutX(logX + 40);
        eventLog.setLayoutY(logY + 60);

        double buttonsY = h - 88;
        powerupButton.setLayoutX(boardX + 40);
        powerupButton.setLayoutY(buttonsY);

        rollButton.setLayoutX((w - 235) / 2.0);
        rollButton.setLayoutY(buttonsY - 1);

        backButton.setLayoutX(boardX + boardFrameW - 220 - 40);
        backButton.setLayoutY(buttonsY + 1);
    }

    private void styleHudLabel(Label label, double size, String color) {
        label.setFont(Font.font(themeHeaderFont.getFamily(), FontWeight.EXTRA_BOLD, size));
        label.setTextFill(Color.web(color));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.72), 10, 0.35, 0, 3);");
    }

    private void refreshPowerupVisual() {
        powerupButton.setSelected(usePowerupBeforeRoll);
    }

    private void setupCheatKeys() {
        root.setOnKeyPressed(e -> {
            Monster current = game.getCurrent();

            if (e.getCode() == KeyCode.W) {
                current.setPosition(99);
                appendLog("CHEAT: " + current.getName() + " moved to cell 99.");
                refreshAll("Cheat applied.");
                updateCellInfoForMonster(current);
                checkWinnerAfterCheat();
            }

            if (e.getCode() == KeyCode.X) {
                current.setEnergy(1000);
                appendLog("CHEAT: " + current.getName() + " energy set to 1000.");
                refreshAll("Cheat applied.");
                updateCellInfoForMonster(current);
                checkWinnerAfterCheat();
            }
        });

        root.requestFocus();
    }

    private void checkWinnerAfterCheat() {
        Monster winner = game.getWinner();
        if (winner != null) {
            showInGameDialog(
                    "Game Won",
                    "Winner: " + winner.getName()
                            + "\nRole: " + winner.getRole()
                            + "\nPlayer Energy: " + game.getPlayer().getEnergy()
                            + "\nOpponent Energy: " + game.getOpponent().getEnergy(),
                    InGameDialogKind.INFO,
                    true
            );
        }
    }

    private void handleTurn() {
        Monster actingBeforeTurn = game.getCurrent();
        boolean winnerShown = false;

        try {
            if (usePowerupBeforeRoll) {
                game.usePowerup();
                appendLog(actingBeforeTurn.getName() + " used powerup.");
            }

            game.playTurn();
            updateCellInfoForMonster(actingBeforeTurn);

            diceLabel.setText("Last Dice Roll: " + game.getLastDiceRoll());

            Card lastCard = game.getLastDrawnCard();
            if (lastCard != null) {
                String cardText = lastCard.getName() + " - " + lastCard.getDescription();
                if (cardText.length() > 54) {
                    cardText = cardText.substring(0, 51) + "...";
                }
                cardLabel.setText("Last Card: " + cardText);
            } else {
                cardLabel.setText("Last Card: -");
            }

            Monster winner = game.getWinner();
            refreshAll(actingBeforeTurn.getName() + " finished the turn.");
            updateCellInfoForMonster(actingBeforeTurn);

            if (winner != null) {
                winnerShown = true;
                showInGameDialog(
                        "Game Won",
                        "Winner: " + winner.getName()
                                + "\nRole: " + winner.getRole()
                                + "\nPlayer Energy: " + game.getPlayer().getEnergy()
                                + "\nOpponent Energy: " + game.getOpponent().getEnergy(),
                        InGameDialogKind.INFO,
                        true
                );
                return;
            }

        } catch (OutOfEnergyException ex) {
            showInGameDialog("Not Enough Energy", ex.getMessage(), InGameDialogKind.WARNING, false);
            appendLog("Powerup failed: " + ex.getMessage());
        } catch (InvalidMoveException ex) {
            showInGameDialog("Invalid Move", ex.getMessage(), InGameDialogKind.WARNING, false);
            appendLog("Invalid move: " + ex.getMessage());
        } catch (Exception ex) {
            showInGameDialog("Unexpected Error", ex.getMessage(), InGameDialogKind.ERROR, false);
            appendLog("Unexpected error: " + ex.getMessage());
        } finally {
            usePowerupBeforeRoll = false;
            refreshPowerupVisual();

            if (!winnerShown) {
                refreshAll("State updated.");
                updateCellInfoForMonster(actingBeforeTurn);
            }

            root.requestFocus();
        }
    }

    private void refreshAll(String message) {
        turnLabel.setText("Current Turn: " + game.getCurrent().getName());

        boardView.refresh(game.getBoard(), game.getPlayer(), game.getOpponent());

        rebuildMonsterPane(playerInfo, "PLAYER", game.getPlayer());
        rebuildMonsterPane(opponentInfo, "OPPONENT", game.getOpponent());

        updateBars();

        appendLog(message);
    }

    private void updateBars() {
        playerEnergyBarView.setImage(loadImageFile(getEnergyBarPath(game.getPlayer().getEnergy())));
        playerShieldBarView.setImage(loadImageFile(getShieldBarPath(game.getPlayer().isShielded())));

        opponentEnergyBarView.setImage(loadImageFile(getEnergyBarPath(game.getOpponent().getEnergy())));
        opponentShieldBarView.setImage(loadImageFile(getShieldBarPath(game.getOpponent().isShielded())));
    }

    private void updateCellInfoForMonster(Monster monster) {
        if (monster == null) {
            cellInfoTitle.setText("Current Cell");
            cellInfoBody.setText("Cell information will appear here.");
            return;
        }

        int position = monster.getPosition();
        int row = position / 10;
        int colInPath = position % 10;
        int col = (row % 2 == 0) ? colInPath : 9 - colInPath;

        Cell cell = game.getBoard().getBoardCells()[row][col];
        cellInfoTitle.setText(cell.getName());
        cellInfoBody.setText(describeCell(cell));
    }

    private String describeCell(Cell cell) {
        if (cell instanceof DoorCell) {
            DoorCell door = (DoorCell) cell;
            String roleText = door.getRole() == Role.SCARER ? "Scarer" : "Laugher";
            return "Door cell. Grants " + door.getEnergy() + " energy for the " + roleText +
                    " role" + (door.isActivated() ? ". This door is exhausted." : ".");
        }

        if (cell instanceof CardCell) {
            return "Card cell. Draw a special effect card when this cell is activated.";
        }

        if (cell instanceof ConveyorBelt) {
            ConveyorBelt belt = (ConveyorBelt) cell;
            return "Conveyor cell. Moves the monster by " + belt.getEffect() + " cells.";
        }

        if (cell instanceof ContaminationSock) {
            ContaminationSock sock = (ContaminationSock) cell;
            return "Contamination Sock cell. Changes movement by " + sock.getEffect() + " cells.";
        }

        if (cell instanceof MonsterCell) {
            MonsterCell monsterCell = (MonsterCell) cell;
            return "Monster cell. Contains " + monsterCell.getCellMonster().getName() + ".";
        }

        return "Normal cell. No special effect.";
    }

    private void rebuildMonsterPane(VBox pane, String header, Monster monster) {
        pane.getChildren().clear();

        Label name = createInfoLabel("Name: " + monster.getName(), 12.5, "#FFF2DA");
        Label originalRole = createInfoLabel("Original Role: " + monster.getOriginalRole(), 12.5, "#FFF2DA");
        Label currentRole = createInfoLabel("Current Role: " + monster.getRole(), 12.5, "#FFF2DA");
        Label type = createInfoLabel("Type: " + monster.getClass().getSimpleName(), 12.5, "#FFF2DA");
        Label energy = createInfoLabel("Energy: " + monster.getEnergy(), 12.5, "#93FF61");
        Label position = createInfoLabel("Position: " + monster.getPosition(), 12.5, "#37F6FF");
        Label shield = createInfoLabel("Shield: " + monster.isShielded(), 12.5, "#8BD7FF");
        Label frozen = createInfoLabel("Frozen: " + monster.isFrozen(), 12.5, "#D6F4FF");
        Label confusion = createInfoLabel("Confusion Turns: " + monster.getConfusionTurns(), 12.5, "#FFB3E5");

        pane.getChildren().addAll(
                name, originalRole, currentRole, type,
                energy, position, shield, frozen, confusion
        );

        if (monster instanceof Dasher) {
            Dasher dasher = (Dasher) monster;
            pane.getChildren().add(createInfoLabel("Momentum Turns: " + dasher.getMomentumTurns(), 12.5, "#FFE680"));
        }

        if (monster instanceof MultiTasker) {
            MultiTasker multiTasker = (MultiTasker) monster;
            pane.getChildren().add(createInfoLabel("Normal Speed Turns: " + multiTasker.getNormalSpeedTurns(), 12.5, "#FFE680"));
        }
    }

    private Label createInfoLabel(String text, double size, String color) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setTextFill(Color.web(color));
        label.setFont(Font.font(themeBodyFont.getFamily(), FontWeight.BOLD, size));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.60), 5, 0.25, 0, 2);");
        return label;
    }

    private String getEnergyBarPath(int energy) {
        if (energy <= 0) {
            return "assets/images/board/energy bar empty.png";
        } else if (energy < 35) {
            return "assets/images/board/energy bar quarter.png";
        } else if (energy < 75) {
            return "assets/images/board/energy bar half.png";
        }
        return "assets/images/board/energy bar full.png";
    }

    private String getShieldBarPath(boolean shielded) {
        return shielded
                ? "assets/images/board/shield bar full.png"
                : "assets/images/board/shield bar empty.png";
    }

    private void appendLog(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        eventLog.appendText(text + "\n");
        eventLog.setScrollTop(Double.MAX_VALUE);
    }

    private void showInGameDialog(String titleText, String bodyText, InGameDialogKind kind, boolean goToStartAfterClose) {
        if (dialogOverlay == null) {
            return;
        }

        dialogOverlay.getChildren().clear();

        dialogPanel = new VBox(18);
        dialogPanel.setAlignment(Pos.TOP_CENTER);
        dialogPanel.setPadding(new Insets(24, 28, 24, 28));
        dialogPanel.setPrefWidth(760);
        dialogPanel.setMaxWidth(760);
        dialogPanel.setStyle(
                "-fx-background-color: rgba(41, 14, 76, 0.96);" +
                "-fx-background-radius: 28;" +
                "-fx-border-color: rgba(114, 255, 245, 0.72);" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 28;"
        );
        dialogPanel.setEffect(new DropShadow(32, Color.rgb(112, 255, 240, 0.30)));

        VBox inner = new VBox(18);
        inner.setPadding(new Insets(14));
        inner.setStyle(
                "-fx-background-color: rgba(78, 33, 122, 0.34);" +
                "-fx-background-radius: 24;" +
                "-fx-border-color: rgba(255, 222, 173, 0.24);" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 24;" +
                "-fx-border-style: segments(8, 6, 2, 6);"
        );

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(14);

        VBox titleBox = new VBox(4);

        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFF0D7;"
        );
        title.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.45)));

        Label subtitle = new Label(getDialogSubtitle(kind));
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getDialogAccent(kind) + ";"
        );

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconPane = new StackPane();
        Circle iconCircle = new Circle(31);
        iconCircle.setFill(getDialogIconFill(kind));
        iconCircle.setStroke(Color.rgb(235, 245, 255, 0.92));
        iconCircle.setStrokeWidth(3);
        iconCircle.setEffect(new DropShadow(14, getDialogGlow(kind)));

        Label iconLabel = new Label(getDialogIconText(kind));
        iconLabel.setStyle(
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        iconPane.getChildren().addAll(iconCircle, iconLabel);
        header.getChildren().addAll(titleBox, spacer, iconPane);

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

        Label sectionTitle = new Label(getDialogSectionTitle(kind));
        sectionTitle.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getDialogAccent(kind) + ";"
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

        Button okButton = new Button("OK");
        okButton.setPrefWidth(240);
        okButton.setPrefHeight(52);
        okButton.setStyle(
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
        okButton.setEffect(normalShadow);

        okButton.setOnMouseEntered(e -> {
            okButton.setScaleX(1.04);
            okButton.setScaleY(1.04);
            okButton.setEffect(hoverShadow);
        });

        okButton.setOnMouseExited(e -> {
            okButton.setScaleX(1.0);
            okButton.setScaleY(1.0);
            okButton.setEffect(normalShadow);
        });

        okButton.setOnAction(e -> hideInGameDialog(goToStartAfterClose));

        inner.getChildren().addAll(header, messageBox, okButton);
        dialogPanel.getChildren().add(inner);

        dialogOverlay.getChildren().add(dialogPanel);
        dialogOverlay.setVisible(true);
        dialogOverlay.toFront();

        dialogPanel.setOpacity(0);
        dialogPanel.setScaleX(0.94);
        dialogPanel.setScaleY(0.94);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), dialogPanel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(220), dialogPanel);
        scaleIn.setFromX(0.94);
        scaleIn.setFromY(0.94);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);

        fadeIn.play();
        scaleIn.play();
    }

    private void hideInGameDialog(boolean goToStartAfterClose) {
        if (dialogOverlay == null || dialogPanel == null || dialogOverlay.getChildren().isEmpty()) {
            return;
        }

        FadeTransition fadeOut = new FadeTransition(Duration.millis(160), dialogPanel);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(160), dialogPanel);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.96);
        scaleOut.setToY(0.96);

        fadeOut.setOnFinished(e -> {
            dialogOverlay.getChildren().clear();
            dialogOverlay.setVisible(false);
            dialogPanel = null;
            root.requestFocus();

            if (goToStartAfterClose) {
                app.stopBoardMusic();
                app.showStartScene();
            }
        });

        fadeOut.play();
        scaleOut.play();
    }

    private String getDialogSubtitle(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return "Monster-Lab Critical Alert";
            case WARNING:
                return "Monster-Lab Warning Signal";
            default:
                return "Monster-Lab Information";
        }
    }

    private String getDialogSectionTitle(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return "System Error";
            case WARNING:
                return "Warning";
            default:
                return "Information";
        }
    }

    private String getDialogIconText(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return "×";
            case WARNING:
                return "!";
            default:
                return "i";
        }
    }

    private String getDialogAccent(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return "#FF8FB9";
            case WARNING:
                return "#FFE57A";
            default:
                return "#76FFF0";
        }
    }

    private Color getDialogIconFill(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return Color.rgb(203, 69, 124, 0.96);
            case WARNING:
                return Color.rgb(224, 164, 52, 0.96);
            default:
                return Color.rgb(71, 132, 224, 0.96);
        }
    }

    private Color getDialogGlow(InGameDialogKind kind) {
        switch (kind) {
            case ERROR:
                return Color.rgb(255, 143, 185, 0.50);
            case WARNING:
                return Color.rgb(255, 229, 122, 0.45);
            default:
                return Color.rgb(115, 255, 245, 0.35);
        }
    }

    private ImageView createImageView(String relativePath) {
        Image image = loadImageFile(relativePath);
        ImageView imageView = new ImageView();

        if (image != null) {
            imageView.setImage(image);
        }

        imageView.setPreserveRatio(false);
        imageView.setMouseTransparent(true);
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

            System.out.println("Image not found: " + relativePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Parent getRoot() {
        return root;
    }

    private enum InGameDialogKind {
        INFO,
        WARNING,
        ERROR
    }

    private static class ImageButton extends StackPane {

        private final Image normalImage;
        private final Image hoverImage;
        private final Image pressedImage;
        private final Image disabledImage;

        private final ImageView imageView;

        private Runnable action;
        private boolean selected = false;
        private boolean buttonDisabled = false;

        ImageButton(String normalPath, String hoverPath, String pressedPath, String disabledPath, double width, double height) {
            normalImage = loadImage(normalPath);
            hoverImage = loadImage(hoverPath);
            pressedImage = loadImage(pressedPath);
            disabledImage = loadImage(disabledPath);

            imageView = new ImageView(normalImage);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(false);

            getChildren().add(imageView);
            setPickOnBounds(true);

            setOnMouseEntered(e -> {
                if (!buttonDisabled && !selected && hoverImage != null) {
                    imageView.setImage(hoverImage);
                }
            });

            setOnMouseExited(e -> {
                if (!buttonDisabled) {
                    refreshImage();
                }
            });

            setOnMousePressed(e -> {
                if (!buttonDisabled && pressedImage != null) {
                    imageView.setImage(pressedImage);
                }
            });

            setOnMouseReleased(e -> {
                if (!buttonDisabled) {
                    refreshImage();
                    if (contains(e.getX(), e.getY()) && action != null) {
                        action.run();
                    }
                }
            });
        }

        void setOnAction(Runnable action) {
            this.action = action;
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            refreshImage();
        }

        private void refreshImage() {
            if (buttonDisabled && disabledImage != null) {
                imageView.setImage(disabledImage);
            } else if (selected && pressedImage != null) {
                imageView.setImage(pressedImage);
            } else {
                imageView.setImage(normalImage);
            }
        }

        private static Image loadImage(String relativePath) {
            try {
                URL classpathUrl = ImageButton.class.getClassLoader().getResource(relativePath);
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
    }
}