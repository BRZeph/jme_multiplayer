package me.brzeph.server.world.bootstrap;


import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.jme3.system.JmeContext;
import me.brzeph.server.world.GameState;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class GameServerApp extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GameModule.wire(this);
        stateManager.attach(ServiceLocator.get(GameState.class));
    }

    public static GameServerApp startHeadless(){
        AppSettings cfg = new AppSettings(true);
        cfg.setAudioRenderer(null);
        System.setProperty("jme.audio.disabled", "true");
        System.setProperty("jme.system.verbose", "false");

        GameServerApp app = new GameServerApp();
        app.setSettings(cfg);
        app.setShowSettings(false);
        omitJMELoggers();
        app.start(JmeContext.Type.Headless);

        return app;
    }

    private static void omitJMELoggers() {
        Logger.getLogger("com.jme3.asset.AssetConfig").setLevel(Level.OFF);
    }
}
