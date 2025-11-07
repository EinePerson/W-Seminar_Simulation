import de.igelstudios.Main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class DataCleaner {
    public static final double incs = (Main.incs * 100) / 100.0;

    public static void main(String[] args) throws IOException {
        String fileName;
        if(args.length > 0) fileName = args[0];
        else throw new IllegalArgumentException("Please provide a file name");


        List<ResultData> data = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(fileName))){
            String line = reader.readLine();
            while((line = reader.readLine()) != null){
                String[] fields = line.split(",");
                fields[18] = fields[18].replace(";","");
                data.add(new ResultData(Double.parseDouble(fields[0]),Double.parseDouble(fields[1]),Double.parseDouble(fields[2]),
                        Double.parseDouble(fields[3]),Double.parseDouble(fields[4]),Double.parseDouble(fields[5]),
                        Double.parseDouble(fields[6]),Double.parseDouble(fields[7]),Double.parseDouble(fields[8]),
                        Double.parseDouble(fields[9]),Double.parseDouble(fields[10]),Double.parseDouble(fields[11]),
                        Double.parseDouble(fields[12]),Double.parseDouble(fields[13]),Double.parseDouble(fields[14]),
                        Double.parseDouble(fields[15]),Double.parseDouble(fields[16]),Double.parseDouble(fields[17]),Double.parseDouble(fields[18])));
            }
        }

        for(ResultData datum : data){
            Type.setHigherValue(datum.trackMul);
            Type.setHigherValue(datum.freq);
            Type.setHigherValue(datum.userMul);
        }

        List<Type> cleanTypes = List.of(new Type("RatioTrack",ResultData::trackMul,ResultData::ratio),new Type("RatioUser",ResultData::userMul,ResultData::ratio)
                ,new Type("RatioFreq",ResultData::freq,ResultData::ratio),
                new Type("MoneyTrack",ResultData::trackMul,ResultData::trainMoney),new Type("MoneyUser",ResultData::userMul,ResultData::trainMoney)
                ,new Type("MoneyFreq",ResultData::freq,ResultData::trainMoney));

        for(ResultData datum : data){
            cleanTypes.forEach((type -> type.calc(datum)));
        }

        cleanTypes.forEach(Type::print);

    }

    //roadKilometers,ratio,trainKilometers,trainMoney,avgRoadScore,price,Env,Time,Changes,Availability,avgTrainScore,price,Env,Time,Changes,Availability,trackMul,userMul,freq\n;
    private record ResultData(double roadKilometers,double ratio,double trainKilometers,double trainMoney,
                              double avgRoadScore,double roadprice,double roadEnv,double roadTime,double roadChanges,double roadAvailability,
                              double avgTrainScore,double trainprice,double trainEnv,double trainTime,double trainChanges,double trainAvailability,
                              double trackMul,double userMul,double freq){

    }

    private record Type(double[] vals,int[] count,String name,Function<ResultData,Double> extractorFunctionKey,Function<ResultData,Double> extractorFunctionValue){
        private static double maxVal = 0;

        public Type(double max,String name,Function<ResultData,Double> extractorFunctionKey,Function<ResultData,Double> extractorFunctionValue){
            this(new double[(int) (max / incs + 1)],new int[(int) (max / incs + 1)],name,extractorFunctionKey,extractorFunctionValue);
        }

        public Type(String name,Function<ResultData,Double> extractorFunctionKey,Function<ResultData,Double> extractorFunctionValue){
            this(maxVal,name,extractorFunctionKey,extractorFunctionValue);
        }

        public static void setHigherValue(double val){
            if(val > maxVal)maxVal = val;
        }

        public void calc(ResultData data){
            int index = (int) Math.round(extractorFunctionKey.apply(data) * 1 / incs);
            count[index]++;
            vals[index] += extractorFunctionValue.apply(data);
        }

        public void print(){
            for(int i = 0; i < vals.length; i++){
                double val = i * incs;
                System.out.printf("%s at %.2f is %.2f\n",name,val,vals[i] / count[i]);
            }
        }
    }
}