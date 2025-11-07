package de.igelstudios;

public class Util {

    public static boolean isDay(double timeOfDay){
        return timeOfDay > 6 && timeOfDay <= 18;
    }

    public static boolean isNight(double timeOfDay){
        return !isDay(timeOfDay);
    }

    public static double getTrackPrice(double timeOfDay,Type.TrainType type){
        if(isDay(timeOfDay))return type.getTrackPriceDay();
        return type.getTrackPriceNight();
    }
}
