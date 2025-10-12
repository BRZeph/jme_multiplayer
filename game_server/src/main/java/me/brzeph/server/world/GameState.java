package me.brzeph.server.world;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.SceneGraphVisitorAdapter;
import me.brzeph.server.GameServer;
import me.brzeph.server.helpers.ServerInputConsole;
import me.brzeph.server.helpers.SessionManager;
import me.brzeph.server.world.bootstrap.ServiceLocator;
import me.brzeph.server.world.bootstrap.internalQueue.CommandBus;
import me.brzeph.server.world.bootstrap.internalQueue.SnapshotBus;
import me.brzeph.server.world.events.EventBus;
import me.brzeph.server.world.factory.WorldFactory;
import me.brzeph.server.world.systems.SystemAbs;
import me.brzeph.server.world.systems.inputSystem.InputSystem;

import java.util.logging.Level;
import java.util.logging.Logger;

import static me.brzeph.server.world.constants.PhysicsConstants.WORLD_GRAVITY;

public class GameState extends BaseAppState {
    // ---- Core (injections) ----
    private final EventBus bus;

    // ---- Runtime refs ----
    private BulletAppState bullet;
    private Node root;

    // ---- Systems ----
    private InputSystem inputSystem;
//    private PlayerSystem playerSystem;
//    private MonsterSystem monsterSystem;
//    private CameraSystem cameraSystem;
//    private GUISystem defaultGUISystem;
//    private ItemSystem itemSystem;
//    private CollisionSystem collisionSystem;
//    private ItemProximitySystem itemProximitySystem;
//    private InventorySystem inventorySystem;
//    private AnimationSystem animationSystem;
//    private ComboSystem comboSystem;

    private final int tps;     //Ticks per second
    private final double step;
    private double acc = 0;

    public GameState(EventBus bus, BulletAppState bullet){
        this.bus = bus;
        this.bullet = bullet;
        this.tps  = 120;
        this.step = 1.0 / tps;
    }

    @Override
    protected void initialize(Application sapp) {
        initCore((SimpleApplication) sapp);
        initDebugSystem(true, sapp);
        initSystems(sapp);
        initWorld((SimpleApplication) sapp); // TODO: create WorldSystem or similar and refactor this.
        GameServer.finishedLoadingGameLoop = true;
        ServerInputConsole.logAbove("\n\n\nFinished GameState.initialize()");
    }

    @Override
    protected void cleanup(Application app) {

    }

    @Override
    protected void onEnable()  {

    }

    @Override
    protected void onDisable() {

    }

    @Override
    public void update(float tpf) {
        acc += tpf;
        if (acc > 5){
            acc = 0;
            ServerInputConsole.logAbove("Jme thread is working!!");
        }
//        acc += tpf;
//        while (acc >= step) {
//            // 1) consumir comandos vindos da thread de rede
//            CommandBus.consumeAll(cmd -> {
//                cmd.setTpf(step);
////                inputSystem.onAction(cmd);
//            });
//
//            // 2) atualizar sistemas
//            // ...
//
//            // 3) publicar snapshots/eventos para saída
//            SnapshotBus.flush(out -> {
//                // usar SessionManager para mandar por conexão
//                // out: objeto de alto nível preparado pelo mundo
////                SessionManager.broadcast(out.toMessage()); // ou por visibilidade
//            });
//
//            acc -= step;
//        }
    }

    private void initCore(SimpleApplication sapp) {
        this.root = sapp.getRootNode();
        bullet.getPhysicsSpace().setGravity(WORLD_GRAVITY);
    }

    private void initSystems(Application app) {
        ServiceLocator.put(BulletAppState.class, bullet);
        ServiceLocator.put(Node.class, root);
        ServiceLocator.put(EventBus.class, bus);
        ServiceLocator.put(SimpleApplication.class, (SimpleApplication) app);
        ServiceLocator.put(AssetManager.class, app.getAssetManager());
        ServiceLocator.put(PhysicsSpace.class, bullet.getPhysicsSpace());

        inputSystem = new InputSystem();

//        inputSystem.initialize();
    }

    private void initDebugSystem(boolean debug, Application sapp) {
        if (!debug) return;
        // (opcional) se você quiser manter sua customização de material:
        bullet.setDebugInitListener(debugRoot -> debugRoot.depthFirstTraversal(new SceneGraphVisitorAdapter() {
            @Override public void visit(Geometry g) {
                // manter sem z-test para garantir overlay perfeito (opcional)
                Material m = g.getMaterial();
                m.getAdditionalRenderState().setDepthTest(false);
                m.getAdditionalRenderState().setDepthWrite(false);
                // e pode deixar no bucket padrão; o postView já garante ordem
            }
        }));

        // === AQUI ESTÁ O PULO DO GATO: postView para o debug ===
        var rm  = sapp.getRenderManager();
        var cam = sapp.getCamera();

        // cria um viewport pós-cena usando a MESMA câmera
        var physDbg = rm.createPostView("physics-debug", cam);

        // limpa apenas o DEPTH para não herdar o z-buffer da cena
        physDbg.setClearFlags(false, true, false);

        // manda o Minie desenhar o debug nesse viewport
        bullet.setDebugViewPorts(physDbg);

        bullet.setDebugEnabled(true);


        Logger.getLogger("com.jme3.scene.plugins.gltf").setLevel(Level.SEVERE);
        Logger.getLogger("com.jme3.bullet").setLevel(Level.WARNING);
        Logger.getLogger("com.jme3.bullet.objects.PhysicsRigidBody").setLevel(Level.WARNING);
    }

    private void initWorld(SimpleApplication sapp) {
        initLighting();
        WorldFactory.loadFlatWorld(
                sapp.getAssetManager(),
                root,
                bullet
        );
//        WorldFactory.createTerrain(
//                bullet,
//                root,
//                sapp.getAssetManager()
//        );
    }

    private void initLighting() { // Futuramente substituir por Tone mapping/HDR e corrigir os materiais para tal.
        DirectionalLight sun = new DirectionalLight();
        sun.setColor(ColorRGBA.White);
        sun.setDirection(new Vector3f(-1, -1, -1).normalizeLocal());
        root.addLight(sun);

        AmbientLight amb = new AmbientLight();
        amb.setColor(ColorRGBA.White.mult(0.3f));
        root.addLight(amb);
    }

    private void clean() {
        SystemAbs.cleanUp();
        if (bullet != null) {
            getStateManager().detach(bullet);
            bullet = null;
        }
    }
}
