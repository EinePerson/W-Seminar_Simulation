package de.igelstudios;

import de.igelstudios.igelengine.client.graphics.Polygon;
import de.igelstudios.igelengine.client.graphics.Renderer;
import de.igelstudios.igelengine.client.gui.Button;
import de.igelstudios.igelengine.client.lang.Text;
import de.igelstudios.igelengine.common.util.Tickable;
import de.igelstudios.travelConnections.Connections;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TravelPoint implements Tickable {
    private List<Connections> connections;
    private List<Person> presents;

    private Vector2f pos;
    private String name;
    private int size;
    private int requiredHomes;

    private Polygon polygon;
    private Text text;

    public TravelPoint(String name,Vector2f pos,int size) {
        connections = new ArrayList<>();
        presents = new ArrayList<>();
        this.pos = pos;
        this.size = size;
        this.requiredHomes = size;

        this.name = name;

        polygon = new Polygon(new Vector2f(pos),new Vector2f(pos.x,pos.y + 1),new Vector2f(pos.x + 1,pos.y + 1),new Vector2f(pos.x + 1,pos.y));
        //Renderer.get().render(polygon);
        text = Text.literal(name);
        text.setColor(0,1,0,1).setPos(pos);
        //Renderer.get().render(text);

        Button btn = new Button(pos,new Vector2f(1.0f));
        btn.addListener(e -> Country.sizeDisplay.update(name + ":" + presents.size()));
        Main.gui.addButton(btn);
    }

    public void addVisitor(Person visitor) {
        presents.add(visitor);
        updateColor();
    }

    public void addConnection(Connections connection){
        connections.add(connection);
    }

    public List<Connections> getConnections() {
        return connections;
    }

    @Override
    public String toString() {
        return "Point: " + name;
    }

    public Vector2f getPos() {
        return pos;
    }

    public String getName() {
        return name;
    }

    @Override
    public void tick() {
        for(int i = 0; i < presents.size(); i++){
            presents.get(i).checkAndGenerateTravel(this);
        }
    }

    public int getSize() {
        return size;
    }

    public void addResidence(Person person){
        person.setHome(this);
        presents.add(person);
        requiredHomes--;
        updateColor();
    }

    public int getRequiredHomes() {
        return requiredHomes;
    }

    public void removeVisitor(Person visitor){
        presents.remove(visitor);
        updateColor();
    }

    public void updateColor(){
        if(presents.size() > size)polygon.setR(1.0f);
        else polygon.setR(0.0f);
        polygon.setB((0.5f * ((float) presents.size() / size)));
        //text.update(name + ":" + (size - presents.size()));
    }
}
