package fr.epitech.rabbithell.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import fr.epitech.rabbithell.GameScreen;
import fr.epitech.rabbithell.RabbitHellSurvivor;
import fr.epitech.rabbithell.Entity.combat.EvolutionLine;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class StarterSelectScreen implements Screen {
    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;
    private static final EvolutionLine[] STARTERS = EvolutionLine.values();

    private final RabbitHellSurvivor game;
    private int selectedIndex = 0;
    private final SpriteSheet[] sheets = new SpriteSheet[STARTERS.length];
    private final TextureRegion[] portraits = new TextureRegion[STARTERS.length];
    private OrthographicCamera cam;
    private Viewport viewport;
    private BitmapFont titleFont;
    private BitmapFont textFont;

    public StarterSelectScreen(RabbitHellSurvivor game) {
        this.game = game;
    }

    @Override
    public void show() {
        for (int i = 0; i < STARTERS.length; i++) {
            sheets[i] = new SpriteSheet(STARTERS[i].getSpritePath(0));
            portraits[i] = sheets[i].getSprite(0, 0);
        }

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        titleParameter.size = 48;
        titleParameter.color = Color.WHITE;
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

        cam = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, cam);
    }

    private boolean handleInputs() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedIndex = selectedIndex + 1;
            if (selectedIndex >= STARTERS.length) {
                selectedIndex = 0;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selectedIndex = selectedIndex - 1;
            if (selectedIndex < 0) {
                selectedIndex = STARTERS.length - 1;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game, STARTERS[selectedIndex]));
            return true;
        }
        return false;
    }

    @Override
    public void render(float delta) {
        if (handleInputs()) {
            return;
        }

        ScreenUtils.clear(0.08f, 0.04f, 0.15f, 1);
        viewport.apply();
        game.getBatch().setProjectionMatrix(cam.combined);
        game.getBatch().begin();

        titleFont.draw(game.getBatch(), "CHOISIS TON STARTER", 0, 800, WORLD_WIDTH, Align.center, false);

        float spacing = WORLD_WIDTH / (STARTERS.length + 1);
        for (int i = 0; i < STARTERS.length; i++) {
            float size;
            if (i == selectedIndex) {
                size = 220;
            } else {
                size = 150;
                game.getBatch().setColor(0.5f, 0.5f, 0.5f, 1f);
            }
            float x = spacing * (i + 1) - size / 2;
            float y = 450 - size / 2;
            game.getBatch().draw(portraits[i], x, y, size, size);
            game.getBatch().setColor(Color.WHITE);
        }

        EvolutionLine selected = STARTERS[selectedIndex];
        textFont.draw(game.getBatch(), selected.getName(0) + " - Type " + selected.getType(), 0, 280,
                WORLD_WIDTH, Align.center, false);
        textFont.draw(game.getBatch(), "< > pour choisir     ENTREE pour valider", 0, 120, WORLD_WIDTH,
                Align.center, false);
        game.getBatch().end();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, true);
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
        for (int i = 0; i < sheets.length; i++) {
            if (sheets[i] != null) {
                sheets[i].dispose();
                sheets[i] = null;
            }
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