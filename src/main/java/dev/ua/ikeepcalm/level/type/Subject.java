package dev.ua.ikeepcalm.level.type;

import dev.ua.ikeepcalm.level.source.GameEvent;

public interface Subject {

    void attach(LevelObserver observer);

    void detach(LevelObserver observer);

    void notifyObservers(GameEvent event);

}
