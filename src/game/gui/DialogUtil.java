package game.gui;

import game.gui.view.ThemedMessageDialog;
import javafx.stage.Window;

public class DialogUtil {

    private static Window owner;

    private DialogUtil() {
    }

    public static void setOwner(Window window) {
        owner = window;
    }

    public static void showInfo(String title, String message) {
        ThemedMessageDialog.show(owner, ThemedMessageDialog.DialogKind.INFO, title, message);
    }

    public static void showWarning(String title, String message) {
        ThemedMessageDialog.show(owner, ThemedMessageDialog.DialogKind.WARNING, title, message);
    }

    public static void showError(String title, String message) {
        ThemedMessageDialog.show(owner, ThemedMessageDialog.DialogKind.ERROR, title, message);
    }
}