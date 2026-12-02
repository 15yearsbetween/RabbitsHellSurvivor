package fr.epitech.rabbithell.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;


import fr.epitech.rabbithell.RabbitHellSurvivor;

public class GameOverScreen implements Screen {
    private enum Option {
        RETRY, MENU
    }

    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;

    private final RabbitHellSurvivor game;
    private final float timeSurvived;
    private final int level;

    private OrthographicCamera cam;
    private Viewport viewport;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont textFont;
    private GlyphLayout titleLayout;
    private GlyphLayout messageLayout;
    private GlyphLayout statsLayout;
    private GlyphLayout retryLayout;
    private GlyphLayout menuLayout;
    private Option selectedOption;

    public GameOverScreen(RabbitHellSurvivor game, float timeSurvived, int level) {
        this.game = game;
        this.timeSurvived = timeSurvived;
        this.level = level;
    }

    @Override
    public void show() {
        selectedOption = Option.RETRY;

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        titleParameter.size = 64;
        titleParameter.color = new Color(0.85f, 0.2f, 0.3f, 1f);
        titleParameter.borderWidth = 3;
        titleParameter.borderColor = Color.BLACK;
        FreeTypeFontParameter textParameter = new FreeTypeFontParameter();
        textParameter.size = 24;
        textParameter.color = Color.WHITE;
        textParameter.borderWidth = 1;
        textParameter.borderColor = Color.BLACK;
        titleFont = generator.generateFont(titleParameter);
        textFont = generator.generateFont(textParameter);
        generator.dispose();

        int minutes = (int) (timeSurvived / 60);
        int seconds = (int) (timeSurvived % 60);
        String time = String.format("%02d:%02d", minutes, seconds);

        titleLayout = new GlyphLayout(titleFont, "GAME OVER");
        messageLayout = new GlyphLayout(textFont, "Le monde est tombe sous le controle de la Reine des Garennes...");
        statsLayout = new GlyphLayout(textFont, "Temps : " + time + "     Niveau : " + level);
        retryLayout = new GlyphLayout(textFont, "REJOUER");
        menuLayout = new GlyphLayout(textFont, "MENU");

        cam = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, cam);
        background = new Texture(Gdx.files.internal("ui/menu.png"));
    }

    private boolean handleInputs() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            if (selectedOption == Option.RETRY) {
                selectedOption = Option.MENU;
            } else {
                selectedOption = Option.RETRY;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (selectedOption == Option.RETRY) {
                game.setScreen(new StarterSelectScreen(game));
            } else {
                game.setScreen(new MainMenuScreen(game));
            }
            return true;
        }
        return false;
    }

    private float centerX(GlyphLayout layout) {
        return (WORLD_WIDTH - layout.width) / 2;
    }

    @Override
    public void render(float delta) {
        if (handleInputs()) {
            return;
        }

        int retryY = 380;
        int menuY = 300;

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        game.getBatch().setProjectionMatrix(cam.combined);
        game.getBatch().begin();

        game.getBatch().setColor(0.3f, 0.25f, 0.4f, 1f);
        game.getBatch().draw(background, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        game.getBatch().setColor(Color.WHITE);

        titleFont.draw(game.getBatch(), titleLayout, centerX(titleLayout), 700);
        textFont.draw(game.getBatch(), messageLayout, centerX(messageLayout), 590);
        textFont.draw(game.getBatch(), statsLayout, centerX(statsLayout), 520);
        textFont.draw(game.getBatch(), retryLayout, centerX(retryLayout), retryY);
        textFont.draw(game.getBatch(), menuLayout, centerX(menuLayout), menuY);

        if (selectedOption == Option.RETRY) {
            textFont.draw(game.getBatch(), ">", centerX(retryLayout) - 48, retryY);
        } else {
            textFont.draw(game.getBatch(), ">", centerX(menuLayout) - 48, menuY);
        }

        game.getBatch().end();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        disposeResources();
    }

    @Override
    public void dispose() {
        disposeResources();
    }

    private void disposeResources() {
        if (background != null) {
            background.dispose();
            background = null;
        }
        if (titleFont != null) {
            titleFont.dispose();
            titleFont = null;
        }
        if (textFont != null) {
            textFont.dispose();
            textFont = null;
        }
    }
}