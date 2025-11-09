#include "defs.h"
#include <stdio.h>

double valsTrain[6] = {0,1,0,0,1,-1};
double valsFastTrain[6] = {0,0,1,1,1,-1};
double valsCar[6] = {1,0,1,0,-1,1};


void exec(){
    double likeNesTrain[9];
    double likeNesFastTrain[9];
    double likeNesCar = calcValsArr(valsCar);

    
    for(int i = 0;i < 2;i++){
        valsTrain[i] += TYPE_DELTA;
        valsFastTrain[i] += TYPE_DELTA;
        likeNesTrain[i * 2] = calcValsArr(valsTrain);
        likeNesFastTrain[i * 2] = calcValsArr(valsFastTrain);
        valsTrain[i] -= TYPE_DELTA;
        valsFastTrain[i] -= TYPE_DELTA;
    }

    valsTrain[5] += TYPE_DELTA;
    valsFastTrain[5] += TYPE_DELTA;
    likeNesTrain[4] = calcValsArr(valsTrain);
    likeNesFastTrain[4] = calcValsArr(valsFastTrain);
    valsTrain[5] -= TYPE_DELTA;
    valsFastTrain[5] -= TYPE_DELTA;

    valsTrain[3] += 0.5 * TYPE_DELTA;
    valsFastTrain[3] += 0.5 * TYPE_DELTA;
    likeNesTrain[6] = calcValsArr(valsTrain);
    likeNesFastTrain[6] = calcValsArr(valsFastTrain);
    valsTrain[3] -= 0.5 * TYPE_DELTA;
    valsFastTrain[3] -= 0.5 * TYPE_DELTA;

    for(int i = 0;i < 2;i++){
        valsTrain[i] -= TYPE_DELTA;
        valsFastTrain[i] -= TYPE_DELTA;
        likeNesTrain[i * 2 + 1] = calcValsArr(valsTrain);
        likeNesFastTrain[i * 2 + 1] = calcValsArr(valsFastTrain);
        valsTrain[i] += TYPE_DELTA;
        valsFastTrain[i] += TYPE_DELTA;
    }

    valsTrain[5] -= TYPE_DELTA;
    valsFastTrain[5] -= TYPE_DELTA;
    likeNesTrain[5] = calcValsArr(valsTrain);
    likeNesFastTrain[5] = calcValsArr(valsFastTrain);
    valsTrain[5] += TYPE_DELTA;
    valsFastTrain[5] += TYPE_DELTA;

    valsTrain[3] -= 0.5 * TYPE_DELTA;
    valsFastTrain[3] -= 0.5 * TYPE_DELTA;
    likeNesTrain[7] = calcValsArr(valsTrain);
    likeNesFastTrain[7] = calcValsArr(valsFastTrain);
    valsTrain[3] += 0.5 * TYPE_DELTA;
    valsFastTrain[3] += 0.5 * TYPE_DELTA;

    likeNesTrain[8] = calcValsArr(valsTrain);
    likeNesFastTrain[8] = calcValsArr(valsFastTrain);

    double trainCustomers[9];
    double fastTrainCustomers[9];

    for(int i = 0;i < 9;i++){
        trainCustomers[i] = userCount(likeNesTrain[i],likeNesFastTrain[i],likeNesCar,0) * PERSON_MULTIPLIER;
        fastTrainCustomers[i] = userCount(likeNesTrain[i],likeNesFastTrain[i],likeNesCar,1) * PERSON_MULTIPLIER;
    }

    double standartTicketIncome = trainCustomers[8] * TICKET_REGIO;
    //printf("%f,%f",standartTicketIncome,trainCustomers[6]);
    double standartFastTicketIncome = fastTrainCustomers[8] * TICKET_ICE;

    double pES = TICKET_REGIO * (1 + 0.5 * TYPE_DELTA) * trainCustomers[3] - standartTicketIncome;
    double pEF = TICKET_ICE * (1 + 0.5 * TYPE_DELTA) * fastTrainCustomers[3] - standartFastTicketIncome;
    double pSS = TICKET_REGIO * (1 - 0.5 * TYPE_DELTA) * trainCustomers[2] - standartTicketIncome;
    double pSF = TICKET_ICE * (1 - 0.5 * TYPE_DELTA) * fastTrainCustomers[2] - standartFastTicketIncome;

    double fES = (TICKET_REGIO * trainCustomers[0] - TRASSEN_NORMAL * 0.5 * TYPE_DELTA) * (trainCustomers[0] > 0) - standartTicketIncome;
    double fEF = (TICKET_ICE * fastTrainCustomers[0] - TRASSEN_ICE * 0.5 * TYPE_DELTA) * (fastTrainCustomers[0] > 0) - standartFastTicketIncome;
    double fSS = (TICKET_REGIO * trainCustomers[1] + TRASSEN_NORMAL * 0.5 * TYPE_DELTA) * (trainCustomers[1] > 0) - standartTicketIncome;
    double fSF = (TICKET_ICE * fastTrainCustomers[1] + TRASSEN_ICE * 0.5 * TYPE_DELTA) * (fastTrainCustomers[1] > 0) - standartFastTicketIncome;

    double cES = (TICKET_REGIO * trainCustomers[6] - MAINTANANCE_NORMAL * 0.25 * TYPE_DELTA) * (trainCustomers[6] > 0) - standartTicketIncome;
    double cEF = (TICKET_ICE * fastTrainCustomers[6] - MAINTANANCE_ICE * 0.25 * TYPE_DELTA) * (fastTrainCustomers[6] > 0) - standartFastTicketIncome;
    double cSS = (TICKET_REGIO * trainCustomers[7] + MAINTANANCE_NORMAL * 0.25 * TYPE_DELTA) * (trainCustomers[7] > 0) - standartTicketIncome;
    double cSF = (TICKET_ICE * fastTrainCustomers[7] + MAINTANANCE_ICE * 0.25 * TYPE_DELTA) * (fastTrainCustomers[7] > 0) - standartFastTicketIncome;

    double mES = (TICKET_REGIO * trainCustomers[4] - MAINTANANCE_NORMAL * 0.5 * TYPE_DELTA) * (trainCustomers[4] > 0) - standartTicketIncome;
    double mEF = (TICKET_ICE * fastTrainCustomers[4] - MAINTANANCE_ICE * 0.5 * TYPE_DELTA) * (fastTrainCustomers[4] > 0) - standartFastTicketIncome;
    double mSS = (TICKET_REGIO * trainCustomers[5] + MAINTANANCE_NORMAL * 0.5 * TYPE_DELTA) * (trainCustomers[5] > 0) - standartTicketIncome;
    double mSF = (TICKET_ICE * fastTrainCustomers[5] + MAINTANANCE_ICE * 0.5 * TYPE_DELTA) * (fastTrainCustomers[5] > 0) - standartFastTicketIncome;

    if(pES > 0 || pEF < 0 || pSS < 0 || pEF > 0 || fES > 0 || fEF > 0 || fSS > 0 || fSF < 0 || cES > 0 || cEF > 0 || cSS > 0 || cSF < 0 || mES > 0 || mEF > 0 || mSS > 0 || mSF < 0){
        printf("%f,%f,%f,%f,%f,%f,%f\n\n",FLEXIBILITY,COST,SPEED,COMFORT,ENVIRONMENT,RELIABILITY,PERSON_MULTIPLIER);
        printf("%f,%f;%f\n\n",standartTicketIncome,standartFastTicketIncome,standartTicketIncome + standartFastTicketIncome);

        printf("%f,%f;%f,%f;\n",likeNesTrain[3],pES,likeNesFastTrain[3],pEF);
        printf("%f,%f;%f,%f;\n\n",likeNesTrain[2],pSS,likeNesFastTrain[2],pSF);
        
        printf("%f,%f;%f,%f;\n",likeNesTrain[0],fES,likeNesFastTrain[0],fEF);
        printf("%f,%f;%f,%f;\n\n",likeNesTrain[1],fSS,likeNesFastTrain[1],fSF);

        printf("%f,%f;%f,%f;\n",likeNesTrain[6],cES,likeNesFastTrain[6],cEF);
        printf("%f,%f;%f,%f;\n\n",likeNesTrain[7],cSS,likeNesFastTrain[7],cSF);

        printf("%f,%f;%f,%f;\n",likeNesTrain[4],mES,likeNesFastTrain[0],mEF);
        printf("%f,%f;%f,%f;\n\n",likeNesTrain[5],mSS,likeNesFastTrain[1],mSF);

        printf("%f,%f;%f,%f;%f,%f;\n\n\n",likeNesTrain[8],0.0f,likeNesFastTrain[8],0.0f,likeNesCar,0.0f);
    }
}

int main(){
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;

    FLEXIBILITY *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    FLEXIBILITY /= 1.2;

    COST *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    COST /= 1.2;

    SPEED *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    SPEED /= 1.2;

    COMFORT *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    COMFORT /= 1.2;

    ENVIRONMENT *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    ENVIRONMENT /= 1.2;

    RELIABILITY *= 1.2;
    exec();
    PERSON_MULTIPLIER = 10;
    exec();
    PERSON_MULTIPLIER = 1;
    RELIABILITY /= 1.2;
}