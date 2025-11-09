#include <stdio.h>
#include <stdlib.h>

#include "defs.h"

int main(int argc,char** argv){
    if(argc < 7)return -1;

    double likenes[6];

    likenes[0] = atof(argv[1]) * FLEXIBILITY;
    likenes[1] = atof(argv[2]) * COST;
    likenes[2] = atof(argv[3]) * SPEED;
    likenes[3] = atof(argv[4]) * COMFORT;
    likenes[4] = atof(argv[5]) * ENVIRONMENT;
    likenes[5] = atof(argv[6]) * RELIABILITY;

    if(argc > 7){
        int val = atoi(argv[7]);
        if(val >= 0 && val <= 6)likenes[val] *= 1.2;
    }
    double sigLikeness = 0;
    for(int i = 0; i < 6;i++)sigLikeness += likenes[i];

    printf("%f\n",sigLikeness);
    return 0;
}