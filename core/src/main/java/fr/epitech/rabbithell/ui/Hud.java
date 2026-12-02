package fr.epitech.rabbithell.ui;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Align;

public class Hud {
    private static final float WIDTH = 800;
    private static final float HEIGHT = 450;
    private static final float XP_BAR_HEIGHT = 8;
    private static final float HP_BAR_HEIGHT = 5;

    private OrthographicCamera camera;
    private ShapeRenderer shapes;
    private BitmapFont font;
    

    public Hud() {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, WIDTH , HEIGHT);
        this.shapes = new ShapeRenderer();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = 14;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 1;
        parameter.borderColor = Color.BLACK;
        this.font = generator.generateFont(parameter);
        generator.dispose();
    }

    public void draw(Trainer trainer, OrthographicCamera worldCamera, float gameTime, SpriteBatch batch) {
        drawHpBar(trainer, worldCamera);
        drawXpBar(trainer);
        drawTexts(trainer, gameTime, batch);
    }

    private void drawHpBar(Trainer trainer, OrthographicCamera worldCamera) {
        float hpRatio = (float) trainer.getHp_act() / trainer.getHp();
        float width = (float) trainer.getSize();
        float x = trainer.getPositionX();
        float y = trainer.getPositionY() - 8;

        shapes.setProjectionMatrix(worldCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.1f, 0.05f, 0.2f, 1f);
        shapes.rect(x -1, y - 1, width + 2, HP_BAR_HEIGHT + 2);
        shapes.setColor(0.9f, 0.2f, 0.25f, 1f);
        shapes.rect(x, y, width * hpRatio, HP_BAR_HEIGHT);
        shapes.end();
    }

    private void drawXpBar(Trainer trainer) {
        float xpRatio = (float) trainer.getxp() / trainer.getXpToNextLevel();
        float x = 10;
        float width = WIDTH - 20;
        float y = HEIGHT - 14;


        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.1f, 0.05f, 0.2f, 1f);
        shapes.rect(x -2, y - 2, width + 4, XP_BAR_HEIGHT + 4);
        shapes.setColor(0.25f , 0.75f, 1f, 1f);
        shapes.rect(x, y, width * xpRatio, XP_BAR_HEIGHT);
        shapes.end();
    }
    private void drawTexts(Trainer trainer, float gameTime, SpriteBatch batch) {
        int minutes = (int) (gameTime / 60);
        int seconds = (int) (gameTime % 60);
        String time = String.format("%02d:%02d", minutes, seconds);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.draw(batch, "Niv. " + trainer.getLevel(), 10, HEIGHT - 22);
        font.draw(batch, time, 0, HEIGHT - 22, WIDTH, Align.center, false);
        batch.end();
    }

    

    public void dispose(){
        shapes.dispose();
        font.dispose();
    }
}