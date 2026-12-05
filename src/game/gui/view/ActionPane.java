package game.gui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;

public class ActionPane extends HBox {

    private CheckBox usePowerupBox;
    private Button rollButton;
    private Button backButton;

    public ActionPane() {
        setSpacing(20);
        setPadding(new Insets(12));
        setAlignment(Pos.CENTER);

        usePowerupBox = new CheckBox("Use Powerup Before Roll");
        rollButton = new Button("Roll Dice / End Turn");
        backButton = new Button("Back To Start");

        getChildren().addAll(usePowerupBox, rollButton, backButton);
    }

    public CheckBox getUsePowerupBox() {
        return usePowerupBox;
    }

    public Button getRollButton() {
        return rollButton;
    }

    public Button getBackButton() {
        return backButton;
    }
}