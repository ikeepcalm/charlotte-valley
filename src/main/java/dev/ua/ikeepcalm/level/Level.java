package dev.ua.ikeepcalm.level;

import dev.ua.ikeepcalm.level.source.GameEvent;
import dev.ua.ikeepcalm.level.tile.AirTile;
import dev.ua.ikeepcalm.level.tile.ExitTile;
import dev.ua.ikeepcalm.level.tile.Tile;
import dev.ua.ikeepcalm.level.type.LevelObserver;
import dev.ua.ikeepcalm.level.type.Subject;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Level implements Subject {

    private final Tile[][] grid;

    @Getter
    private final ExitTile exit;

    @Getter
    private final Position exitPosition;

    @Getter
    private final int totalFlowers;

    @Getter
    @Setter
    private Position player;

    @Getter
    private int flowersLeft;

    private final List<LevelObserver> observers = new ArrayList<>();

    public Level(Tile[][] grid, Position player, ExitTile exit, Position exitPosition, int totalFlowers) {
        this.grid = grid;
        this.player = player;
        this.exit = exit;
        this.exitPosition = exitPosition;
        this.totalFlowers = totalFlowers;
        this.flowersLeft = totalFlowers;
    }

    public int rows() {
        return grid.length;
    }

    public int cols() {
        return grid[0].length;
    }

    public boolean contains(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows()
                && position.getCol() >= 0 && position.getCol() < cols();
    }

    public Tile tileAt(Position position) {
        return grid[position.getRow()][position.getCol()];
    }

    public void collectFlower() {
        grid[player.getRow()][player.getCol()] = new AirTile();
        flowersLeft--;
        notifyObservers(GameEvent.FLOWER_COLLECTED);
    }

    @Override
    public void attach(LevelObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detach(LevelObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(GameEvent event) {
        for (LevelObserver observer : observers) {
            observer.update(event, this);
        }
    }
}
