package fr.epitech.rabbithell;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import fr.epitech.rabbithell.ecrans.MainMenuScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class RabbitHellSurvivor extends Game {
    private SpriteBatch batch;
    private final AssetManager assets = new AssetManager();

    @Override
    public void create() {
        batch = new SpriteBatch();
        assets.load("map.png", Texture.class);
        setScreen(new MainMenuScreen(this));
    }

    public AssetManager getAssets() {
        return assets;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    @Override
    public void dispose() {
        super.dispose();

        Screen current = getScreen();
        if (current != null) {
            current.dispose();
        }
        assets.dispose();
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
    }
}