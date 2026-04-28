package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerListener;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.Array;

public class GamepadMappingScreen extends BaseScreen {
    private Label messageLabel;
    private Array<String> mappingNames;
    private int currentStep;
    private Controller targetController;
    private ControllerMapping mapping;

    // Steps to map: Up, Down, Left, Right, Button A (Action), Button B (Restart/Back), Button X (Mute)
    private enum MappingStep {
        UP("Push D-Pad Up"),
        DOWN("Push D-Pad Down"),
        LEFT("Push D-Pad Left"),
        RIGHT("Push D-Pad Right"),
        ACTION("Press Action Button (A)"),
        RESTART("Press Restart Button (B)"),
        MUTE("Press Mute Button (X)"),
        FINISHED("Mapping Finished!");

        public final String prompt;
        MappingStep(String prompt) {
            this.prompt = prompt;
        }
    }

    private MappingStep step;
    private int[] results; // Stores button codes for each step

    @Override
    public void initialize() {
        step = MappingStep.UP;
        results = new int[7];

        messageLabel = new Label("Please connect a controller and press any button", BaseGame.labelStyle);
        uiTable.add(messageLabel).expand().center();

        uiTable.row();
        TextButton backButton = new TextButton("Back to Menu", BaseGame.textButtonStyle);
        backButton.addListener((Event e) -> {
            if (!isTouchDownEvent(e)) return false;
            StarfishGame.setActiveScreen(new MenuScreen());
            return true;
        });
        uiTable.add(backButton).pad(20);

        // Check if controller is already connected
        if (Controllers.getControllers().size > 0) {
            targetController = Controllers.getControllers().first();
            updatePrompt();
        }
    }

    private void updatePrompt() {
        if (targetController != null) {
            messageLabel.setText("Controller: " + targetController.getName() + "\n" + step.prompt);
        }
    }

    @Override
    public void update(float dt) {}

    @Override
    public void connected(Controller controller) {
        if (targetController == null) {
            targetController = controller;
            updatePrompt();
        }
    }

    @Override
    public void disconnected(Controller controller) {
        if (targetController == controller) {
            targetController = null;
            messageLabel.setText("Controller disconnected. Please reconnect.");
        }
    }

    @Override
    public boolean buttonDown(Controller controller, int buttonCode) {
        if (targetController == null) targetController = controller;
        if (targetController != controller) return false;

        if (step.ordinal() < 7) {
            results[step.ordinal()] = buttonCode;
            nextStep();
            return true;
        }

        if (step == MappingStep.FINISHED) {
            StarfishGame.setActiveScreen(new MenuScreen());
        }

        return false;
    }

    private void nextStep() {
        int nextOrdinal = step.ordinal() + 1;
        if (nextOrdinal < MappingStep.values().length) {
            step = MappingStep.values()[nextOrdinal];
            if (step == MappingStep.FINISHED) {
                saveMapping();
            }
            updatePrompt();
        }
    }

    private void saveMapping() {
        // In a real implementation, you'd save these to Preferences
        // and use them in Turtle.java instead of the default mapping.
        BaseGame.preferences.putInteger("btn_up", results[0]);
        BaseGame.preferences.putInteger("btn_down", results[1]);
        BaseGame.preferences.putInteger("btn_left", results[2]);
        BaseGame.preferences.putInteger("btn_right", results[3]);
        BaseGame.preferences.putInteger("btn_action", results[4]);
        BaseGame.preferences.putInteger("btn_restart", results[5]);
        BaseGame.preferences.putInteger("btn_mute", results[6]);
        BaseGame.preferences.flush();
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void hide() {
        super.hide();
    }
}
