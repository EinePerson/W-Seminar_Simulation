package de.igelstudios;

import de.igelstudios.igelengine.client.graphics.BezierCurve;
import de.igelstudios.igelengine.client.graphics.Line;
import de.igelstudios.igelengine.client.graphics.Renderer;
import de.igelstudios.igelengine.client.gui.Button;
import de.igelstudios.igelengine.client.gui.GUI;
import de.igelstudios.igelengine.client.gui.GUIManager;
import de.igelstudios.igelengine.client.lang.Text;
import de.igelstudios.igelengine.common.startup.EngineInitializer;
import de.igelstudios.igelengine.common.startup.KeyInitializer;
import de.igelstudios.trainGame.station.StationCreationGUI;
import de.igelstudios.travelConnections.TrainLine;
import de.igelstudios.travelConnections.TravelConnection;
import org.joml.Vector2f;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.List;

public class Main extends GUI implements EngineInitializer {
    public static GUI gui;
    public static final float incs = 0.2f;

    @Override
    public void registerKeys(KeyInitializer paramKeyInitializer) {

    }

    @Override
    public void onInitialize() {
        gui = this;

        Button tickBtn = new Button(new Vector2f(0,0),Text.literal("Tick"));
        tickBtn.addListener((mb) -> Country.get().tick());
        addButton(tickBtn);

        Thread thread = new Thread(() -> {
            long start = System.currentTimeMillis();
            int iterations = 0;
            for(float i = 0; i <= 2.1; i += incs){
                for(float j = 0; j <= 2.1; j += incs){
                    for(float k = 0.2f; k <= 2.1; k += incs){
                        Constants.simulate(((int) (i * 100)) / 100.0f,((int) (j * 100)) / 100.0f,((int) (k * 100)) / 100.0f);
                        System.out.println("Took: " + (System.currentTimeMillis() - start));
                        start = System.currentTimeMillis();
                        iterations++;
                    }
                }
            }

            System.out.println(iterations);
            Constants.writeComplex();

            ClientMain.getInstance().getEngine().stop();
        });

        thread.start();

        //Constants.simulate(1,1,1);
        System.out.println("Test");

        //new StationCreationGUI();
    }

    @Override
    public void onEnd() {

    }


}
