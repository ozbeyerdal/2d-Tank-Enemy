# 2D Tank Battle Game

A 2D tank battle game written in **Java** with **Swing**, inspired by the classic arcade tank shooters. Defend your base, destroy the enemy tanks and clear all three stages.

<!-- Add a screenshot of the game here, for example: ![Gameplay](screenshot.png) -->

## Features

- **3 stages** with different wall layouts and increasing difficulty
- **Enemy AI:** enemy tanks move randomly, periodically head toward your base and fire at random intervals
- **6 power-ups:**
  - **Extra Life:** gain one life
  - **Star:** upgrade your tank
  - **Bomb:** destroy every enemy on screen
  - **Clock:** freeze all enemies for a short time
  - **Shovel:** temporarily reinforce the walls around your base
  - **Shield:** become invulnerable for a short time
- **Map editor:** draw your own map with the mouse and play it as Level 1
- **High score table:** scores are saved to a CSV file and listed in ranked order
- Pause / resume, main menu and in-game help screen

## Controls

| Key | Action |
| --- | --- |
| W / A / S / D | Move up / left / down / right |
| Space | Fire |
| P | Pause / resume |
| N | Start a new game |

## How to Run

Requires **Java 8 or later**. Run the commands from the project root folder, so the game can find the `assets` and `data` folders.

```bash
# Compile
javac -d out src/*.java

# Run
java -cp out Main
```

## Project Structure

```
├── src/      Java source code
├── assets/   Stage backgrounds and sprite sheets
└── data/     Custom map files and the high score table (scores.csv)
```

## Design

The game follows an object-oriented design:

- `GameObject` is the abstract base class for everything on the field.
- `Tank` extends `GameObject`. `PlayerTank` and `EnemyTank` extend `Tank`.
- `Bullet` and `PowerUp` extend `GameObject`.
- `GamePanel` runs the game loop on its own thread and handles keyboard input.
- `WallMap` loads the stages and custom maps.
- `MapEditorFrame` is the mouse-driven map editor.
- `ScoreManager` and `ScoreRecord` save, load and sort the high scores (`ScoreRecord` implements `Comparable`).

## Author

**Erdal Deniz Özbey**: [GitHub](https://github.com/ozbeyerdal) · [LinkedIn](https://www.linkedin.com/in/erdal-deniz-%C3%B6zbey-2ba19a286/)
