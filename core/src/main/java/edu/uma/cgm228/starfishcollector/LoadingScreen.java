package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.graphics.Color;

public class LoadingScreen extends BaseScreen {
    private Label progressLabel;

    @Override
    public void initialize() {
        progressLabel = new Label("Loading: 0%", BaseGame.labelStyle);
        progressLabel.setColor(Color.CYAN);
        uiTable.add(progressLabel);
    }

    @Override
    public void update(float dt) {
        if (BaseGame.assetManager.update()) {
            BaseGame.setActiveScreen(new MenuScreen());
        } else {
            float progress = BaseGame.assetManager.getProgress();
            progressLabel.setText("Loading: " + (int) (progress * 100) + "%");
        }
    }
}
