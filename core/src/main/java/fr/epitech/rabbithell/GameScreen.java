package fr.epitech.rabbithell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;  
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import fr.epitech.rabbithell.ui.EvolutionScene;
import fr.epitech.rabbithell.ui.LevelUpMenu;
import fr.epitech.rabbithell.Entity.Upgrade;
import fr.epitech.rabbithell.Entity.combat.EvolutionLine;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;
import com.badlogic.gdx.math.Vector2;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.factory.EnemyFactory;
import fr.epitech.rabbithell.Entity.factory.EnemyFactory.EnemyType;
import fr.epitech.rabbithell.Entity.combat.Attack;
import fr.epitech.rabbithell.Entity.combat.FusionAttack;
import fr.epitech.rabbithell.Entity.pickup.Pickup;
import fr.epitech.rabbithell.Entity.combat.Companion;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.pickup.WildCompanion;
import fr.epitech.rabbithell.Entity.pickup.XpOrb;
import fr.epitech.rabbithell.collision.CollisionManager;
import fr.epitech.rabbithell.ecrans.GameOverScreen;
import fr.epitech.rabbithell.ecrans.MainMenuScreen;
import fr.epitech.rabbithell.ui.Hud;
import fr.epitech.rabbithell.ui.PauseMenu;

public class GameScreen implements Screen {

    private enum GameState {
        PLAYING, PAUSED, LEVEL_UP, EVOLUTION
    }

    private static final float TRAINER_SIZE = 50;

    private static final Vector2 FIRE_ZONE = new Vector2(1000, 7200);
    private static final Vector2 WATER_ZONE = new Vector2(7200, 7200);
    private static final Vector2 GRASS_ZONE = new Vector2(7200, 1000);
    private static final Vector2 ELECTRIC_ZONE = new Vector2(1000, 1000);

    private GameState state = GameState.PLAYING;
    private PauseMenu pauseMenu;
    private LevelUpMenu levelUpMenu;
    private EvolutionScene evolutionScene;

    private final RabbitHellSurvivor game;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private final SpriteBatch batch;
    private Texture map;
    private Texture orbTexture;
    private ArrayList<Pickup> pickups;
    private Hud hud;
    private boolean debugHitboxes;
    private ShapeRenderer hitboxRenderer;

    private Trainer trainer;
    private CollisionManager collisions;
    private ArrayList<Enemy> enemies = new ArrayList<>();

    private Music gameMusic;

    private static final float LAPEREAU_SPAWN_START = 0f;
    private static final float LAPIN_A_CROCS_SPAWN_START = 60f;
    private static final float LIEVRE_ENRAGE_SPAWN_START = 360f;
    private static final float LAPIN_TONNEAU_SPAWN_START = 660f;
    private static final float COMTE_LAPINOU_SPAWN_START = 300f;
    private static final float LAPIN_CUIRASSE_SPAWN_START = 600f;
    private static final float REINE_DES_GARENNES_SPAWN_START = 900f;

    private static final float INITIAL_SPAWN_INTERVAL = 1f;
    private static final float MIN_SPAWN_INTERVAL = 0.06f;
    private static final float SPAWN_INTERVAL_REDUCTION_PER_MINUTE = 0.05f;
    private static final float XP_DROP_CHANCE = 0.70f;
    private static final int XP_PER_ORB = 4;

    private record ScheduledSpawn(EnemyType enemy, float start) {
    }

    private static final ScheduledSpawn[] REGULAR_SPAWNS = {
        new ScheduledSpawn(EnemyType.LAPEREAU, LAPEREAU_SPAWN_START),
        new ScheduledSpawn(EnemyType.LAPIN_A_CROCS, LAPIN_A_CROCS_SPAWN_START),
        new ScheduledSpawn(EnemyType.LIEVRE_ENRAGE, LIEVRE_ENRAGE_SPAWN_START),
        new ScheduledSpawn(EnemyType.LAPIN_TONNEAU, LAPIN_TONNEAU_SPAWN_START)
    };
    private static final ScheduledSpawn[] BOSS_SPAWNS = {
        new ScheduledSpawn(EnemyType.COMTE_LAPINOU, COMTE_LAPINOU_SPAWN_START),
        new ScheduledSpawn(EnemyType.LAPIN_CUIRASSE, LAPIN_CUIRASSE_SPAWN_START),
        new ScheduledSpawn(EnemyType.REINE_DES_GARENNES, REINE_DES_GARENNES_SPAWN_START)
    };
    private EnemyFactory enemyFactory;
    private int nextBoss;

