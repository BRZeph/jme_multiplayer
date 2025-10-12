package me.brzeph.server.world.bootstrap;

import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import me.brzeph.server.world.GameState;
import me.brzeph.server.world.events.EventBus;

public final class GameModule {

    public static void wire(SimpleApplication app) {
        // ---- Infra “cross” ----
        EventBus eventBus = new EventBus();
        BulletAppState bullet = new BulletAppState();

        bullet.setThreadingType(BulletAppState.ThreadingType.SEQUENTIAL); // single-threaded
        app.getStateManager().attach(bullet);

        // ---- AppStates (JME) ----
        GameState gameState    = new GameState(eventBus, bullet);

        // ---- Registro no ServiceLocator ----
        ServiceLocator.put(EventBus.class, eventBus);
        ServiceLocator.put(BulletAppState.class, bullet);
        ServiceLocator.put(GameState.class, gameState);
    }
}
