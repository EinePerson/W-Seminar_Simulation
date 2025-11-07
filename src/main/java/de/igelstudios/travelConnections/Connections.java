package de.igelstudios.travelConnections;

import de.igelstudios.*;
import de.igelstudios.igelengine.client.graphics.Line;
import de.igelstudios.igelengine.common.util.Tickable;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public abstract class Connections implements Tickable {
    protected TravelPoint start, end;
    protected float distance;
    private List<List<Person>> usersIntervals;
    private int intervalIndex;
    private Queue<Person> waiting1;
    private Queue<Person> waiting2;
    private boolean waiting;
    private int slotTime;
    protected Line line;
    protected int ordinal;

    public Connections(TravelPoint a,TravelPoint b,int intervals,Line line,int ordinal) {
        this.start = a;
        this.end = b;
        this.distance = a.getPos().distance(b.getPos());
        usersIntervals = new ArrayList<>();
        for(int i = 0; i < intervals; i++){
            usersIntervals.add(new ArrayList<>());
        }

        waiting1 = new LinkedList<>();
        waiting2 = new LinkedList<>();
        this.line = line;
        this.ordinal = ordinal;
    }

    public TravelPoint getStart() {
        return start;
    }

    public TravelPoint getEnd() {
        return end;
    }

    public TravelConnection findPath(TravelPoint destination,double timeOfDay,ArrayList<TravelPoint> searched,Person person){
        double newTimeOfDay = calcNewTimeOfDay(timeOfDay);
        if(newTimeOfDay < 0)return null;
        if(end == destination) return new TravelConnection(this,newTimeOfDay,timeOfDay,destination,start,person);


        List<TravelConnection> cons = new ArrayList<>();
        for(Connections connection : end.getConnections()){
            if(!isConnectionValid(connection))continue;
            if(searched.contains(connection.end))continue;
            ArrayList<TravelPoint> c = new ArrayList<>(searched);
            c.add(this.end);
            TravelConnection con = connection.findPath(destination,newTimeOfDay,c,person);
            if(con != null) cons.add(con);
        }

        double maxRating = -1000;
        TravelConnection best = null;
        for(TravelConnection con : cons){
            if(con.getRating() > maxRating){
                maxRating = con.getRating();
                best = con;
            }
        }
        if(best == null) return null;
        best.addConnection(this);
        best.setStart(start);
        best.setTimeStart(timeOfDay);
        return best;
    }

    protected abstract boolean isConnectionValid(Connections connections);
    protected abstract double calcNewTimeOfDay(double timeOfDay);

    protected abstract double getSlotCapacity();
    protected abstract int getSlotTime();//how many times to tick before another slot is filled
    protected void onTravelFinish(int users){

    }

    public abstract Type.Priced getType();

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ": " + start + " to " + end;
    }

    @Override
    public void tick() {
        slotTime++;
        if(slotTime < getSlotTime()) return;
        slotTime = 0;
        if(checkJoin(Country.get().getTimeOfDay())) intervalIndex--;
        if(intervalIndex < 0) intervalIndex = usersIntervals.size() - 1;

        if(intervalIndex < 0){
            System.out.println("Err");
        }

        if(!usersIntervals.get(intervalIndex).isEmpty()){
            onTravelFinish(usersIntervals.get(intervalIndex).size());
            for(Person person : usersIntervals.get(intervalIndex)){
                person.travelConnection.addToNext();
            }

            usersIntervals.get(intervalIndex).clear();
        }

        if(checkJoin(Country.get().getTimeOfDay())){
            onJoin();
            if(waiting){
                while(!waiting2.isEmpty() && usersIntervals.get(intervalIndex).size() < getSlotCapacity() - 1){
                    usersIntervals.get(intervalIndex).add(waiting2.poll());
                }

                if(!waiting2.isEmpty()){
                    System.out.println(start.getName() + waiting2.size());

                    onFail(waiting2.size());

                    while(!waiting2.isEmpty()){
                        waiting2.poll().travelConnection.stop();
                    }
                }


            }else{
                while(!waiting1.isEmpty() && usersIntervals.get(intervalIndex).size() < getSlotCapacity() - 1){
                    usersIntervals.get(intervalIndex).add(waiting1.poll());
                }

                if(!waiting1.isEmpty()){
                    System.out.println(start.getName() + waiting1.size());

                    onFail(waiting1.size());

                    while(!waiting1.isEmpty()){
                        waiting1.poll().travelConnection.stop();
                    }
                }


            }

            waiting = !waiting;
        }

        int totalUsers = 0;
        for(List<Person> usersInterval : usersIntervals){
            totalUsers += usersInterval.size();
        }

        if(line != null){
            float offset = Math.min(2.0f,(1 + totalUsers / 10.0f));
            line.setColor((int) (0x70 * offset) << (ordinal * 8));
        }
    }

    public void enqueue(Person person){
        if(waiting)waiting1.add(person);
        else waiting2.add(person);
    }

    protected boolean checkJoin(double timeOfDay){
        return true;
    }

    protected void onFail(int failingUsers){

    }

    protected void onJoin(){

    }
}