    private float gameTime = 0;
    private float spawnTimer = 0;
    private boolean hasSpawnedEnemy = false;
    private final EvolutionLine starterLine;

    public GameScreen(RabbitHellSurvivor game, EvolutionLine starterLine) {
        this.game = game;
        this.batch = game.getBatch();
        this.starterLine = starterLine;
    }

    @Override
    public void show() {
        if (map == null) {
            state = GameState.PLAYING;
            map = game.getAssets().get("map.png", Texture.class);
            camera = new OrthographicCamera();
            viewport = new FitViewport(800, 450, camera);
            collisions = new CollisionManager();

            // The music is optional: without the file, the game simply stays silent.
            FileHandle gameMusicFile = Gdx.files.internal("music/game.mp3");
            if (gameMusicFile.exists()) {
                gameMusic = Gdx.audio.newMusic(gameMusicFile);
                gameMusic.setLooping(true);
                gameMusic.setVolume(0.5f);
                gameMusic.play();
            } else {
                Gdx.app.log("Audio", "music/game.mp3 absent : partie sans musique");
            }

            gameTime = 0;
            spawnTimer = 0;
            hasSpawnedEnemy = false;

            nextBoss = 0;
            enemyFactory = new EnemyFactory();

            createTrainerWithStarter();

            orbTexture = new Texture(Gdx.files.internal("items/xp_orb.png"));
            pickups = new ArrayList<>();
            placeWildCompanion();

            hud = new Hud();
            pauseMenu = new PauseMenu();
            levelUpMenu = new LevelUpMenu();
            evolutionScene = new EvolutionScene();
        }

        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void createTrainerWithStarter() {
        float startX = map.getWidth() / 2f - TRAINER_SIZE / 2f;
        float startY = map.getHeight() / 2f - TRAINER_SIZE / 2f;
        trainer = new Trainer(startX, startY, TRAINER_SIZE, 100, 200, 0,
                new ArrayList<>(), new ArrayList<>(), "trainer", "trainer.png", collisions);
        trainer.addCompanion(createEquippedCompanion(starterLine, startX, startY));
    }

    private void placeWildCompanion() {
        // One wild companion per type zone, drawn at random among the lines of that type
        // (the starter line is left out of its own zone).
        placeRandomWildCompanion("Feu", FIRE_ZONE);
        placeRandomWildCompanion("Eau", WATER_ZONE);
        placeRandomWildCompanion("Plante", GRASS_ZONE);
        placeRandomWildCompanion("Electrique", ELECTRIC_ZONE);
    }

    private void placeRandomWildCompanion(String type, Vector2 zone) {
        ArrayList<EvolutionLine> candidates = new ArrayList<>(EvolutionLine.ofType(type));
        candidates.remove(starterLine);
        if (candidates.isEmpty()) {
            return;
        }
        EvolutionLine line = candidates.get(MathUtils.random(candidates.size() - 1));
        Companion wild = createEquippedCompanion(line, zone.x, zone.y);
        pickups.add(new WildCompanion(zone.x, zone.y, wild));
    }

    private Companion createEquippedCompanion(EvolutionLine line, float x, float y) {
        Companion companion = Companion.fromEvolutionLine(line, x, y, 40);
        companion.equipSpeciesAttack(trainer, enemies);
        return companion;
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            debugHitboxes = !debugHitboxes;
        }
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!handleInput()) {
            return;
        }

        if (state == GameState.PLAYING) {
            updateGame(delta);
            if (trainer.isDead()) {
                game.setScreen(new GameOverScreen(game, gameTime, trainer.getLevel()));
                return;
            }
        }

        drawWorld();
        if (debugHitboxes) {
            drawHitboxes();
        }
        hud.draw(trainer, camera, gameTime, batch);

