#include <stdio.h>
#include <stdlib.h>
#include <stdbool.h>

#include "defs.h"

int main(int argc,char** argv){
    if(argc < 7)return -1;

    float standart[6];

    standart[0] = atof(argv[1]);
    standart[1] = atof(argv[2]);
    standart[2] = atof(argv[3]);
    standart[3] = atof(argv[4]);
    standart[4] = atof(argv[5]);
    standart[5] = atof(argv[6]);

    bool truncate = argc > 7;

    float biggest[6];
    double biggestVal;

    for(int i = -2;i < 3;i++){
        if(standart[0] + i < -2 || standart[0] + i > 2)continue;
        for(int j = -2;j < 3;j++){
            if(standart[1] + j < -2 || standart[1] + j > 2)continue;
            for(int k = -2;k < 3;k++){
                if(standart[2] + k < -2 || standart[2] + k > 2)continue;
                if(truncate && k != 0)continue;
                for(int l = -2;l < 3;l++){
                    if(standart[3] + l < -2 || standart[3] + l > 2)continue;
                    if(truncate && l != 0)continue;
                    for(int m = -2;m < 3;m++){
                        if(standart[4] + m < -2 || standart[4] + m > 2)continue;
                        if(truncate && m != 0)continue;
                        for(int n = -2;n < 3;n++){
                            if(standart[5] + n < -2 || standart[5] + n > 2)continue;
                            double val = calcVals(standart[0] +i,standart[1] +j,standart[2] +k,standart[3] +l,standart[4] +m,standart[5] +n);
                            if(val > biggestVal){
                                biggestVal = val;
                                biggest[0] = standart[0] +i;
                                biggest[1] = standart[1] +j;
                                biggest[2] = standart[2] +k;
                                biggest[3] = standart[3] +l;
                                biggest[4] = standart[4] +m;
                                biggest[5] = standart[5] +n;
                            }
                            printf("%sResults for %d,%d,%d,%d,%d,%d are %f\x1B[0m\n",val > 0.835?"\x1B[31m":"",standart[0] + i,standart[1] +j,standart[2] +k,standart[3] +l,standart[4] +m,standart[5] +n,val);
                        }
                    }
                }
            }
        }
    }

    printf("\n\nBiggest for %d,%d,%d,%d,%d,%d are %f\n",biggest[0],biggest[1],biggest[2],biggest[3],biggest[4],biggest[5],biggestVal);

    return 0;
}