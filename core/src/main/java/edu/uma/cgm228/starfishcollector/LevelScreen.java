package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputEvent.Type;
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad.TouchpadStyle;
import com.badlogic.gdx.math.Vector2;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.math.MathUtils;

public class LevelScreen extends BaseScreen
{
    private Turtle turtle;
    private boolean win;
    private Label starfishLabel;

    private DialogBox dialogBox;

    private float audioVolume;
    private Sound waterDrop;
    private Music instrumental;
    private Music oceanSurf;
    private Button muteButton;
    private TextureRegion muteButtonRegion;
    private Touchpad touchpad;
    private boolean showControlStage;

    public void initialize()
    {
        BaseActor ocean = new BaseActor(0,0, mainStage);
        ocean.loadTexture( "water-border.jpg" );
        ocean.setSize(1200,900);
        BaseActor.setWorldBounds(ocean);

        turtle = new Turtle(20,20, mainStage);

        for (int i = 0; i < 4; i++) {
            spawnStarfish();
        }

        for (int i = 0; i < 4; i++) {
            spawnRock();
        }

        Sign sign1 = new Sign(20,400, mainStage);
        sign1.setText("West Starfish Bay");

        Sign sign2 = new Sign(600,300, mainStage);
        sign2.setText("East Starfish Bay");

        win = false;

        // user interface code

        starfishLabel = new Label("Starfish Left:", BaseGame.labelStyle);
        starfishLabel.setColor( Color.CYAN );

        ButtonStyle buttonStyle = new ButtonStyle();

        Texture buttonTex = BaseGame.assetManager.get("undo.png", Texture.class);
        TextureRegion buttonRegion =  new TextureRegion(buttonTex);
        buttonStyle.up = new TextureRegionDrawable( buttonRegion );

        Button restartButton = new Button( buttonStyle );
        restartButton.setColor( Color.CYAN );

        restartButton.addListener(
            (Event e) ->
            {
                if ( !isTouchDownEvent(e) )
                    return false;

                restartLevel();
                return true;
            }
        );

        ButtonStyle buttonStyle2 = new ButtonStyle();

        Texture buttonTex2 = BaseGame.assetManager.get("audio.png", Texture.class);
        muteButtonRegion =  new TextureRegion(buttonTex2);
        buttonStyle2.up = new TextureRegionDrawable( muteButtonRegion );

        muteButton = new Button( buttonStyle2 );
        muteButton.setColor( Color.CYAN );

        muteButton.addListener(
            (Event e) ->
            {
                if ( !isTouchDownEvent(e) )
                    return false;

                toggleMute();

                return true;
            }
        );

        uiTable.pad(10);
        uiTable.add(starfishLabel).top();
        uiTable.add().expandX().expandY();
        uiTable.add(muteButton).top();
        uiTable.add(restartButton).top();

        dialogBox = new DialogBox(0,0, uiStage);
        dialogBox.setBackgroundColor( Color.TAN );
        dialogBox.setFontColor( Color.BROWN );
        dialogBox.setDialogSize(600, 100);
        dialogBox.setFontScale(0.80f);
        dialogBox.alignCenter();
        dialogBox.setVisible(false);

        uiTable.row();
        uiTable.add(dialogBox).colspan(4);

        waterDrop    = BaseGame.assetManager.get("Water_Drop.ogg", Sound.class);
        instrumental = BaseGame.assetManager.get("Master_of_the_Feast.ogg", Music.class);
        oceanSurf    = BaseGame.assetManager.get("Ocean_Waves.ogg", Music.class);

        audioVolume = BaseGame.preferences.getFloat("audio", 1.00f);
        updateMuteButton();
        instrumental.setLooping(true);
        instrumental.setVolume(audioVolume);
        instrumental.play();
        oceanSurf.setLooping(true);
        oceanSurf.setVolume(audioVolume);
        oceanSurf.play();

        console.setCommandExecutor(new LevelCommandExecutor(console, this));

        initializeControlArea();
    }

    public void restartLevel() {
        instrumental.stop();
        oceanSurf.stop();

        StarfishGame.setActiveScreen( new LevelScreen() );
    }

    public void toggleMute() {
        audioVolume = 1 - audioVolume;
        instrumental.setVolume( audioVolume );
        oceanSurf.setVolume( audioVolume );

        BaseGame.preferences.putFloat("audio", audioVolume);

        updateMuteButton();
    }

    private void initializeControlArea() {
        TouchpadStyle touchpadStyle = new TouchpadStyle();

        TextureRegionDrawable backgroundRegion = new TextureRegionDrawable(BaseGame.assetManager.get("Joystick.png", Texture.class));
        TextureRegionDrawable knobRegion = new TextureRegionDrawable(BaseGame.assetManager.get("SmallHandleFilled.png", Texture.class));
        touchpadStyle.background = backgroundRegion;
        touchpadStyle.knob = knobRegion;

        touchpad = new Touchpad(5, touchpadStyle);
    }

    public Rock spawnRock() {
        float x, y;
        boolean overlap;
        int attempts = 0;
        do {
            x = MathUtils.random(0, BaseActor.getWorldBounds().width - 100);
            y = MathUtils.random(0, BaseActor.getWorldBounds().height - 100);
            overlap = false;

            // Check distance from turtle
            if (Vector2.dst(x + 50, y + 50, turtle.getX() + turtle.getOriginX(), turtle.getY() + turtle.getOriginY()) < 150) {
                overlap = true;
            } else {
                // Check overlap with other rocks and starfish
                for (BaseActor actor : BaseActor.getList(mainStage, "Rock")) {
                    if (Vector2.dst(x + 50, y + 50, actor.getX() + actor.getOriginX(), actor.getY() + actor.getOriginY()) < 100) {
                        overlap = true;
                        break;
                    }
                }
                if (!overlap) {
                    for (BaseActor actor : BaseActor.getList(mainStage, "Starfish")) {
                        if (Vector2.dst(x + 50, y + 50, actor.getX() + actor.getOriginX(), actor.getY() + actor.getOriginY()) < 100) {
                            overlap = true;
                            break;
                        }
                    }
                }
            }
            attempts++;
        } while (overlap && attempts < 100);

        return new Rock(x, y, mainStage);
    }

