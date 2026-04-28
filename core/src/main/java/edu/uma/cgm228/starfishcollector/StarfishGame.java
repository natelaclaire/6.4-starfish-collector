package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.strongjoshua.console.Console;
import com.strongjoshua.console.GUIConsole;

public class StarfishGame extends BaseGame
{


    public void create()
    {
        super.create();

        // Queue all assets for loading
        assetManager.load("rock.png", Texture.class);
        assetManager.load("sign.png", Texture.class);
        assetManager.load("undo.png", Texture.class);
        assetManager.load("audio.png", Texture.class);
        assetManager.load("audio-muted.png", Texture.class);
        assetManager.load("key-C.png", Texture.class);
        assetManager.load("water.jpg", Texture.class);
        assetManager.load("button.png", Texture.class);
        assetManager.load("dialog.png", Texture.class);
        assetManager.load("you-win.png", Texture.class);
        assetManager.load("starfish.png", Texture.class);
        assetManager.load("turtle-1.png", Texture.class);
        assetManager.load("turtle-2.png", Texture.class);
        assetManager.load("turtle-3.png", Texture.class);
        assetManager.load("turtle-4.png", Texture.class);
        assetManager.load("turtle-5.png", Texture.class);
        assetManager.load("turtle-6.png", Texture.class);
        assetManager.load("oceanside.png", Texture.class);
        assetManager.load("whirlpool.png", Texture.class);
        assetManager.load("turtle-big.png", Texture.class);
        assetManager.load("water-border.jpg", Texture.class);
        assetManager.load("dialog-translucent.png", Texture.class);
        assetManager.load("starfish-collector.png", Texture.class);
        assetManager.load("SmallHandleFilled.png", Texture.class);
        assetManager.load("Joystick.png", Texture.class);

        assetManager.load("Water_Drop.ogg", Sound.class);
        assetManager.load("Ocean_Waves.ogg", Music.class);
        assetManager.load("Master_of_the_Feast.ogg", Music.class);

        // Transition to LoadingScreen which will handle assetManager.update()
        setActiveScreen( new LoadingScreen() );
    }
}
