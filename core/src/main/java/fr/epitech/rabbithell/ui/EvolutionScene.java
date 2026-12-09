package fr.epitech.rabbithell.ui;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

import fr.epitech.rabbithell.Entity.combat.Companion;
import fr.epitech.rabbithell.graphics.SpriteSheet;

/**
 * Asks whether a companion should evolve, then plays the evolution like on the old handhelds:
 * both forms turn into black silhouettes, swap faster and faster, and the new form is revealed in colour.
 * Refusing locks the companion in its current form for good.
 */
public class EvolutionScene {
    private enum Phase { CHOICE, INTRO, FLICKER, REVEAL, REFUSED }

    private static final float WIDTH = 800;
    private static final float HEIGHT = 450;
    private static final float PICTURE_SIZE = 180;
    private static final float PANEL_SIZE = 230;
    private static final float INTRO_TIME = 1f;
    /** Time spent on each silhouette while they swap. */
    private static final float SWAP_TIME = 0.06f;
    /** Number of passes; pass n shows the new form n times, and the pause before it gets shorter. */
    private static final int PASSES = 6;
    private static final float FIRST_PAUSE = 0.34f;
    private static final float PAUSE_STEP = 0.05f;
    private static final float KEY_GUARD = 0.4f;

    private final OrthographicCamera camera;
    private final ShapeRenderer shapes;
    private final BitmapFont titleFont;
    private final BitmapFont textFont;

    private Companion companion;
    private String oldName;
    private SpriteSheet oldSheet;
    private SpriteSheet newSheet;
    private Phase phase;
    private float time;
    private boolean yesSelected;
    /** Moments (seconds since the start of the flicker) when the picture switches form. */
    private final List<Float> switches = new ArrayList<>();
    private float flickerLength;

