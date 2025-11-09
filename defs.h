double FLEXIBILITY = 0.25;
double COST = 0.18;
double SPEED = 0.44;
double COMFORT = 0.32;
double ENVIRONMENT = 0.14;
double RELIABILITY = 0.285;

#define TICKET_REGIO 0.29
#define TICKET_ICE 0.16

#define AUSZAHLUNGS_MULTIPLIER 10
double PERSON_MULTIPLIER = 10;

#define TRASSEN_NORMAL (5.952 + 1.2 + 1.36 + 1.97)
#define TRASSEN_ICE (19.27 + 3.16 + 7.49 + 8.03)
#define MAINTANANCE_NORMAL 1.51
#define MAINTANANCE_ICE 8.11

#define TYPE_DELTA 0.5

#include <stdio.h>

float max(float a,float b){
    if(a > b)return a;
    return b;
}

double calcVals(double f,double p,double v,double b,double u,double z){
    return f * FLEXIBILITY + p * COST + v * SPEED + b * COMFORT + u * ENVIRONMENT + z * RELIABILITY;
}

double calcValsArr(double* arr){
    double val = calcVals(arr[0],arr[1],arr[2],arr[3],arr[4],arr[5]);
    return val;
}

double userCount(double train,double fastTrain,double car,int target){
    train = max(0,train * AUSZAHLUNGS_MULTIPLIER);
    fastTrain = max(0,fastTrain * AUSZAHLUNGS_MULTIPLIER);
    car = max(0,car * AUSZAHLUNGS_MULTIPLIER);
    double total =  train + fastTrain + car;
    total *= 2;
    if(target == 0){
        return train * 0.5 + train / total;
    }else if(target == 1){
        return fastTrain * 0.5 + fastTrain / total;
    }else if(target == 2){
        return car * 0.5 + car / total;
    }
    return -1;
}

