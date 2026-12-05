package game.gui.controller;

import java.io.IOException;

import game.engine.Game;
import game.engine.Role;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Monster;

public class GameController {

    private Game game;

    public GameController(Role selectedRole) throws IOException {
        this.game = new Game(selectedRole);
    }

    public Game getGame() {
        return game;
    }

    public Monster getPlayer() {
        return game.getPlayer();
    }

    public Monster getOpponent() {
        return game.getOpponent();
    }

    public Monster getCurrent() {
        return game.getCurrent();
    }

    public void playTurn(boolean usePowerup) throws OutOfEnergyException, InvalidMoveException {
        if (usePowerup) {
            game.usePowerup();
        }
        game.playTurn();
    }

    public Monster getWinner() {
        return game.getWinner();
    }
}