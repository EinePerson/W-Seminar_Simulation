package de.igelstudios;

import de.igelstudios.igelengine.client.graphics.Line;
import de.igelstudios.igelengine.client.graphics.Renderer;
import de.igelstudios.igelengine.client.lang.Text;
import de.igelstudios.igelengine.common.util.Tickable;
import de.igelstudios.travelConnections.Connections;
import de.igelstudios.travelConnections.RoadConnection;
import de.igelstudios.travelConnections.TrainConnections;
import de.igelstudios.travelConnections.TravelConnection;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Country implements Tickable {
    private List<Person> persons;
    private List<Connections> connections;
    private List<TravelPoint> destinations;
    private double timeOfDay = 7.0;
    private Random random;
    private int overallSize = 0;

    public double trainMoney;

    private static Country instance = new Country();
    public static Text sizeDisplay;

    public static Country get(){
        return instance;
    }

    private Country() {
        connections = new ArrayList<>();
        destinations = new ArrayList<>();
        random = new Random(1194811722149001790L);
        sizeDisplay = Text.literal("Test").setPos(new Vector2f(0,35));
        Renderer.get().render(sizeDisplay);
    }

    public TravelPoint addDestination(String name,Vector2f pos,int size) {
        TravelPoint tp = new TravelPoint(name,pos,size);
        destinations.add(tp);
        overallSize += size;
        return tp;
    }

    public TravelPoint addDestination(String name,float x,float y,int size) {
        TravelPoint tp = new TravelPoint(name,new  Vector2f(x,y),size);
        destinations.add(tp);
        overallSize += size;
        return tp;
    }

    public TravelPoint findPoint(String name){
        for(TravelPoint destination : destinations){
            if(destination.getName().equals(name))return destination;
        }

        return null;
    }

    public List<TravelConnection> findConnection(TravelPoint start,TravelPoint end,Person person) {
        List<TravelConnection> connections = new ArrayList<>();
        ArrayList<TravelPoint> points = new ArrayList<>();
        points.add(start);
        for(Connections connection : start.getConnections()){
            TravelConnection con = connection.findPath(end,timeOfDay,points,person);
            if(con != null) connections.add(con);
        }

        return connections;
    }

    public double getTimeOfDay() {
        return timeOfDay;
    }

    @Override
    public void tick() {
        timeOfDay += 0.25;
        if(timeOfDay >= 24){
            persons.forEach(Person::reset);
        }

        connections.forEach(Connections::tick);
        destinations.forEach(TravelPoint::tick);
    }

    public Random getRandom() {
        return random;
    }

    public TravelPoint generateRandomPoint(){
        int id = random.nextInt(overallSize);
        for(TravelPoint destination : destinations){
            id -= destination.getSize();
            if(id <= 0)return destination;
        }

        return null;
    }

    public void populate(){
        persons = new ArrayList<>();
        int currentPointIndex = 0;
        for(int i = 0; i < overallSize; i++){
            Person person = new Person(Type.PeopleType.random());
            for(Type.RequiredDestinationTypes value : Type.RequiredDestinationTypes.values()){
                person.populateDestination(value,generateRandomPoint());
            }

            destinations.get(currentPointIndex).addResidence(person);
            if(destinations.get(currentPointIndex).getRequiredHomes() <= 0)currentPointIndex++;
            persons.add(person);
        }
    }

    public void addStreet(TravelPoint a,TravelPoint b,Type.StreetType type) {
        Line line = new Line(a.getPos(),b.getPos(),0.25f + type.ordinal() * 0.1f);
        line.setColor(0x70 << type.ordinal() * 8);
        line.setA(1.0f);
        line.setType(Line.Type.LEFT);
        //Renderer.get().render(line);
        RoadConnection con = new RoadConnection(a,b,type,line);
        a.addConnection(con);
        connections.add(con);
        con = new RoadConnection(b,a,type,null);
        b.addConnection(con);
        connections.add(con);
    }

    public double roadKilometers = 0;
    public double trainKilometers = 0;

    public void addConnection(Connections connection){
        connections.add(connection);
    }

    public List<TravelConnection> bestTrains = new ArrayList<>();
    public List<TravelConnection> bestRoads = new ArrayList<>();

    public List<TravelPoint> getDestinations() {
        return destinations;
    }

    public static void reset(){
        instance = new Country();
    }
}
