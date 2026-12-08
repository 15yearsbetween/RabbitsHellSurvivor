package fr.epitech.rabbithell.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

import fr.epitech.rabbithell.Entity.upgrade.HealUpgrade;
import fr.epitech.rabbithell.Entity.combat.ComboUpgrade;
import fr.epitech.rabbithell.Entity.combat.FusionUpgrade;
import fr.epitech.rabbithell.Entity.upgrade.MaxHpUpgrade;
import fr.epitech.rabbithell.Entity.upgrade.SpeedUpgrade;
import fr.epitech.rabbithell.Entity.Upgrade;
import fr.epitech.rabbithell.Entity.combat.Companion;
import fr.epitech.rabbithell.Entity.upgrade.CompanionLevelUpgrade;
import fr.epitech.rabbithell.Entity.combat.Trainer;

public class LevelUpMenu {
    private static final float WIDTH = 800;
    private static final float HEIGHT = 450;
    private static final float CARD_WIDTH = 140;
    private static final float CARD_HEIGHT = 220;

    private OrthographicCamera camera;
    private ShapeRenderer shapes;
    private BitmapFont titleFont;
    private BitmapFont textFont;
    private ArrayList<Upgrade> choices = new ArrayList<>();
    private int selectedIndex = 0;

    public LevelUpMenu() {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, WIDTH, HEIGHT);
        this.shapes = new ShapeRenderer();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel.ttf"));
        FreeTypeFontParameter titleParameter = new FreeTypeFontParameter();
        titleParameter.size = 28;
        titleParameter.color = Color.WHITE;
        titleParameter.borderWidth = 2;
        titleParameter.borderColor = Color.BLACK;
        FreeTypeFontParameter textParameter = new FreeTypeFontParameter();
        textParameter.size = 11;
        textParameter.characters += "’É";
        textParameter.color = Color.WHITE;
        textParameter.borderWidth = 1;
        textParameter.borderColor = Color.BLACK;
        this.titleFont = generator.generateFont(titleParameter);
        this.textFont = generator.generateFont(textParameter);
        this.textFont.getData().setScale(0.85f, 1f);
        generator.dispose();
    }

    public void open(Trainer trainer) {
        ArrayList<Upgrade> passives = new ArrayList<>();
        passives.add(new SpeedUpgrade());
        if (trainer.getHp_act() < trainer.getHp()) {
            passives.add(new HealUpgrade());
        }
        passives.add(new MaxHpUpgrade());
        Collections.shuffle(passives);

        // fusions (two elements) and combos (same element) follow the same rule: at most one offered
        List<Upgrade> fusions = new ArrayList<>(FusionUpgrade.available(trainer));
        fusions.addAll(ComboUpgrade.available(trainer));
        Collections.shuffle(fusions);

        ArrayList<Companion> team = new ArrayList<>(trainer.getTeam());
        team.removeIf(companion -> companion.getLevel() >= Companion.MAX_LEVEL);
        Collections.shuffle(team);

        choices.clear();
        choices.addAll(fusions.subList(0, Math.min(1, fusions.size())));
        for (Companion companion : team.subList(0, Math.min(2, team.size()))) {
            choices.add(new CompanionLevelUpgrade(companion));
        }
        int passiveCount = Math.min(passives.size(), 4 - choices.size());
        choices.addAll(passives.subList(0, passiveCount));
        if (choices.size() < 4) {
            choices.add(new Upgrade("Sac de randonnée", "+10 PV max et +10 de vitesse") {
                @Override
                public void apply(Trainer target) {
                    target.increaseMaxHp(10);
                    target.increaseSpeed(10);
                }
            });
        }
        selectedIndex = 0;
    }

    public Upgrade handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedIndex = selectedIndex + 1;
            if (selectedIndex >= choices.size()) {
                selectedIndex = 0;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selectedIndex = selectedIndex - 1;
            if (selectedIndex < 0) {
                selectedIndex = choices.size() - 1;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            return choices.get(selectedIndex);
        }
        return null;
    }

    public void draw(SpriteBatch batch) {
        float spacing = WIDTH / (choices.size() + 1);
        float cardY = (HEIGHT - CARD_HEIGHT) / 2 - 20;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.6f);
        shapes.rect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < choices.size(); i++) {
            float cardX = spacing * (i + 1) - CARD_WIDTH / 2;
            if (i == selectedIndex) {
                shapes.setColor(1f, 0.8f, 0.25f, 1f);
            } else {
                shapes.setColor(0.4f, 0.3f, 0.55f, 1f);
            }
            shapes.rect(cardX - 3, cardY - 3, CARD_WIDTH + 6, CARD_HEIGHT + 6);
            shapes.setColor(0.12f, 0.07f, 0.22f, 1f);
            shapes.rect(cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        titleFont.draw(batch, "NIVEAU SUPERIEUR !", 0, 410, WIDTH, Align.center, false);
        for (int i = 0; i < choices.size(); i++) {
            float cardX = spacing * (i + 1) - CARD_WIDTH / 2;
            Upgrade card = choices.get(i);
            textFont.draw(batch, card.getTitle(), cardX + 7, cardY + CARD_HEIGHT - 23, CARD_WIDTH - 14, Align.center, true);
            textFont.draw(batch, card.getDescription(), cardX + 7, cardY + 109, CARD_WIDTH - 14, Align.center, true);
        }
        textFont.draw(batch, "< >  pour choisir     ENTREE pour valider", 0, 40, WIDTH, Align.center, false);
        batch.end();
    }

    public void dispose() {
        shapes.dispose();
        titleFont.dispose();
        textFont.dispose();
    }
}