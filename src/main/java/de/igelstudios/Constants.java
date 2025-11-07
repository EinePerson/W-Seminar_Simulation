package de.igelstudios;

import de.igelstudios.travelConnections.TrainLine;
import de.igelstudios.travelConnections.TravelConnection;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

public class Constants {
    public static final int USER_REPLACEMENT = 1;//How many people are represented by a singular Person instance

    public static final double IMPORTANCE_PRICE = 0.18;//1.1;//43;
    public static final double IMPORTANCE_ENV = 0.14;//5/6.0f;//35;
    public static final double IMPORTANCE_TIME = 0.44;//1;//33;
    public static final double IMPORTANCE_AVAILABILITY/*Flexibilität*/ = 0.25;//0.85;//32;
    public static final double IMPORTANCE_CHANGE_COUNT = 0.32;//0.9;//20;

    public static double TRACK_PRICE_MULTIPLIER = 1.0f;

    public static double USER_TRACK_PRICE_MULTIPLIER = 1.0f;
    public static double TRAIN_FREQUENCY_MULTIPLIER = 1.0f;
    private static String data = "roadKilometers,ratio,trainKilometers,trainMoney,avgRoadScore,avgTrainScore,trackMul,userMul,freq;\n";
    private static String extendedData = "roadKilometers,ratio,trainKilometers,trainMoney,avgRoadScore,price,Env,Time,Changes,Availability,avgTrainScore,price,Env,Time,Changes,Availability,trackMul,userMul,freq;\n";

