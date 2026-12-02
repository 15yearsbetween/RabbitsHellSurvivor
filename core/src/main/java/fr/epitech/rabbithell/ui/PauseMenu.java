package fr.epitech.rabbithell.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

public class PauseMenu {
    public enum Action {
        NONE, RESUME, QUIT
    }

    private enum Option {
        RESUME, QUIT
    }
    
    private static final float WIDTH = 800;
    private static final float HEIGHT = 450;

    private OrthographicCamera camera;
    private ShapeRenderer shapes;
    private BitmapFont titleFont;
    private BitmapFont textFont;
    private Option selectedOption = Option.RESUME;

    public PauseMenu() {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, WIDTH, HEIGHT);
        this.shapes = new ShapeRenderer();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        titleParameter.size = 32;
        titleParameter.color = Color.WHITE;
        titleParameter.borderWidth = 2;
        titleParameter.borderColor = Color.BLACK;
        FreeTypeFontParameter textParameter = new FreeTypeFontParameter();
        textParameter.size = 16;
        textParameter.color = Color.WHITE;
        textParameter.borderWidth = 1;
        textParameter.borderColor = Color.BLACK;
        this.titleFont = generator.generateFont(titleParameter);
        this.textFont = generator.generateFont(textParameter);
        generator.dispose();
    }

    public void reset() {
        this.selectedOption = Option.RESUME;
    }
    
    public Action handleInput() {
        if(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)){
            return Action.RESUME;
        }
        if(Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)){
            if (selectedOption == Option.RESUME) {
                selectedOption = Option.QUIT;
            } else {
                selectedOption = Option.RESUME;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)){
            if (selectedOption == Option.RESUME) {
                return Action.RESUME;
            } else {
                return Action.QUIT;
            }
        }
        return Action.NONE;
    }

    public void draw(SpriteBatch batch) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.6f);
        shapes.rect(0, 0, WIDTH, HEIGHT);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        titleFont.draw(batch, "PAUSE", 0, 300, WIDTH, Align.center, false);
        String resumeText = "REPRENDRE";
        String quitText = "MENU";
        if (selectedOption == Option.RESUME) {
            resumeText = "> REPRENDRE ";
        } else {
            quitText = "> MENU ";
        }
        textFont.draw(batch, resumeText, 0, 220, WIDTH, Align.center, false);
        textFont.draw(batch, quitText, 0, 180, WIDTH, Align.center, false);
        batch.end();
    }

    public void dispose() {
        shapes.dispose();
        titleFont.dispose();
        textFont.dispose();
    }
}