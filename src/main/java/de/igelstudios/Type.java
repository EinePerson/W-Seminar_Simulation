package de.igelstudios;

public class Type {
    public static enum PeopleType {
        CHILD(0,1.0,0,1.0,0,0,0),
        TEENAGER(0.2,1.0,0.0,0.0,1.0,0.4,0.2),
        ADULT(0.1,1.0,0.0,0.2,0.2,0.6,0.2),
        SENIOR(0.0,0.0,0.4,0.0,0.6,0.4,0.0)
        ;
        public final double night,morning,foreNone,midday,afterNoon,evening,lateEvening;//Usage based on time

        PeopleType(double night,double morning,double foreNone,double midday,double afterNoon,double evening,double lateEvening) {
            this.night = night;
            this.morning = morning;
            this.foreNone = foreNone;
            this.midday = midday;
            this.afterNoon = afterNoon;
            this.evening = evening;
            this.lateEvening = lateEvening;
        }

        public double getTravelChance(double timeOfDay){
            if(timeOfDay < 6)return night;
            if(timeOfDay < 8)return morning;
            if(timeOfDay < 11)return foreNone;
            if(timeOfDay < 14)return midday;
            if(timeOfDay < 18)return afterNoon;
            if(timeOfDay < 21)return evening;
            return lateEvening;
        }

        public static PeopleType random(){
            return values()[Country.get().getRandom().nextInt(values().length)];
        }
    }

    public static enum RequiredDestinationTypes{
        WORK,
        COMMERCIAL,
        FREE_TIME,
    }

    public static enum TrainType implements Type.Priced {
        RB(20,273,0.29,5.952 + 1.2 + 1.36 + 1.97 + 1.51 + 3.33,5.952 + 1.2 + 1.36 + 1.97 + 1.51 + 3.33),
        RB_LANG(18,273 * 2,0.29,RB.trackPriceDay,RB.trackPriceNight),
        ICE(50,918,0.16,19.27 + 3.16 + 3.33 + 8.11 + 7.49 + 3.33,5.48 + 3.16 + 3.33 + 8.11 + 7.49 + 3.33)
        ;
        private final int speed/* km/15min */,capacitance;
        private final double userPrice,trackPriceDay,trackPriceNight;

        TrainType(int speed,int capacitance,double userPrice,double trackPriceDay,double trackPriceNight) {
            this.speed = speed;
            this.capacitance = capacitance;
            this.userPrice = userPrice;
            this.trackPriceDay = trackPriceDay;
            this.trackPriceNight = trackPriceNight;
        }

        @Override
        public double getPrice(double time) {
            return userPrice * Constants.USER_TRACK_PRICE_MULTIPLIER;
        }

        @Override
        public double getEnvFriendly() {
            return 1;
        }

        public double getTrackPriceDay() {
            return trackPriceDay * Constants.TRACK_PRICE_MULTIPLIER;
        }

        public double getTrackPriceNight() {
            return trackPriceNight *  Constants.TRACK_PRICE_MULTIPLIER;
        }

        public double getCapacitance() {
            return (double) capacitance / Constants.USER_REPLACEMENT;
        }

        public int getSpeed() {
            return speed;
        }
    }

    public static enum StreetType implements Type.Priced {
        ROAD(12,1,7.7),
        FAST_ROAD(25,1,5.86),
        HIGHWAY(30,2,7)
        ;
        public static final double DEGRADATION = 0.06;
        public final int speed,lanes;
        public final double fuel;

        StreetType(int speed,int lanes,double fuelConsumption100){
            this.speed = speed;
            this.lanes = lanes;
            fuel = fuelConsumption100 / 100;
        }

        @Override
        public double getPrice(double time) {
            return fuel * 1.7 + DEGRADATION;
        }

        @Override
        public double getEnvFriendly() {
            return 1 - fuel * 33;
        }
    }

    public interface Priced{
        double getPrice(double time);
        double getEnvFriendly();
    }

    public static String getName(){
        return "Type2";
    }
}