    public static void simulate(float price_mul,float user_price_mul,float train_freq){
        Country.reset();
        Country country = Country.get();

        TRACK_PRICE_MULTIPLIER = ((int) (price_mul * 100)) / 100.0;
        USER_TRACK_PRICE_MULTIPLIER = ((int) (user_price_mul * 100)) / 100.0;
        TRAIN_FREQUENCY_MULTIPLIER = ((int) (train_freq * 100)) / 100.0;

        TravelPoint a = country.addDestination("A",20,20,1000);

        TravelPoint b = country.addDestination("B",15,25,100);
        TravelPoint c = country.addDestination("C",15,20,100);
        TravelPoint d = country.addDestination("D",15,15,100);
        TravelPoint e = country.addDestination("E",25,25,100);
        TravelPoint f = country.addDestination("F",25,20,100);
        TravelPoint g = country.addDestination("G",25,15,100);
        TravelPoint h = country.addDestination("H",20,25,100);
        TravelPoint i = country.addDestination("I",20,15,100);

        TravelPoint j = country.addDestination("J",5,5,500);
        TravelPoint k = country.addDestination("K",75,40,500);

        country.populate();

        TrainLine ic1 = new TrainLine(Type.TrainType.ICE,1.0,0.0,j,a,k);

        TrainLine rb1 = new TrainLine(Type.TrainType.RB,0.5,0.25,b,a,g);
        TrainLine rb2 = new TrainLine(Type.TrainType.RB,0.5,0.25,c,a,f);
        TrainLine rb3 = new TrainLine(Type.TrainType.RB,0.5,0.25,d,a,e);
        TrainLine rb4 = new TrainLine(Type.TrainType.RB,0.5,0.25,h,a,i);

        country.addStreet(a,j,Type.StreetType.HIGHWAY);
        country.addStreet(a,k,Type.StreetType.HIGHWAY);

        country.addStreet(j,d,Type.StreetType.FAST_ROAD);
        country.addStreet(j,i,Type.StreetType.FAST_ROAD);

        country.addStreet(a,b,Type.StreetType.ROAD);
        country.addStreet(a,c,Type.StreetType.ROAD);
        country.addStreet(a,d,Type.StreetType.ROAD);
        country.addStreet(a,e,Type.StreetType.ROAD);
        country.addStreet(a,f,Type.StreetType.ROAD);
        country.addStreet(a,g,Type.StreetType.ROAD);
        country.addStreet(a,h,Type.StreetType.ROAD);
        country.addStreet(a,i,Type.StreetType.ROAD);

        country.addStreet(h,b,Type.StreetType.ROAD);
        country.addStreet(b,c,Type.StreetType.ROAD);
        country.addStreet(c,d,Type.StreetType.ROAD);
        country.addStreet(d,i,Type.StreetType.ROAD);
        country.addStreet(i,g,Type.StreetType.ROAD);
        country.addStreet(g,f,Type.StreetType.ROAD);
        country.addStreet(f,e,Type.StreetType.ROAD);
        country.addStreet(e,h,Type.StreetType.ROAD);

        for(int ticks = 0; ticks < 48; ticks++){
            Country.get().tick();
        }

        double totalTrain = 0;
        for(int t = 0; t < Country.get().bestTrains.size(); t++){
            TravelConnection bestTrain =  Country.get().bestTrains.get(t);
            totalTrain += bestTrain.getRating();
        }

        double totalRoad = 0;
        for(TravelConnection bestRoad : Country.get().bestRoads){
            totalRoad += bestRoad.getRating();
        }

        //System.out.println("Finished: " + Country.get().roadKilometers + ", ratio:" + (Country.get().trainKilometers/Country.get().roadKilometers) + "," +Country.get().trainKilometers + "," + Country.get().trainMoney + "\n\t" + (totalRoad / Country.get().bestRoads.size()) + "," + (totalTrain / Country.get().bestTrains.size()));

        data += String.format("%f,%f,%f,%f,%f,%f,%f,%f,%f;\n",Country.get().roadKilometers,(Country.get().trainKilometers/Country.get().roadKilometers),Country.get().trainKilometers,Country.get().trainMoney,(totalRoad / Country.get().bestRoads.size()),(totalTrain / Country.get().bestTrains.size()),price_mul,user_price_mul,train_freq);
        extendedData += String.format("%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f,%f;\n",
                Country.get().roadKilometers,(Country.get().trainKilometers/Country.get().roadKilometers),Country.get().trainKilometers,Country.get().trainMoney,
                (totalRoad / Country.get().bestRoads.size()),getAvgOfRoad((con) -> con.getPrice(con.getTimeStart())),getAvgOfRoad(TravelConnection::getEnvFriendly),getAvgOfRoad((con) -> con.getTimeEnd() - con.getTimeStart()),0f,0f,
                (totalTrain / Country.get().bestTrains.size()),
                getAvgOfTrain((con) -> con.getPrice(con.getTimeStart())),1f,getAvgOfTrain((con) -> con.getTimeEnd() - con.getTimeStart()),getAvgOfTrain((con) -> (double) con.getChanges()),-1.0f,
                price_mul,user_price_mul,train_freq);
    }

    private static <T> double getAvgOf(List<T> data,Function<T,Double> valExtracotr){
        double sum = 0;
        for(T datum : data){
            sum += valExtracotr.apply(datum);
        }

        return sum/data.size();
    }

    private static double getAvgOfRoad(Function<TravelConnection,Double> valExtracotr){
        return getAvgOf(Country.get().bestRoads,valExtracotr);
    }

    private static double getAvgOfTrain(Function<TravelConnection,Double> valExtracotr){
        return getAvgOf(Country.get().bestTrains,valExtracotr);
    }

    public static void write(){
        try{
            int index = 0;
            while(new File("results" + index + ".csv").exists())index++;
            Files.write(Path.of("results" + index + ".csv"),data.getBytes());
        }catch(IOException e){
            System.out.println(data);
            throw new RuntimeException(e);
        }
    }

    public static void writeComplex(){
        try{
            int index = 0;
            while(new File("resultsCmplx" + index + ".csv").exists())index++;
            Files.write(Path.of("resultsCmplx" + index + ".csv"),extendedData.getBytes());
        }catch(IOException e){
            System.out.println(data);
            throw new RuntimeException(e);
        }
    }
}
