package fr.epitech.rabbithell.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import fr.epitech.rabbithell.RabbitHellSurvivor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;

/**
 * First screen of the application. Displayed after the application is created.
 */
public class MainMenuScreen implements Screen {
    private enum MenuOption {
        PLAY, QUIT
    }

    private final RabbitHellSurvivor game;
    private OrthographicCamera cam;
    private Viewport viewport;
    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;
    private Sprite menuSprite;
    private Texture menuTexture;
    private Music menuMusic;
    private BitmapFont title;
    private BitmapFont button;
    private BitmapFont selector;
    private GlyphLayout titleLayout;
    private GlyphLayout playLayout;
    private GlyphLayout quitLayout;
    private MenuOption selectedOption;

    public MainMenuScreen(RabbitHellSurvivor game) {
        this.game = game;
    }

    @Override
    public void show() {
        // Prepare your screen here.
        selectedOption = MenuOption.PLAY;
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        FreeTypeFontParameter buttonsParameter = new FreeTypeFontParameter();
        FreeTypeFontParameter selectorParameter = new FreeTypeFontParameter();
        titleParameter.size = 48;
        buttonsParameter.size = 24;
        selectorParameter.size = 24;
        titleParameter.borderWidth = 3;
        selectorParameter.borderWidth = 1;
        buttonsParameter.borderWidth = 1;
        titleParameter.color = Color.BLUE;
        buttonsParameter.color = Color.BLUE;
        selectorParameter.color = Color.BLUE;
        titleParameter.borderColor = Color.BLACK;
        buttonsParameter.borderColor = Color.BLACK;
        selectorParameter.borderColor = Color.BLACK;
        title = generator.generateFont(titleParameter);
        button = generator.generateFont(buttonsParameter);
        selector = generator.generateFont(selectorParameter);
        titleLayout = new GlyphLayout(title, "RABBIT HELL SURVIVOR");
        playLayout = new GlyphLayout(button, "PLAY");
        quitLayout = new GlyphLayout(button, "QUIT");
        generator.dispose();
        cam = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, cam);
        menuTexture = new Texture(Gdx.files.internal("ui/menu.png"));
        menuSprite = new Sprite(menuTexture);
        menuSprite.setSize(WORLD_WIDTH, WORLD_HEIGHT);
        // The music is optional: without the file, the menu simply stays silent.
        FileHandle menuMusicFile = Gdx.files.internal("music/menu.mp3");
        if (menuMusicFile.exists()) {
            menuMusic = Gdx.audio.newMusic(menuMusicFile);
            menuMusic.setLooping(true);
            menuMusic.setVolume(1.0f);
            menuMusic.play();
        } else {
            Gdx.app.log("Audio", "music/menu.mp3 absent : menu sans musique");
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0)
            return;
        viewport.update(width, height, true);
    }

    private boolean handleInputs() {
        if ((Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN))
                && selectedOption == MenuOption.PLAY) {
            selectedOption = MenuOption.QUIT;
        } else if ((Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN))
                && selectedOption == MenuOption.QUIT) {
            selectedOption = MenuOption.PLAY;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (selectedOption) {
                case PLAY:
                    if (!game.getAssets().isLoaded("map.png")) {
                        return false;
                    }
                    game.setScreen(new StarterSelectScreen(game));
                    return true;
                case QUIT:
                    Gdx.app.exit();
                    break;
            }
        }
        return false;
    }

    @Override
    public void render(float delta) {
        game.getAssets().update();
        if (handleInputs()) {
            return;
        }

        float titleX = (WORLD_WIDTH - titleLayout.width) / 2;
        float playX = (WORLD_WIDTH - playLayout.width) / 2;
        float quitX = (WORLD_WIDTH - quitLayout.width) / 2;
        int playY = 500;
        int quitY = 350;

        ScreenUtils.clear(1, 0, 0, 1);
        viewport.apply();
        game.getBatch().setProjectionMatrix(cam.combined);
        game.getBatch().begin();
        menuSprite.draw(game.getBatch());
        title.draw(game.getBatch(), titleLayout, titleX, 800);
        button.draw(game.getBatch(), playLayout, playX, playY);
        button.draw(game.getBatch(), quitLayout, quitX, quitY);
        switch (selectedOption) {
            case QUIT:
                float selectorX = quitX - 48;
                selector.draw(game.getBatch(), ">", selectorX, quitY);
                break;

            default:
                selectorX = playX - 48;
                selector.draw(game.getBatch(), ">", selectorX, playY);
                break;
        }
        game.getBatch().end();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        disposeResources();
    }

    @Override
    public void dispose() {
        disposeResources();
    }

    private void disposeResources() {
        if (menuTexture != null) {
            menuTexture.dispose();
            menuTexture = null;
        }
        if (title != null) {
            title.dispose();
            title = null;
        }
        if (button != null) {
            button.dispose();
            button = null;
        }
        if (selector != null) {
            selector.dispose();
            selector = null;
        }
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic =null;
        }
    }
}