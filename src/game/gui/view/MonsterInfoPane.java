package game.gui.view;

import game.engine.monsters.Dasher;
import game.engine.monsters.Monster;
import game.engine.monsters.MultiTasker;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class MonsterInfoPane extends VBox {

    public MonsterInfoPane() {
        setSpacing(8);
        setPadding(new Insets(12));
    }

    public void refresh(String header, Monster monster) {
        getChildren().clear();

        Label title = new Label(header);
        title.setFont(Font.font(20));

        Label name = new Label("Name: " + monster.getName());
        Label originalRole = new Label("Original Role: " + monster.getOriginalRole());
        Label currentRole = new Label("Current Role: " + monster.getRole());
        Label type = new Label("Type: " + monster.getClass().getSimpleName());
        Label energy = new Label("Energy: " + monster.getEnergy());
        Label position = new Label("Position: " + monster.getPosition());
        Label shield = new Label("Shield: " + monster.isShielded());
        Label frozen = new Label("Frozen: " + monster.isFrozen());
        Label confusion = new Label("Confusion Turns: " + monster.getConfusionTurns());

        getChildren().addAll(
                title, name, originalRole, currentRole, type,
                energy, position, shield, frozen, confusion
        );

        if (monster instanceof Dasher) {
            Dasher dasher = (Dasher) monster;
            getChildren().add(new Label("Momentum Turns: " + dasher.getMomentumTurns()));
        }

        if (monster instanceof MultiTasker) {
            MultiTasker multiTasker = (MultiTasker) monster;
            getChildren().add(new Label("Normal Speed Turns: " + multiTasker.getNormalSpeedTurns()));
        }
    }
}