// aboaomak ya slim
package game.gui.view;

import java.io.File;
import java.net.URL;

import game.engine.Board;
import game.engine.Constants;
import game.engine.Role;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.monsters.Monster;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class BoardView extends GridPane {

    private static final double TILE_WIDTH = 64;
    private static final double TILE_HEIGHT = 49;

    private final Image normalTile;
    private final Image conveyorTile;
    private final Image contaminationTile;
    private final Image finalTile;

    private final Image scarerDoorTile;
    private final Image laugherDoorTile;

    private final Image genericCardTile;
    private final Image positionSwapCardTile;
    private final Image contaminationCodeCardTile;
    private final Image alert2319CardTile;
    private final Image smallSnatcherCardTile;
    private final Image sneakyThiefCardTile;
    private final Image megaDrainCardTile;
    private final Image superShieldCardTile;
    private final Image mindScrambleCardTile;
    private final Image totalConfusionCardTile;

    private final Image celiaMonsterTile;
    private final Image fungusMonsterTile;
    private final Image randallMonsterTile;
    private final Image rozMonsterTile;
    private final Image sullivanMonsterTile;
    private final Image waternooseMonsterTile;
    private final Image wazowskiMonsterTile;
    private final Image yetiMonsterTile;

    private final Image playerMarker;
    private final Image opponentMarker;

    public BoardView() {
        setHgap(2);
        setVgap(2);
        setPadding(new Insets(4));
        setAlignment(Pos.CENTER);
        setMouseTransparent(true);

        genericCardTile = loadImageFile("assets/images/board/Card cell.png");
        normalTile = loadImageFile("assets/images/board/normal cell.png");
        conveyorTile = loadImageFile("assets/images/board/convoyer cell.png");
        contaminationTile = loadImageFile("assets/images/board/contamination sock cell.png");
        finalTile = loadImageFile("assets/images/board/final cell.png");

        scarerDoorTile = loadImageFile("assets/images/board/scarer door cell.png");
        laugherDoorTile = loadImageFile("assets/images/board/laugher door cell.png");

        positionSwapCardTile = loadImageFile("assets/images/board/Position Swap card cell.png");
        contaminationCodeCardTile = loadImageFile("assets/images/board/Contamination Code card cell.png");
        alert2319CardTile = loadImageFile("assets/images/board/2319 Alert card cell.png");
        smallSnatcherCardTile = loadImageFile("assets/images/board/Small Snatcher card cell.png");
        sneakyThiefCardTile = loadImageFile("assets/images/board/Sneaky Thief card cell.png");
        megaDrainCardTile = loadImageFile("assets/images/board/Mega Drain card cell.png");
        superShieldCardTile = loadImageFile("assets/images/board/Super Shield card cell.png");
        mindScrambleCardTile = loadImageFile("assets/images/board/Mind Scramble card cell.png");
        totalConfusionCardTile = loadImageFile("assets/images/board/Total Confusion card cell.png");

        celiaMonsterTile = loadImageFile("assets/images/board/Celia cell.png");
        fungusMonsterTile = loadImageFile("assets/images/board/Fungus.png");
        randallMonsterTile = loadImageFile("assets/images/board/Randall cell.png");
        rozMonsterTile = loadImageFile("assets/images/board/Roz.png");
        sullivanMonsterTile = loadImageFile("assets/images/board/Sullivan cell.png");
        waternooseMonsterTile = loadImageFile("assets/images/board/Waternoose.png");
        wazowskiMonsterTile = loadImageFile("assets/images/board/Wazowski cell.png");
        yetiMonsterTile = loadImageFile("assets/images/board/Yeti.png");

        playerMarker = loadImageFile("assets/images/board/player marker.png");
        opponentMarker = loadImageFile("assets/images/board/oponent marker.png");
    }

    public void refresh(Board board, Monster player, Monster opponent) {
        getChildren().clear();

        Cell[][] cells = board.getBoardCells();

        for (int row = 0; row < Constants.BOARD_ROWS; row++) {
            for (int col = 0; col < Constants.BOARD_COLS; col++) {
                int index;
                if (row % 2 == 0) {
                    index = row * Constants.BOARD_COLS + col;
                } else {
                    index = row * Constants.BOARD_COLS + (Constants.BOARD_COLS - 1 - col);
                }

                Cell cell = cells[row][col];
                StackPane tile = createTile(cell, index, player, opponent);
                add(tile, col, row);
                setHalignment(tile, HPos.CENTER);
                setValignment(tile, VPos.CENTER);
            }
        }
    }

    private StackPane createTile(Cell cell, int index, Monster player, Monster opponent) {
        StackPane tile = new StackPane();
        tile.setPrefSize(TILE_WIDTH, TILE_HEIGHT);
        tile.setMinSize(TILE_WIDTH, TILE_HEIGHT);
        tile.setMaxSize(TILE_WIDTH, TILE_HEIGHT);

        Image tileImage = getTileImage(cell, index);
        if (tileImage != null) {
            ImageView bg = new ImageView(tileImage);
            bg.setFitWidth(TILE_WIDTH);
            bg.setFitHeight(TILE_HEIGHT);
            bg.setPreserveRatio(false);
            tile.getChildren().add(bg);
        }

        Label indexLabel = createLabel(String.valueOf(index), 10.5, "#1E1030");
        tile.getChildren().add(indexLabel);

        if (player != null && player.getPosition() == index && playerMarker != null) {
            ImageView marker = new ImageView(playerMarker);
            marker.setFitWidth(50);
            marker.setFitHeight(50);
            marker.setPreserveRatio(true);
            StackPane.setAlignment(marker, Pos.BOTTOM_LEFT);
            tile.getChildren().add(marker);
        }

        if (opponent != null && opponent.getPosition() == index && opponentMarker != null) {
            ImageView marker = new ImageView(opponentMarker);
            marker.setFitWidth(50);
            marker.setFitHeight(50);
            marker.setPreserveRatio(true);
            StackPane.setAlignment(marker, Pos.BOTTOM_RIGHT);
            tile.getChildren().add(marker);
        }

        return tile;
    }

    private Image getTileImage(Cell cell, int index) {
        if (index == 99 && finalTile != null) {
            return finalTile;
        }

        if (cell instanceof DoorCell) {
            DoorCell door = (DoorCell) cell;
            if (door.getRole() == Role.SCARER && scarerDoorTile != null) {
                return scarerDoorTile;
            }
            if (door.getRole() == Role.LAUGHER && laugherDoorTile != null) {
                return laugherDoorTile;
            }
        }

        if (cell instanceof MonsterCell) {
            Image monsterImage = getMonsterCellImage((MonsterCell) cell);
            if (monsterImage != null) {
                return monsterImage;
            }
        }

        if (cell instanceof CardCell) {
            Image cardImage = getCardCellImage(index);
            if (cardImage != null) {
                return cardImage;
            }
        }

        if (cell instanceof ConveyorBelt && conveyorTile != null) {
            return conveyorTile;
        }

        if (cell instanceof ContaminationSock && contaminationTile != null) {
            return contaminationTile;
        }

        return normalTile;
    }

    private Image getMonsterCellImage(MonsterCell monsterCell) {
        if (monsterCell == null || monsterCell.getCellMonster() == null || monsterCell.getCellMonster().getName() == null) {
            return null;
        }

        String name = monsterCell.getCellMonster().getName().trim().toLowerCase();

        if (name.contains("celia")) {
            return celiaMonsterTile;
        }
        if (name.contains("fungus")) {
            return fungusMonsterTile;
        }
        if (name.contains("randall") || name.contains("boggs")) {
            return randallMonsterTile;
        }
        if (name.contains("roz")) {
            return rozMonsterTile;
        }
        if (name.contains("sullivan") || name.contains("james p. sullivan") || name.contains("james")) {
            return sullivanMonsterTile;
        }
        if (name.contains("waternoose") || name.contains("henry j. waternoose") || name.contains("henry")) {
            return waternooseMonsterTile;
        }
        if (name.contains("wazowski") || name.contains("mike wazowski") || name.contains("mike")) {
            return wazowskiMonsterTile;
        }
        if (name.contains("yeti")) {
            return yetiMonsterTile;
        }

        return null;
    }

    private Image getCardCellImage(int index) {
        switch (index) {
            case 4:
                return positionSwapCardTile;
            case 12:
                return contaminationCodeCardTile;
            case 28:
                return alert2319CardTile;
            case 36:
                return smallSnatcherCardTile;
            case 48:
                return sneakyThiefCardTile;
            case 56:
                return megaDrainCardTile;
            case 60:
                return superShieldCardTile;
            case 76:
                return mindScrambleCardTile;
            case 86:
                return totalConfusionCardTile;
            case 90:
                return positionSwapCardTile;
            default:
                return genericCardTile;
        }
    }

    private Label createLabel(String text, double size, String color) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setFont(Font.font("Trebuchet MS", FontWeight.EXTRA_BOLD, size));
        label.setTextFill(Color.web(color));
        label.setStyle(
                "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.35), 2, 0.2, 0, 0), " +
                "dropshadow(gaussian, rgba(25,10,40,0.95), 4, 0.55, 0, 1);"
        );
        return label;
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

            System.out.println("Board asset not found: " + relativePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}