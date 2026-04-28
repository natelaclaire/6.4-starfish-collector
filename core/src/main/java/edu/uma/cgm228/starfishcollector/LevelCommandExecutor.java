package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.Gdx;
import com.strongjoshua.console.Console;
import com.strongjoshua.console.CommandExecutor;
import com.strongjoshua.console.annotation.ConsoleDoc;

public class LevelCommandExecutor extends CommandExecutor {
    private Console console;
    private LevelScreen screen;

    public LevelCommandExecutor(Console console, LevelScreen screen) {
        this.console = console;
        this.screen = screen;
    }

    @ConsoleDoc(description = "Spawns a new starfish in the level at a random location") public void spawnStarfish() {
        screen.spawnStarfish();
    }

    @ConsoleDoc(description = "Spawns a new rock in the level at a random location") public void spawnRock() {
        screen.spawnRock();
    }

    @ConsoleDoc(description = "Toggles the game audio") public void toggleMute() {
        screen.toggleMute();
    }

    @ConsoleDoc(description = "Restarts the level") public void restartLevel() {
        screen.restartLevel();
    }

}
