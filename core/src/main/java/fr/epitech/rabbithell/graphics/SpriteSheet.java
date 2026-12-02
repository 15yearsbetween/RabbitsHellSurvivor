package fr.epitech.rabbithell.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class SpriteSheet {
    private static final int DEFAULT_SPRITE_WIDTH = 320;
    private static final int DEFAULT_SPRITE_HEIGHT = 320;

    private final Texture texture;
    private final TextureRegion[][] sprites;
    private Rectangle[][] opaqueBounds;

    public SpriteSheet(String path, int width, int height) {
        this(loadTexture(path), width, height);
    }

    public SpriteSheet(String path) {
        this(path, DEFAULT_SPRITE_WIDTH, DEFAULT_SPRITE_HEIGHT);
    }

    private SpriteSheet(Texture texture, int width, int height) {
        this.texture = texture;
        this.sprites = TextureRegion.split(texture, width, height);
    }

    /** Cuts an image whose frames are stacked vertically, all the same size. */
    public static SpriteSheet verticalStrip(String path, int frameCount) {
        Texture texture = loadTexture(path);
        if (texture.getHeight() % frameCount != 0) {
            int height = texture.getHeight();
            texture.dispose();
            throw new IllegalArgumentException(path + " is " + height + " px high, which cannot be split into "
                    + frameCount + " frames of the same height");
        }
        return new SpriteSheet(texture, texture.getWidth(), texture.getHeight() / frameCount);
    }

    private static Texture loadTexture(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    public TextureRegion getSprite(int row, int col) {
        return sprites[row][col];
    }

    public int getRowCount() {
        return sprites.length;
    }

    public Rectangle getOpaqueBounds(int row, int col) {
        if (opaqueBounds == null) {
            calculateOpaqueBounds();
        }
        return opaqueBounds[row][col];
    }

    private void calculateOpaqueBounds() {
        TextureData data = texture.getTextureData();
        if (!data.isPrepared()) {
            data.prepare();
        }
        Pixmap pixels = data.consumePixmap();
        try {
            opaqueBounds = new Rectangle[sprites.length][];
            for (int row = 0; row < sprites.length; row++) {
                opaqueBounds[row] = new Rectangle[sprites[row].length];
                for (int col = 0; col < sprites[row].length; col++) {
                    opaqueBounds[row][col] = findOpaqueBounds(pixels, sprites[row][col]);
                }
            }
        } finally {
            if (data.disposePixmap()) {
                pixels.dispose();
            }
        }
    }

    private Rectangle findOpaqueBounds(Pixmap pixels, TextureRegion frame) {
        int width = frame.getRegionWidth();
        int height = frame.getRegionHeight();
        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixelColor = pixels.getPixel(frame.getRegionX() + x, frame.getRegionY() + y);
                int alpha = pixelColor & 0xff;
                if (alpha < 128) {
                    continue;
                }
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }
        }
        if (maxX < minX) {
            return new Rectangle();
        }
        int visibleWidth = maxX - minX + 1;
        int visibleHeight = maxY - minY + 1;
        int bottomY = height - 1 - maxY;
        return new Rectangle(minX, bottomY, visibleWidth, visibleHeight);
    }

    public void dispose() {
        texture.dispose();
    }
}
