package game.gui.view;

import game.engine.Game;
import game.engine.monsters.Monster;
import game.gui.MainApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class WinView {

    private BorderPane root;

    public WinView(MainApp app, Game game) {
        root = new BorderPane();

        Monster winner = game.getWinner();

        Label title = new Label("Game Won!");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 34));

        Label winnerName = new Label("Winner: " + winner.getName());
        winnerName.setFont(Font.font(22));

        Label winnerRole = new Label("Role: " + winner.getRole());
        Label playerEnergy = new Label("Player Final Energy: " + game.getPlayer().getEnergy());
        Label opponentEnergy = new Label("Opponent Final Energy: " + game.getOpponent().getEnergy());

        Button backBtn = new Button("Return To Start");
        backBtn.setOnAction(e -> app.showStartScene());

        VBox centerBox = new VBox(16, title, winnerName, winnerRole, playerEnergy, opponentEnergy, backBtn);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(30));

        root.setCenter(centerBox);
    }

    public Parent getRoot() {
        return root;
    }
}