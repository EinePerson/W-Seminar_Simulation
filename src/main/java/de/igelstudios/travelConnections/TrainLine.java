package de.igelstudios.travelConnections;

import de.igelstudios.Constants;
import de.igelstudios.Country;
import de.igelstudios.TravelPoint;
import de.igelstudios.Type;
import de.igelstudios.igelengine.client.graphics.Line;
import de.igelstudios.igelengine.client.graphics.Renderer;

public class TrainLine {
    private TravelPoint[] path;

    private double frequencyDay;
    private double frequencyNight;

    private Type.TrainType trainType;

    public TrainLine(Type.TrainType type,double frequencyDay,double frequencyNight,TravelPoint ... path) {
        this.trainType = type;
        this.frequencyDay = frequencyDay * Constants.TRAIN_FREQUENCY_MULTIPLIER;
        this.frequencyNight = frequencyNight * Constants.TRAIN_FREQUENCY_MULTIPLIER;
        this.path = path;

        float totalDistance = 0f;
        for(int i = 0; i < path.length - 1; i++){
            totalDistance += path[i].getPos().distance(path[i + 1].getPos());
        }

        for(int i = 0; i < path.length - 1; i++){
            float distance = path[i].getPos().distance(path[i + 1].getPos());
            int intervals = Math.max ((int) Math.ceil(Math.max(this.frequencyDay,this.frequencyNight)),1);
            int slotTime = (int) Math.round(distance / type.getSpeed());
            Line line = new Line(path[i].getPos(),path[i + 1].getPos(),0.25f + type.ordinal() * 0.1f);
            line.setType(Line.Type.RIGHT);
            line.setColor(0x70 << type.ordinal() * 8);
            line.setA(1.0f);
            //Renderer.get().render(line);
            TrainConnections con = new TrainConnections(path[i],path[i + 1],intervals,type,slotTime,this.frequencyDay,this.frequencyNight,line);
            path[i].addConnection(con);
            Country.get().addConnection(con);
            con = new TrainConnections(path[i + 1],path[i],intervals,type,slotTime,this.frequencyDay,this.frequencyNight,line);
            path[i + 1].addConnection(con);
            Country.get().addConnection(con);
        }
    }


}