        if (state == GameState.PAUSED) {
            pauseMenu.draw(batch);
        }
        if (state == GameState.LEVEL_UP) {
            levelUpMenu.draw(batch);
        }
        if (state == GameState.EVOLUTION) {
            evolutionScene.draw(batch);
        }
    }

    private boolean handleInput() {
        if (state == GameState.LEVEL_UP) {
            Upgrade chosen = levelUpMenu.handleInput();
            if (chosen != null) {
                chosen.apply(trainer);
                trainer.consumeLevelUp();
                continueAfterLevelUp();
            }
        } else if (state == GameState.EVOLUTION) {
            if (evolutionScene.handleInput()) {
                continueAfterLevelUp();
            }
        } else if (state == GameState.PAUSED) {
            PauseMenu.Action action = pauseMenu.handleInput();
            if (action == PauseMenu.Action.RESUME) {
                state = GameState.PLAYING;
            } else if (action == PauseMenu.Action.QUIT) {
                game.setScreen(new MainMenuScreen(game));
                return false;
            }
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            state = GameState.PAUSED;
            pauseMenu.reset();
        }
        return true;
    }

    /**
     * After a level-up choice: first ask about any companion ready to evolve, then show the
     * remaining level-ups, then resume the game.
     */
    private void continueAfterLevelUp() {
        for (Companion companion : trainer.getTeam()) {
            if (companion.canEvolve()) {
                evolutionScene.open(companion);
                state = GameState.EVOLUTION;
                return;
            }
        }
        if (trainer.hasPendingLevelUp()) {
            levelUpMenu.open(trainer);
            state = GameState.LEVEL_UP;
        } else {
            state = GameState.PLAYING;
        }
    }

    private void updateGame(float delta) {
        trainer.move(delta);
        trainer.companion_placement(delta);

        gameTime += delta;
        spawnTimer += delta;

        float spawnInterval = Math.max(MIN_SPAWN_INTERVAL,
                INITIAL_SPAWN_INTERVAL - gameTime / 60f * SPAWN_INTERVAL_REDUCTION_PER_MINUTE);

        EnemyType regular = regularEnemy();
        if (regular != null && (!hasSpawnedEnemy || spawnTimer >= spawnInterval)) {
            spawnEnemy(regular);
            spawnTimer = hasSpawnedEnemy ? spawnTimer - spawnInterval : 0f;
            hasSpawnedEnemy = true;
        }
        while (nextBoss < BOSS_SPAWNS.length && gameTime >= BOSS_SPAWNS[nextBoss].start()) {
            spawnEnemy(BOSS_SPAWNS[nextBoss++].enemy());
        }

        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            enemy.update(delta);

            if (collisions.overlaps(trainer, enemy)) {
                trainer.takeDamage(enemy.getcontactDamage(), delta);
            }
        }

        for (int i = pickups.size() - 1; i >= 0; i--) {
            Pickup pickup = pickups.get(i);
            if (collisions.overlaps(trainer, pickup)) {
                pickup.apply(trainer);
                pickups.remove(i);
            }
        }

        for (Companion companion : trainer.getTeam()) {
            companion.applyHits(enemies, delta);
        }
        for (FusionAttack fusion : trainer.getFusions()) {
            fusion.update(enemies, delta, viewport.getWorldWidth(), viewport.getWorldHeight());
        }
        for (Attack combo : trainer.getCombos()) {
            combo.update(delta);
            combo.applyHits(enemies, delta);
        }

        for (int i = enemies.size() - 1; i >= 0; i--) {
            if (enemies.get(i).isDead()) {
                Enemy deadEnemy = enemies.get(i);
                if (MathUtils.randomBoolean(XP_DROP_CHANCE)) {
                    pickups.add(new XpOrb(deadEnemy.getPositionX(), deadEnemy.getPositionY(), 20,
                            new TextureRegion(orbTexture), XP_PER_ORB));
                }

                enemies.remove(i);
            }
        }

        if (trainer.hasPendingLevelUp()) {
            state = GameState.LEVEL_UP;
            levelUpMenu.open(trainer);
        }
    }

    private void drawWorld() {
        viewport.apply();

        camera.position.set(
                trainer.getPositionX() + (float) trainer.getSize() / 2f,
                trainer.getPositionY() + (float) trainer.getSize() / 2f,
                0);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(map, 0, 0);
        for (FusionAttack fusion : trainer.getFusions()) {
            fusion.drawGround(batch);
        }
        for (Companion companion : trainer.getTeam()) {
            companion.drawGroundAttacks(batch);
        }
        for (Attack combo : trainer.getCombos()) {
            combo.drawGround(batch);
        }

        for (Pickup pickup : pickups) {
            batch.draw(pickup.getSprite(), pickup.getPositionX(), pickup.getPositionY(),
                    (float) pickup.getSize(), (float) pickup.getSize());
        }

        batch.draw(
                trainer.getSprite(),
                trainer.getPositionX(),
                trainer.getPositionY(),
                (float) trainer.getSize(),
                (float) trainer.getSize());

        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            Color statusTint = enemy.getStatusTint();
            if (statusTint != null) {
                batch.setColor(statusTint);
            }
            batch.draw(
                    enemy.getSprite(),
                    enemy.getPositionX(),
                    enemy.getPositionY(),
                    (float) enemy.getSize(),
                    (float) enemy.getSize());
            if (statusTint != null) {
                batch.setColor(Color.WHITE);
            }
        }

        for (Companion companion : trainer.getTeam()) {
            batch.draw(
                    companion.getSprite(),
                    companion.getPositionX(),
                    companion.getPositionY(),
                    (float) companion.getSize(),
                    (float) companion.getSize());
            companion.drawAttacks(batch);
        }
        for (Attack combo : trainer.getCombos()) {
            combo.draw(batch);
        }
        for (FusionAttack fusion : trainer.getFusions()) {
            fusion.drawForeground(batch);
        }

        batch.end();
    }

    private void drawHitboxes() {
        if (hitboxRenderer == null) {
            hitboxRenderer = new ShapeRenderer();
        }

        hitboxRenderer.setProjectionMatrix(camera.combined);
        hitboxRenderer.begin(ShapeRenderer.ShapeType.Line);
        hitboxRenderer.setColor(Color.GREEN);
        for (Enemy enemy : enemies) {
            Rectangle bounds = enemy.getHitbox();
            hitboxRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
        hitboxRenderer.setColor(Color.CYAN);
        for (Companion companion : trainer.getTeam()) {
            companion.drawAttackHitboxes(hitboxRenderer);
        }
        hitboxRenderer.end();
    }

    private EnemyType regularEnemy() {
        for (int i = REGULAR_SPAWNS.length - 1; i >= 0; i--) {
            ScheduledSpawn wave = REGULAR_SPAWNS[i];
            if (gameTime >= wave.start()) {
                if (wave.enemy() == EnemyType.LAPIN_A_CROCS) {
                    return MathUtils.randomBoolean() ? EnemyType.LAPEREAU : EnemyType.LAPIN_A_CROCS;
                }
                return wave.enemy();
            }
        }
        return null;
    }

    private void spawnEnemy(EnemyType spawn) {
        float left = trainer.getPositionX() + (float) trainer.getSize() / 2f - viewport.getWorldWidth() / 2f;
        float bottom = trainer.getPositionY() + (float) trainer.getSize() / 2f - viewport.getWorldHeight() / 2f;
        float right = left + viewport.getWorldWidth();
        float top = bottom + viewport.getWorldHeight();
        float spawnMargin = 20;
        float spawnX;
        float spawnY;

        float spawnLeft = left - spawn.getSize() - spawnMargin;
        float spawnBottom = bottom - spawn.getSize() - spawnMargin;
        float spawnWidth = right + spawnMargin - spawnLeft;
        float spawnHeight = top + spawnMargin - spawnBottom;
        float perimeterPosition = MathUtils.random(2f * (spawnWidth + spawnHeight));

        if (perimeterPosition < spawnWidth) {
            spawnX = spawnLeft + perimeterPosition;
            spawnY = spawnBottom;
        } else if (perimeterPosition < spawnWidth + spawnHeight) {
            spawnX = spawnLeft + spawnWidth;
            spawnY = spawnBottom + perimeterPosition - spawnWidth;
        } else if (perimeterPosition < 2f * spawnWidth + spawnHeight) {
            spawnX = spawnLeft + 2f * spawnWidth + spawnHeight - perimeterPosition;
            spawnY = spawnBottom + spawnHeight;
        } else {
            spawnX = spawnLeft;
            spawnY = spawnBottom + 2f * (spawnWidth + spawnHeight) - perimeterPosition;
        }

        enemies.add(enemyFactory.create(spawn, (int) spawnX, (int) spawnY, trainer));
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0 || viewport == null)
            return;
        viewport.update(width, height, false);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (hitboxRenderer != null) {
            hitboxRenderer.dispose();
            hitboxRenderer = null;
        }
        if (enemies != null) {
            enemies.clear();
        }

        if (pickups != null) {
            for (Pickup pickup : pickups) {
                pickup.dispose();
            }
            pickups.clear();
        }

        if (enemyFactory != null) {
            enemyFactory.dispose();
            enemyFactory = null;
        }

        if (gameMusic != null) {
            gameMusic.stop();
            gameMusic.dispose();
            gameMusic = null;
        }

        if (trainer != null) {
            trainer.dispose();
            trainer = null;
        }

        if (map != null) {
            map = null;
        }

        if (orbTexture != null) {
            orbTexture.dispose();
            orbTexture = null;
        }

        if (hud != null) {
            hud.dispose();
            hud = null;
        }

        if (pauseMenu != null) {
            pauseMenu.dispose();
            pauseMenu = null;
        }

        if (evolutionScene != null) {
            evolutionScene.dispose();
            evolutionScene = null;
        }
        if (levelUpMenu != null) {
            levelUpMenu.dispose();
            levelUpMenu = null;
        }
    }
}
