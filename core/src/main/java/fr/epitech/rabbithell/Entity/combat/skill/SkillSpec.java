package fr.epitech.rabbithell.Entity.combat.skill;

import com.badlogic.gdx.graphics.Color;

import fr.epitech.rabbithell.Entity.combat.AttackEffect;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

/**
 * Numbers describing one skill. Written as a chain of named values so each line of {@link Skill}
 * stays readable, e.g. {@code SkillSpec.image("attack/x.png").damage(12).cooldown(3f)}.
 * Every value has a sensible default; only the ones that matter for the skill need to be given.
 */
public final class SkillSpec {
    String image;
    int frames = 6;
    int damage = 10;
    float cooldown = 2f;
    float duration = 1f;
    float size = 40f;
    float range = 200f;
    float speed = 300f;
    int pierce = 1;
    float tick = 0.5f;
    AttackEffect effect = AttackEffect.NONE;
    float effectPower;
    Color tint;
    float heal;
    int loopFrames;
    float pictureScale = 1f;
    float pictureShiftY;
    float impactAt;
    Skill followUp;
    Keyword element;
    float frameTime = 0.1f;

    private SkillSpec(String image) {
        this.image = image;
    }

    /** Vertical strip used to draw the skill. */
    public static SkillSpec image(String path) {
        return new SkillSpec(path);
    }

    /** Path of the image, relative to the assets folder. */
    public String getImage() { return image; }

    /** Element keyword, written by hand (Neutre for purely physical attacks). */
    public SkillSpec element(Keyword value) { this.element = value; return this; }

    /** Number of frames stacked in the image (6 by default). */
    public SkillSpec frames(int count) { this.frames = count; return this; }

    /** Damage of each hit. */
    public SkillSpec damage(int value) { this.damage = value; return this; }

    /** Seconds between two casts. */
    public SkillSpec cooldown(float seconds) { this.cooldown = seconds; return this; }

    /** How long each hit lives, in seconds. */
    public SkillSpec duration(float seconds) { this.duration = seconds; return this; }

    /** Drawn size of a projectile or orbiting object, diameter of a zone, thickness of a band. */
    public SkillSpec size(float value) { this.size = value; return this; }

    /** Reach: aura radius, targeting distance, boomerang distance, band length, shockwave radius. */
    public SkillSpec range(float value) { this.range = value; return this; }

    /** Projectile or wave speed, in world units per second. */
    public SkillSpec speed(float value) { this.speed = value; return this; }

    /** Projectiles: enemies hit before disappearing. Areas: enemies hit per frame at most. */
    public SkillSpec pierce(int count) { this.pierce = count; return this; }

    /** Seconds between two hits on the same enemy for lasting areas. */
    public SkillSpec tick(float seconds) { this.tick = seconds; return this; }

    /** Secondary effect and its power (see {@link AttackEffect}). */
    public SkillSpec effect(AttackEffect value, float power) {
        this.effect = value;
        this.effectPower = power;
        return this;
    }

    /** Colour multiplied with the image, to reuse one animation for several elements. */
    public SkillSpec tint(float r, float g, float b, float a) { this.tint = new Color(r, g, b, a); return this; }

    /** Trainer HP restored each tick while standing in the zone. */
    public SkillSpec heal(float amount) { this.heal = amount; return this; }

    /** Hits only once this fraction of the duration has passed (0 = right away). */
    public SkillSpec impactAt(float fraction) {
        this.impactAt = fraction;
        return this;
    }

    /** Skill left behind or triggered by this one (a puddle, a pounce...). It must be declared above in Skill. */
    public SkillSpec followUp(Skill skill) {
        this.followUp = skill;
        return this;
    }

    /** Draws the picture bigger than the hit area and moves it up (see AreaHit#picture). */
    public SkillSpec picture(float scale, float shiftY) {
        this.pictureScale = scale;
        this.pictureShiftY = shiftY;
        return this;
    }

    /** Loops over the first frames of the strip instead of playing it once. */
    public SkillSpec loop(int count, float secondsPerFrame) {
        this.loopFrames = count;
        this.frameTime = secondsPerFrame;
        return this;
    }
}
