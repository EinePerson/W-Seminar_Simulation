package de.igelstudios.travelConnections;

import de.igelstudios.*;
import de.igelstudios.igelengine.client.graphics.Line;

import java.util.ArrayList;
import java.util.List;

public class TrainConnections extends Connections{
    private final Type.TrainType type;
    private final int slotTime;
    private double frequencyDay,frequencyNight;

    public TrainConnections(TravelPoint a,TravelPoint b,int intervals,Type.TrainType type,int slotTime,double frequencyDay,double frequencyNight,Line line) {
        super(a,b,intervals,line,type.ordinal());
        this.type = type;
        this.slotTime = slotTime;

        this.frequencyDay = frequencyDay;
        this.frequencyNight = frequencyNight;
    }

    @Override
    protected boolean isConnectionValid(Connections connections) {
        return connections instanceof TrainConnections;
    }

    @Override
    protected double calcNewTimeOfDay(double timeOfDay) {
        double frequency = Util.isDay(timeOfDay)?frequencyDay:frequencyNight;
        if(frequency <= 0.0)return -1;
        return Math.ceil(timeOfDay * frequency) / frequency + distance / type.getSpeed() / 4;
    }

    @Override
    protected double getSlotCapacity() {
        return type.getCapacitance();
    }

    @Override
    protected int getSlotTime() {
        return slotTime;
    }

    @Override
    protected void onTravelFinish(int users) {
        Country.get().trainMoney -= Util.getTrackPrice(Country.get().getTimeOfDay(),type) * distance;
        Country.get().trainMoney -= distance / type.getSpeed() / 4 * 25;
        Country.get().trainMoney += type.getSpeed() * users * distance * Constants.USER_REPLACEMENT * Constants.USER_TRACK_PRICE_MULTIPLIER;

        Country.get().trainKilometers += users * distance * Constants.USER_REPLACEMENT;
    }

    @Override
    protected boolean checkJoin(double timeOfDay) {
        double frequency = Util.isDay(timeOfDay)?frequencyDay:frequencyNight;
        double nextTrain = Math.floor((Math.ceil(timeOfDay * frequency) / frequency) * 4) / 4.0f;
        return timeOfDay == nextTrain;
    }

    @Override
    protected void onFail(int failingUsers) {
        super.onFail(failingUsers);
    }

    @Override
    public Type.Priced getType() {
        return type;
    }
}
