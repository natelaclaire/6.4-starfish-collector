package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerListener;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputEvent.Type;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.strongjoshua.console.Console;
import com.strongjoshua.console.GUIConsole;

public abstract class BaseScreen implements Screen, InputProcessor, ControllerListener
{
    protected Stage mainStage;
    protected Stage uiStage;
    protected Table uiTable;
    protected Stage controlStage;
    protected Table controlTable;
    protected Console console;
    protected boolean showControlStage;

    public BaseScreen()
    {
        mainStage = new Stage(new FitViewport(800, 600));
        uiStage = new Stage(new ScreenViewport());

        uiTable = new Table();
        uiTable.setFillParent(true);
        uiStage.addActor(uiTable);

        controlStage = new Stage(new ScreenViewport());
        controlTable = new Table();
        controlTable.setFillParent(true);
        controlStage.addActor(controlTable);
        showControlStage = false;

        console = new GUIConsole();
        console.setSizePercent(100, 33);
        console.setPositionPercent(0, 67);
        console.setDisplayKeyID(Input.Keys.GRAVE);


        InGameLogger logger = new InGameLogger(console);
        Gdx.app.setApplicationLogger(logger);

        initialize();
    }

    public abstract void initialize();

    public abstract void update(float dt);

    public boolean isConsoleVisible()
    {
        return console.isVisible();
    }

    // Gameloop:
    // (1) process input (discrete handled by listener; continuous in update)
    // (2) update game logic
    // (3) render the graphics
    @Override
    public void render(float dt)
    {
        // act methods
        uiStage.act(dt);
        mainStage.act(dt);
        if (showControlStage)
            controlStage.act(dt);

        // defined by user
        update(dt);

        // clear the screen
        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // draw the graphics
        mainStage.getViewport().apply();
        mainStage.draw();
        uiStage.getViewport().apply();
        uiStage.draw();

        if (showControlStage) {
            controlStage.getViewport().apply();
            controlStage.draw();
        }

        console.draw();
    }

    // methods required by Screen interface
    @Override
    public void resize(int width, int height)
    {
        mainStage.getViewport().update(width, height);
        uiStage.getViewport().update(width, height, true);
        controlStage.getViewport().update(width, height, true);
    }

    @Override
    public void pause()   {  }

    @Override
    public void resume()  {  }

    @Override
    public void dispose() {  }

    /**
     *  Called when this becomes the active screen in a Game.
     *  Set up InputMultiplexer here, in case screen is reactivated at a later time.
     */
    @Override
    public void show()
    {
        InputMultiplexer im = (InputMultiplexer)Gdx.input.getInputProcessor();
        im.addProcessor(this);
        im.addProcessor(uiStage);
        im.addProcessor(mainStage);
        im.addProcessor(controlStage);
        Controllers.addListener(this);
    }

    /**
     *  Called when this is no longer the active screen in a Game.
     *  Screen class and Stages no longer process input.
     *  Other InputProcessors must be removed manually.
     */
    @Override
    public void hide()
    {
        InputMultiplexer im = (InputMultiplexer)Gdx.input.getInputProcessor();
        im.removeProcessor(this);
        im.removeProcessor(uiStage);
        im.removeProcessor(mainStage);
        im.removeProcessor(controlStage);
        Controllers.removeListener(this);
    }

    /**
     *  Useful for checking for touch-down events.
     */
    public boolean isTouchDownEvent(Event e)
    {
        return (e instanceof InputEvent) && ((InputEvent)e).getType().equals(Type.touchDown);
    }

    // methods required by InputProcessor interface
    @Override
    public boolean keyDown(int keycode)
    {

        return false;
    }

    @Override
    public boolean keyUp(int keycode)
    {

        return false;
    }

    @Override
    public boolean keyTyped(char c)
    {  return false;  }

    @Override
    public boolean mouseMoved(int screenX, int screenY)
    {  return false;  }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button)
    {  return false;  }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer)
    {  return false;  }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button)
    {  return false;  }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }

    @Override
    public boolean scrolled(float amountX, float amountY) { return false; }

    // ControllerListener methods
    @Override
    public void connected(Controller controller) {

    }

    @Override
    public void disconnected(Controller controller) {

    }

    @Override
    public boolean buttonDown(Controller controller, int buttonCode) {
        return false;
    }

    @Override
    public boolean buttonUp(Controller controller, int buttonCode) {
        return false;
    }

    @Override
    public boolean axisMoved(Controller controller, int axisCode, float value) {
        return false;
    }
}
