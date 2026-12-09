package dev.ua.ikeepcalm.level.tile;

import dev.ua.ikeepcalm.level.Level;
import dev.ua.ikeepcalm.render.Sprites;

import java.awt.image.BufferedImage;
import java.util.Optional;

public class FlowerTile extends Tile {

    @Override
    public void onEnter(Level level) {
        level.collectFlower();
    }

    @Override
    public Optional<BufferedImage> sprite(double time, int seed) {
        var sheet = Sprites.FLOWERS[seed % Sprites.FLOWERS.length];
        return Optional.of(sheet.at(time + seed % 8 * 0.37));
    }
}
