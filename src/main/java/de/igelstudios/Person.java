package de.igelstudios;

import de.igelstudios.travelConnections.RoadConnection;
import de.igelstudios.travelConnections.TrainConnections;
import de.igelstudios.travelConnections.TravelConnection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Person {
    public static int debug_CheckCall = 0;

    private Type.PeopleType type;

    public TravelPoint home;
    public Map<Type.RequiredDestinationTypes,TravelPoint> destinations;
    public Map<Type.RequiredDestinationTypes,Boolean> fulfilledTypes;

    public TravelConnection travelConnection;

    public final double biasPrice,biasChange,biasEnv,biasTime,biasAvailability;

    public Person(Type.PeopleType type){
        fulfilledTypes = new HashMap<>();
        destinations = new HashMap<>();
        this.type = type;

        for(Type.RequiredDestinationTypes value : Type.RequiredDestinationTypes.values()){
            fulfilledTypes.put(value,false);
        }

        int customerType = Country.get().getRandom().nextInt(10);
        if(customerType == 0) biasPrice = 1.2;
        else biasPrice = 1.0;

        if(customerType == 1)biasChange = 1.2;
        else biasChange = 1.0;

        if(customerType == 2)biasEnv = 1.2;
        else biasEnv = 1.0;

        if(customerType == 3)biasTime = 1.2;
        else biasTime = 1.0;

        if(customerType == 4)biasAvailability = 1.2;
        else biasAvailability = 1.0;

    }

    public Type.PeopleType getType() {
        return type;
    }

    private boolean allDone(){
        for(Boolean value : fulfilledTypes.values()){
            if(!value)return false;
        }

        return true;
    }

    private Type.RequiredDestinationTypes generateDestination(){
        int count = 0;
        for(Type.RequiredDestinationTypes requiredDestinationTypes : destinations.keySet()){
            if(!fulfilledTypes.get(requiredDestinationTypes))count++;
        }

        if(count == 0)return null;
        int id = Country.get().getRandom().nextInt(count);
        for(Type.RequiredDestinationTypes requiredDestinationTypes : destinations.keySet()){
            if(!fulfilledTypes.get(requiredDestinationTypes))id--;
            if(id <= 0){
                return requiredDestinationTypes;
            }
        }
        return null;
    }

    private TravelConnection findPreferredConnection(List<TravelConnection> cons,boolean force){
        double[] ratings = new double[cons.size()];
        for(int i = 0; i < cons.size(); i++){
            ratings[i] = cons.get(i).getRating();
        }

        double max = -100000;
        int index = -1;

        double trainMax = max;
        double roadMax = max;
        int trainIndex = index;
        int roadIndex = index;
        for(int i = 0; i < ratings.length; i++){
            if(cons.get(i).getConnections().getFirst() instanceof TrainConnections){
                if(ratings[i] > trainMax){
                    trainMax = ratings[i];
                    trainIndex = i;
                }
            }

            if(cons.get(i).getConnections().getFirst() instanceof RoadConnection){
                if(ratings[i] > roadMax){
                    roadMax = ratings[i];
                    roadIndex = i;
                }
            }

            if(ratings[i] > max){
                max = ratings[i];
                index = i;
            }
        }

        if(roadIndex != -1 && trainIndex != -1){
            Country.get().bestTrains.add(cons.get(trainIndex));
            Country.get().bestRoads.add(cons.get(roadIndex));
        }

        if(index == -1){
            System.out.println("Err");
        }

        return cons.get(index);
    }

    public void checkAndGenerateTravel(TravelPoint current){
        debug_CheckCall++;
        if(type.getTravelChance(Country.get().getTimeOfDay()) > Country.get().getRandom().nextDouble()){
            if(allDone())return;
            Type.RequiredDestinationTypes type = null;
            TravelPoint destination;
            if(current != home)destination = home;
            else{
                type = generateDestination();
                destination = destinations.get(generateDestination());
            }
            if(current == destination)return;
            List<TravelConnection> cons = Country.get().findConnection(current,destination,this);
            travelConnection = findPreferredConnection(cons,current != home);
            if(travelConnection != null){
                travelConnection.close();
                travelConnection.start();
                current.removeVisitor(this);
                if(type != null)fulfilledTypes.put(type,true);
            }
        }
    }

    public void reset(){
        fulfilledTypes.forEach((type,val) -> fulfilledTypes.put(type,false));
    }

    public void populateDestination(Type.RequiredDestinationTypes type,TravelPoint destination){
        destinations.put(type,destination);
    }

    public void setHome(TravelPoint home) {
        this.home = home;
    }
}
