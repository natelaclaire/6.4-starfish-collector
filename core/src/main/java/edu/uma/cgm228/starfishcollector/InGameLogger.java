package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.utils.Array;
import com.strongjoshua.console.Console;

public class InGameLogger implements ApplicationLogger {
    private final Array<String> logBuffer = new Array<>();
    private Console console;

    public InGameLogger(Console console) {
        this.console = console;
    }

    @Override
    public void log(String tag, String message) {
        console.log("[LOG] " + tag + ": " + message);
        System.out.println("[LOG] " + tag + ": " + message);
    }

    @Override
    public void log(String tag, String message, Throwable exception) {
        log(tag, message + " - " + exception.getMessage());
    }

    @Override
    public void error(String tag, String message) {
        console.log("[ERROR] " + tag + ": " + message);
        System.out.println("[ERROR] " + tag + ": " + message);
    }

    @Override
    public void error(String tag, String message, Throwable exception) {
        error(tag, message + " - " + exception.getMessage());
    }

    @Override
    public void debug(String tag, String message) {
        console.log("[DEBUG] " + tag + ": " + message);
        System.out.println("[DEBUG] " + tag + ": " + message);
    }

    @Override
    public void debug(String tag, String message, Throwable exception) {
        debug(tag, message + " - " + exception.getMessage());
    }

}
