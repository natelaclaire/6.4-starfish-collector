package edu.uma.cgm228.starfishcollector;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.math.MathUtils;

public class Turtle extends BaseActor
{
    public Turtle(float x, float y, Stage s)
    {
        super(x,y,s);

        String[] filenames =
            {"turtle-1.png", "turtle-2.png", "turtle-3.png",
                "turtle-4.png", "turtle-5.png", "turtle-6.png"};

        loadAnimationFromFiles(filenames, 0.1f, true);

        setAcceleration(400);
        setMaxSpeed(100);
        setDeceleration(400);

        setBoundaryPolygon(8);
    }

    public void act(float dt)
    {
        super.act( dt );

        // Keyboard and controller input only if console is not active
        BaseScreen activeScreen = (BaseScreen)BaseGame.getActiveScreen();
        if (activeScreen != null && activeScreen.isConsoleVisible()) {
            // skip input
        } else {
            // Keyboard input
            if (Gdx.input.isKeyPressed(Keys.LEFT) || Gdx.input.isKeyPressed(Keys.A))
                accelerateAtAngle(180);
            if (Gdx.input.isKeyPressed(Keys.RIGHT) || Gdx.input.isKeyPressed(Keys.D))
                accelerateAtAngle(0);
            if (Gdx.input.isKeyPressed(Keys.UP) || Gdx.input.isKeyPressed(Keys.W))
                accelerateAtAngle(90);
            if (Gdx.input.isKeyPressed(Keys.DOWN) || Gdx.input.isKeyPressed(Keys.S))
                accelerateAtAngle(270);

            // Controller input
            for (Controller controller : Controllers.getControllers())
            {
                // Left Stick Movement
                float xAxis = controller.getAxis(controller.getMapping().axisLeftX);
                float yAxis = controller.getAxis(controller.getMapping().axisLeftY);

                if (Math.abs(xAxis) > 0.2f || Math.abs(yAxis) > 0.2f)
                {
                    // Invert yAxis because screen coordinates are usually y-down for sticks but libGDX is y-up
                    // However, axisLeftY usually returns positive for down.
                    float angle = MathUtils.atan2(-yAxis, xAxis) * MathUtils.radiansToDegrees;
                    accelerateAtAngle(angle);
                }

                // D-Pad Movement
                if (controller.getButton(controller.getMapping().buttonDpadLeft))
                    accelerateAtAngle(180);
                if (controller.getButton(controller.getMapping().buttonDpadRight))
                    accelerateAtAngle(0);
                if (controller.getButton(controller.getMapping().buttonDpadUp))
                    accelerateAtAngle(90);
                if (controller.getButton(controller.getMapping().buttonDpadDown))
                    accelerateAtAngle(270);
            }
        }

        applyPhysics(dt);

        setAnimationPaused( !isMoving() );

        if ( getSpeed() > 0 )
            setRotation( getMotionAngle() );

        boundToWorld();

        alignCamera();
    }

}
