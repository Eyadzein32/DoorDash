# DoorDasH: Scare vs Laugh Touchdown

A two-player board game set in the world of Monsters, Inc., written in Java with a JavaFX interface.
Pick a side (Scarers or Laughers), roll the dice across a 100-cell factory floor, collect energy from the doors and reach the last cell with 1,000 energy before your rival does.

Made for **CS4 (Computer Science 4)** at the German University in Cairo, Spring 2026.

![The game board mid-match](docs/screenshots/board.webp)

| Main menu | Choosing a side |
| --- | --- |
| ![Main menu](docs/screenshots/menu.webp) | ![Laugher and Scarer doors](docs/screenshots/roles.webp) |

## How to play

1. Click **Start Game** and pick a door: **Laugher** or **Scarer**. You get a random monster from that side, and your opponent gets one from the other side.
2. Players take turns on the same screen. On your turn, press **Roll Dice / End Turn** to roll a 1–6 and move along the board.
3. Tick **Use Powerup Before Roll** to spend 500 energy on your monster's power before moving.
4. **To win:** stand on cell 99 with at least **1,000 energy**.

The board is a 10×10 snake path from cell 0 to cell 99. Each cell does something when you land on it:

| Cell | What happens |
| --- | --- |
| **Door** | Gives energy to monsters of the door's role and takes it from the other role. Your teammates stationed on the board get the same boost. Each door works once. |
| **Monster** | A monster stationed on the board. An ally triggers your power for free. A rival with less energy than you swaps the difference with you. |
| **Conveyor belt** | Carries you forward. |
| **Contamination sock** | Sends you back and costs you 100 energy. |
| **Card** | Draws a card from the deck. |

You can't land on the cell your opponent is standing on.

### The monsters

Every monster is one of four types, each with its own movement, energy rule and power:

| Type | Monsters | How it moves | Energy | Power (500 energy) |
| --- | --- | --- | --- | --- |
| **Dynamo** | Sulley, Yeti | Normal | Every gain or loss counts double | **Freeze:** the opponent skips a turn |
| **Dasher** | Mike Wazowski, Fungus | Twice as far | Normal | **Momentum Rush:** three times as far for 3 turns |
| **Schemer** | Randall, Waternoose | Normal | +10 on every change | **Chain Attack:** steals 10 from the opponent and from every stationed monster |
| **MultiTasker** | Celia, Roz | Half as far | +200 on every change | **Focus Mode:** normal speed for 2 turns |

### The cards

| Card | Effect |
| --- | --- |
| Position Swap | Swap places with the opponent if they're ahead |
| Super Shield | Blocks the next energy loss |
| Small Snatcher / Sneaky Thief | Steal 50 / 100 energy from the opponent |
| Contamination Code | You go back to the start |
| 2319 Alert | Your opponent goes back to the start |
| Mind Scramble / Total Confusion | Both players swap roles for 2 / 3 turns |

## How it's built

The project has two layers: a game engine that knows nothing about the screen, and a JavaFX GUI on top of it.

```
src/game/
├── engine/
│   ├── Game.java            turns, dice, power-ups and the win check
│   ├── Board.java           the 100 cells, the card deck and movement
│   ├── Constants.java       board layout, costs and win conditions
│   ├── monsters/            Monster (abstract) → Dynamo, Dasher, Schemer, MultiTasker
│   ├── cells/               Cell → DoorCell, MonsterCell, CardCell, TransportCell → ConveyorBelt, ContaminationSock
│   ├── cards/               Card → SwapperCard, ShieldCard, EnergyStealCard, StartOverCard, ConfusionCard
│   ├── interfaces/          CanisterModifier, for cells that change a monster's energy
│   ├── exceptions/          InvalidMoveException, OutOfEnergyException, InvalidCSVFormat, ...
│   └── dataloader/          reads monsters.csv, cells.csv and cards.csv
└── gui/
    ├── MainApp.java          switches scenes and plays the music
    ├── controller/           GameController
    └── view/                 IntroView, StartView, CountdownView, GameView, BoardView, WinView, dialogs
```

Notes on the design:

- **Inheritance and polymorphism.** Each monster type overrides `move()`, `setEnergy()` and `executePowerupEffect()`. Each cell overrides `onLand()`. The engine never checks which type it is dealing with.
- **Data-driven content.** Monsters, door and transport cells and the card deck are loaded from the CSV files, so the game can be rebalanced without changing code.
- **Custom exceptions** for invalid moves, running out of energy and bad CSV rows. The GUI shows these as in-game messages.
- **The GUI** is plain JavaFX:
  - every screen is drawn from the artwork in `src/assets`;
  - fade and scale transitions between screens;
  - a countdown before the match;
  - a live event log;
  - info panels for both players and for the cell under the cursor;
  - music and sound effects.

**Stack:** Java 21 · JavaFX 21 (controls, media) · CSV data files

## Run it

You need **JDK 21** and the **JavaFX 21 SDK** ([download it here](https://gluonhq.com/products/javafx/)). Point `PATH_TO_FX` at the SDK's `lib` folder, then run these from the project root:

```bash
export PATH_TO_FX=/path/to/javafx-sdk-21/lib

javac --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.media -d bin $(find src -name "*.java")
cp -r src/assets bin/
java --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.media -cp bin game.gui.MainApp
```

Run it from the project root, because the game reads the three CSV files from the working directory.

In VS Code, set `PATH_TO_FX` in your environment and use the **DoorDash** launch configuration in `.vscode/launch.json`.

**Dev shortcuts during a match:** <kbd>W</kbd> moves the current monster to cell 99, and <kbd>X</kbd> sets its energy to 1,000.

## Credits

A university course project. Monsters, Inc. and its characters belong to Disney and Pixar; they are used here only for a non-commercial student project.
