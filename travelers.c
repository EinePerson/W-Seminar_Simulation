#include <stdio.h>
#include <stdlib.h>

int main(int argc,char** argv){
    if(argc < 4)return -1;

    float train = max(0,atof(argv[1])) * 10;
    float fastTrain = max(0,atof(argv[2])) * 10;
    float car = max(0,atof(argv[3])) * 10;

    float total = train + fastTrain + car;
    total *= 2;

    printf("Train travelers %f;\nFast train travelers %f;\nCar travelers %f;\n",0.5 * train + train / total,0.5 * fastTrain + fastTrain / total,0.5 * car + car / total);
    return 0;
}