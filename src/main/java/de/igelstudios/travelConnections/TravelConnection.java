package de.igelstudios.travelConnections;

import de.igelstudios.*;

import java.util.ArrayList;
import java.util.List;

public class TravelConnection {
    private List<Connections> connections;
    private double timeStart;
    private final double timeEnd;
    private TravelPoint destination;
    private TravelPoint start;
    private int connectionId = -1;
    private Person person;

    public TravelConnection(Connections connection,double timeEnd,double timeStart,TravelPoint destination,TravelPoint start,Person person) {
        this.connections = new  ArrayList<>();
        connections.add(connection);
        this.timeEnd = timeEnd;
        this.timeStart = timeStart;
        this.destination = destination;

        this.start = start;
        this.person = person;
    }

    public void addConnection(Connections connection) {
        if(connectionId != -1)throw new RuntimeException("Connection is already closed");
        connections.add(connection);
    }

    public void setStart(TravelPoint start) {
        this.start = start;
    }

    public void setTimeStart(double timeStart) {
        this.timeStart = timeStart;
    }

    public double getTimeEnd() {
        return timeEnd;
    }

    public void close(){
        if(connectionId != -1)throw new RuntimeException("Connection is already closed");
        connectionId = 0;
        connections = connections.reversed();
    }

    public void addToNext(){
        connectionId++;
        if(connectionId >= connections.size()){
            destination.addVisitor(person);
        }else{
            connections.get(connectionId).enqueue(person);
        }
    }

    public void start(){
        connections.getFirst().enqueue(person);
    }

    public int getChanges(){
        if(connections.getFirst() instanceof TrainConnections)return connections.size() - 1;
        return 0;
    }

    public double getPrice(double time) {
        double price = 0;
        for(Connections connection : connections){
            price += connection.getType().getPrice(time) * connection.distance;
        }
        return price;
    }

    public double getEnvFriendly() {
        double envFriendly = 0;
        for(Connections connection : connections){
            envFriendly += connection.getType().getEnvFriendly();
        }
        return envFriendly / connections.size();
    }

    @Override
    public String toString() {
        return connections.getFirst().getClass().getSimpleName() + " " + getRating();
    }

    public void stop(){
        person.home.addVisitor(person);
        person.travelConnection = null;
    }

    public List<Connections> getConnections() {
        return connections;
    }

    public double getRating(){
        return getPrice(timeStart) * -Constants.IMPORTANCE_PRICE * person.biasPrice + getEnvFriendly() * Constants.IMPORTANCE_ENV * person.biasEnv +
                ((getTimeEnd() - timeStart) * -Constants.IMPORTANCE_TIME * person.biasTime) + getChanges() * -Constants.IMPORTANCE_CHANGE_COUNT * person.biasChange
                + (timeStart - Country.get().getTimeOfDay()) * -Constants.IMPORTANCE_AVAILABILITY * person.biasAvailability;
    }

    public String getRatings(){
        return String.format("%.2f\nPrice%.2f\nEnv%.2f\nTime%.2f\nChanges%.2f\nAvailability%.2f",getRating(),getPrice(timeStart) * -Constants.IMPORTANCE_PRICE * person.biasPrice,
                getEnvFriendly() * Constants.IMPORTANCE_ENV * person.biasEnv,((getTimeEnd() - timeStart) * -Constants.IMPORTANCE_TIME * person.biasTime),getChanges() * -Constants.IMPORTANCE_CHANGE_COUNT * person.biasChange,
                (timeStart - Country.get().getTimeOfDay()) * -Constants.IMPORTANCE_AVAILABILITY * person.biasAvailability);
    }

    public double getTimeStart() {
        return timeStart;
    }
}