    public EvolutionScene() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        shapes = new ShapeRenderer();
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        titleParameter.size = 16;
        titleParameter.color = Color.WHITE;
        titleParameter.borderWidth = 2;
        titleParameter.borderColor = Color.BLACK;
        FreeTypeFontParameter textParameter = new FreeTypeFontParameter();
        textParameter.size = 11;
        textParameter.characters += "’";
        textParameter.color = Color.WHITE;
        textParameter.borderWidth = 1;
        textParameter.borderColor = Color.BLACK;
        titleFont = generator.generateFont(titleParameter);
        textFont = generator.generateFont(textParameter);
        generator.dispose();
        buildTimeline();
    }

    /**
     * Same rhythm as the handheld games: each pass starts with a pause on the old form, then swaps
     * back and forth n times. The pauses shrink and the swaps multiply, so the flicker speeds up.
     */
    private void buildTimeline() {
        float t = 0;
        for (int pass = 1; pass <= PASSES; pass++) {
            t += Math.max(0.04f, FIRST_PAUSE - PAUSE_STEP * (pass - 1));
            for (int i = 0; i < pass; i++) {
                switches.add(t);
                t += SWAP_TIME;
                switches.add(t);
                t += SWAP_TIME;
            }
        }
        flickerLength = t + 0.25f;
    }

    public void open(Companion companion) {
        dispose(oldSheet);
        dispose(newSheet);
        this.companion = companion;
        this.oldName = companion.getName();
        this.oldSheet = new SpriteSheet(companion.getSpritePath());
        this.newSheet = null;
        this.phase = Phase.CHOICE;
        this.time = 0;
        this.yesSelected = true;
    }

    /** Reads the keys and advances the animation. Returns true once the scene is over. */
    public boolean handleInput() {
        time += Gdx.graphics.getDeltaTime();
        boolean enter = time > KEY_GUARD && Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        switch (phase) {
            case CHOICE:
                if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
                    yesSelected = !yesSelected;
                }
                if (enter) {
                    if (yesSelected) {
                        newSheet = new SpriteSheet(companion.getNextSpritePath());
                        startPhase(Phase.INTRO);
                    } else {
                        companion.refuseEvolution();
                        startPhase(Phase.REFUSED);
                    }
                }
                return false;
            case INTRO:
                if (time >= INTRO_TIME) {
                    startPhase(Phase.FLICKER);
                }
                return false;
            case FLICKER:
                // ENTER skips the animation (the choice is already made)
                if (time >= flickerLength || enter) {
                    companion.evolve();
                    startPhase(Phase.REVEAL);
                }
                return false;
            default:
                return enter;
        }
    }

    private void startPhase(Phase next) {
        phase = next;
        time = 0;
    }

    /** During the flicker: is the new form on screen at this moment? */
    private boolean showsNewForm() {
        int passed = 0;
        for (float moment : switches) {
            if (time >= moment) {
                passed++;
            }
        }
        return passed % 2 == 1;
    }

    public void draw(SpriteBatch batch) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.7f);
        shapes.rect(0, 0, WIDTH, HEIGHT);
        // pale panel, so the black silhouettes stand out like on the handheld screen
        float panelX = (WIDTH - PANEL_SIZE) / 2;
        float panelY = 150;
        shapes.setColor(1f, 0.8f, 0.25f, 1f);
        shapes.rect(panelX - 4, panelY - 4, PANEL_SIZE + 8, PANEL_SIZE + 8);
        shapes.setColor(0.93f, 0.91f, 0.82f, 1f);
        shapes.rect(panelX, panelY, PANEL_SIZE, PANEL_SIZE);
        if (phase == Phase.CHOICE) {
            drawButton(WIDTH / 2 - 110, yesSelected);
            drawButton(WIDTH / 2 + 30, !yesSelected);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        boolean silhouette = phase == Phase.FLICKER;
        boolean newForm = phase == Phase.REVEAL || (phase == Phase.FLICKER && showsNewForm());
        TextureRegion picture = (newForm ? newSheet : oldSheet).getSprite(0, 0);
        if (silhouette) {
            batch.setColor(Color.BLACK);
        }
        batch.draw(picture, (WIDTH - PICTURE_SIZE) / 2, panelY + (PANEL_SIZE - PICTURE_SIZE) / 2,
                PICTURE_SIZE, PICTURE_SIZE);
        batch.setColor(Color.WHITE);
        drawTexts(batch);
        batch.end();
    }

    private void drawButton(float x, boolean selected) {
        if (selected) {
            shapes.setColor(1f, 0.8f, 0.25f, 1f);
        } else {
            shapes.setColor(0.4f, 0.3f, 0.55f, 1f);
        }
        shapes.rect(x - 3, 37, 86, 36);
        shapes.setColor(0.12f, 0.07f, 0.22f, 1f);
        shapes.rect(x, 40, 80, 30);
    }

    private void drawTexts(SpriteBatch batch) {
        switch (phase) {
            case CHOICE:
                titleFont.draw(batch, oldName + " peut évoluer !", 0, 425, WIDTH, Align.center, false);
                textFont.draw(batch, "Si tu refuses, " + oldName + " gardera cette forme pour toujours,\n"
                        + "mais continuera de gagner des niveaux.", 0, 125, WIDTH, Align.center, false);
                textFont.draw(batch, "OUI", WIDTH / 2 - 110, 61, 80, Align.center, false);
                textFont.draw(batch, "NON", WIDTH / 2 + 30, 61, 80, Align.center, false);
                textFont.draw(batch, "< >  pour choisir     ENTREE pour valider", 0, 22, WIDTH, Align.center, false);
                break;
            case INTRO:
            case FLICKER:
                titleFont.draw(batch, "Quoi ? " + oldName + " évolue !", 0, 425, WIDTH, Align.center, false);
                break;
            case REVEAL:
                titleFont.draw(batch, oldName + " a évolué en " + companion.getName() + " !", 0, 425, WIDTH,
                        Align.center, false);
                drawContinue(batch);
                break;
            case REFUSED:
                titleFont.draw(batch, oldName + " garde sa forme.", 0, 425, WIDTH, Align.center, false);
                textFont.draw(batch, "Il n'évoluera plus, mais continue de progresser.", 0, 125, WIDTH, Align.center,
                        false);
                drawContinue(batch);
                break;
            default:
                break;
        }
    }

    private void drawContinue(SpriteBatch batch) {
        if (time > KEY_GUARD) {
            textFont.draw(batch, "ENTREE pour continuer", 0, 60, WIDTH, Align.center, false);
        }
    }

    private static void dispose(SpriteSheet sheet) {
        if (sheet != null) {
            sheet.dispose();
        }
    }

    public void dispose() {
        dispose(oldSheet);
        dispose(newSheet);
        oldSheet = null;
        newSheet = null;
        shapes.dispose();
        titleFont.dispose();
        textFont.dispose();
    }
}
