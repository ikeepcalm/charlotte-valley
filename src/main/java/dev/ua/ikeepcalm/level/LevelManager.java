package dev.ua.ikeepcalm.level;

import dev.ua.ikeepcalm.level.source.GameEvent;
import dev.ua.ikeepcalm.level.tile.ExitTile;
import dev.ua.ikeepcalm.level.tile.FlowerTile;
import dev.ua.ikeepcalm.level.tile.Tile;
import dev.ua.ikeepcalm.level.type.LevelObserver;
import dev.ua.ikeepcalm.move.type.Command;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class LevelManager implements LevelObserver {

    private final List<String[]> levels;
    private final TileFactory tileFactory = new TileFactory();
    private final List<LevelObserver> observers = new ArrayList<>();

    @Getter
    private Level current;

    @Getter
    private int index;

    private Integer pendingLevel;

    public void subscribe(LevelObserver observer) {
        observers.add(observer);
    }

    public void start() {
        load(0);
    }

    public int levelCount() {
        return levels.size();
    }

    public int maxRows() {
        return levels.stream().mapToInt(rows -> rows.length).max().orElseThrow();
    }

    public int maxCols() {
        return levels.stream().mapToInt(rows -> rows[0].length()).max().orElseThrow();
    }

    public void restart() {
        load(index);
    }

    public void execute(Command command) {
        command.execute();
        if (pendingLevel != null) {
            int next = pendingLevel;
            pendingLevel = null;
            load(next);
        }
    }

    @Override
    public void update(GameEvent event, Level level) {
        switch (event) {
            case FLOWER_COLLECTED -> {
                if (level.getFlowersLeft() == 0) {
                    level.getExit().open(level);
                }
            }
            case PLAYER_DIED -> pendingLevel = index;
            case LEVEL_COMPLETED -> {
                if (index == levels.size() - 1) {
                    level.notifyObservers(GameEvent.GAME_WON);
                }
                pendingLevel = (index + 1) % levels.size();
            }
            default -> {
            }
        }
    }

    public Level build(String[] rows) {
        int cols = rows[0].length();
        Tile[][] grid = new Tile[rows.length][cols];
        Position player = null;
        Position exitPosition = null;
        int flowers = 0;
        for (int r = 0; r < rows.length; r++) {
            if (rows[r].length() != cols) {
                throw new IllegalArgumentException("Row " + r + " has " + rows[r].length() + " tiles, expected " + cols);
            }
            for (int c = 0; c < cols; c++) {
                char symbol = rows[r].charAt(c);
                Tile tile;
                try {
                    tile = tileFactory.createTile(symbol);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(e.getMessage() + " at " + r + "," + c, e);
                }
                grid[r][c] = tile;
                if (tile instanceof FlowerTile) {
                    flowers++;
                } else if (tile instanceof ExitTile) {
                    exitPosition = placeOnce(exitPosition, "exit", r, c);
                } else if (symbol == 'P') {
                    player = placeOnce(player, "player", r, c);
                }
            }
        }
        if (player == null || exitPosition == null || flowers == 0) {
            throw new IllegalArgumentException("Level needs a player, an exit and at least one flower");
        }
        ExitTile exit = (ExitTile) grid[exitPosition.getRow()][exitPosition.getCol()];
        return new Level(grid, player, exit, exitPosition, flowers);
    }

    private static Position placeOnce(Position existing, String what, int row, int col) {
        if (existing != null) {
            throw new IllegalArgumentException("Second " + what + " at " + row + "," + col);
        }
        return new Position(row, col);
    }

    private void load(int levelIndex) {
        if (current != null) {
            observers.forEach(current::detach);
            current.detach(this);
        }
        index = levelIndex;
        current = build(levels.get(levelIndex));
        observers.forEach(current::attach);
        current.attach(this);
        current.notifyObservers(GameEvent.LEVEL_STARTED);
    }
}