    public Starfish spawnStarfish() {
        float x, y;
        boolean overlap;
        int attempts = 0;
        do {
            x = MathUtils.random(0, BaseActor.getWorldBounds().width - 100);
            y = MathUtils.random(0, BaseActor.getWorldBounds().height - 100);
            overlap = false;

            // Check distance from turtle
            if (Vector2.dst(x + 50, y + 50, turtle.getX() + turtle.getOriginX(), turtle.getY() + turtle.getOriginY()) < 150) {
                overlap = true;
            } else {
                // Check overlap with other rocks and starfish
                for (BaseActor actor : BaseActor.getList(mainStage, "Rock")) {
                    if (Vector2.dst(x + 50, y + 50, actor.getX() + actor.getOriginX(), actor.getY() + actor.getOriginY()) < 100) {
                        overlap = true;
                        break;
                    }
                }
                if (!overlap) {
                    for (BaseActor actor : BaseActor.getList(mainStage, "Starfish")) {
                        if (Vector2.dst(x + 50, y + 50, actor.getX() + actor.getOriginX(), actor.getY() + actor.getOriginY()) < 100) {
                            overlap = true;
                            break;
                        }
                    }
                }
            }
            attempts++;
        } while (overlap && attempts < 100);

        return new Starfish(x, y, mainStage);
    }

    @Override
    public void resize(int width, int height)
    {
        super.resize(width, height);

        int leftGutterWidth = mainStage.getViewport().getLeftGutterWidth();
        int bottomGutterHeight = mainStage.getViewport().getBottomGutterHeight();

        showControlStage = false;
        controlTable.clearChildren();

        if (leftGutterWidth >= 100)
        {
            showControlStage = true;
            controlTable.add(touchpad).size(leftGutterWidth, leftGutterWidth).expand().left().bottom();
        }
        else if (bottomGutterHeight >= 100)
        {
            showControlStage = true;
            controlTable.add(touchpad).size(bottomGutterHeight, bottomGutterHeight).expand().left().bottom();
        }
    }

    private void updateMuteButton() {
        if (audioVolume == 1)
            muteButtonRegion.setTexture(BaseGame.assetManager.get("audio.png", Texture.class));
        else
            muteButtonRegion.setTexture(BaseGame.assetManager.get("audio-muted.png", Texture.class));
    }

    public void update(float dt)
    {
        for (BaseActor rockActor : BaseActor.getList(mainStage, "Rock"))
            turtle.preventOverlap(rockActor);

        for (BaseActor starfishActor : BaseActor.getList(mainStage, "Starfish"))
        {
            Starfish starfish = (Starfish)starfishActor;
            if ( turtle.overlaps(starfish) && !starfish.collected )
            {
                starfish.collected = true;
                waterDrop.play(audioVolume);
                starfish.clearActions();
                starfish.addAction( Actions.fadeOut(1) );
                starfish.addAction( Actions.after( Actions.removeActor() ) );

                Whirlpool whirl = new Whirlpool(0,0, mainStage);
                whirl.centerAtActor( starfish );
                whirl.setOpacity(0.25f);
            }
        }

        if ( BaseActor.count(mainStage, "Starfish") == 0 && !win )
        {
            win = true;
            BaseActor youWinMessage = new BaseActor(0,0,uiStage);
            youWinMessage.loadTexture("you-win.png");
            youWinMessage.centerAtPosition(Gdx.graphics.getWidth()/2f,Gdx.graphics.getHeight()/2f);
            youWinMessage.setOpacity(0);
            youWinMessage.addAction( Actions.delay(1) );
            youWinMessage.addAction( Actions.after( Actions.fadeIn(1) ) );
        }

        starfishLabel.setText("Starfish Left: " + BaseActor.count(mainStage, "Starfish"));

        for ( BaseActor signActor : BaseActor.getList(mainStage, "Sign") )
        {
            Sign sign = (Sign)signActor;

            turtle.preventOverlap(sign);
            boolean nearby = turtle.isWithinDistance(4, sign);

            if ( nearby && !sign.isViewing() )
            {
                dialogBox.setText( sign.getText() );
                dialogBox.setVisible( true );
                sign.setViewing( true );
            }

            if (sign.isViewing() && !nearby)
            {
                dialogBox.setText( " " );
                dialogBox.setVisible( false );
                sign.setViewing( false );
            }
        }

        if (showControlStage)
        {
            Vector2 direction = new Vector2(touchpad.getKnobPercentX(), touchpad.getKnobPercentY());
            float length = direction.len();
            if (length > 0) {
                turtle.setSpeed(100 * length);
                turtle.setMotionAngle(direction.angle());
            }
        }
    }

    @Override
    public boolean buttonUp(Controller controller, int buttonCode) {
        int btnRestart = BaseGame.preferences.getInteger("btn_restart", controller.getMapping().buttonB);
        int btnMute = BaseGame.preferences.getInteger("btn_mute", controller.getMapping().buttonX);

        if (buttonCode == btnRestart) {
            System.out.println("Restart button pressed");
            restartLevel();
        }

        if (buttonCode == btnMute) {
            System.out.println("Mute button pressed");
            toggleMute();
        }

        return false;
    }
}
