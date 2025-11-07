package de.igelstudios.travelConnections;

import de.igelstudios.*;
import de.igelstudios.igelengine.client.graphics.Line;

import java.util.ArrayList;
import java.util.List;

public class RoadConnection extends Connections{
    private int slotCapacity;
    private Type.StreetType type;

    public RoadConnection(TravelPoint a,TravelPoint b,Type.StreetType type,Line line) {
        super(a,b,calculateRating(a,b,type),line,type.ordinal());
        this.type = type;
        this.slotCapacity = Math.round((type.lanes * distance) / ((5 + type.speed) / 1000.0f)) / Constants.USER_REPLACEMENT;
        if(slotCapacity <= 0){
            System.out.println("Err");
        }
    }

    private static int calculateRating(TravelPoint a,TravelPoint b,Type.StreetType type) {
        float distance = a.getPos().distance(b.getPos());
        return Math.max(Math.round(distance / type.speed),1);
    }

    @Override
    protected boolean isConnectionValid(Connections connections) {
        return connections instanceof RoadConnection;
    }

    @Override
    protected double calcNewTimeOfDay(double timeOfDay) {
        return timeOfDay + distance / type.speed / 4;
    }

    @Override
    protected double getSlotCapacity() {
        return slotCapacity;
    }

    @Override
    protected int getSlotTime() {
        return 1;
    }

    @Override
    protected void onTravelFinish(int users) {
        Country.get().roadKilometers += distance * users * Constants.USER_REPLACEMENT;
    }

    @Override
    public Type.Priced getType() {
        return type;
    }
}
