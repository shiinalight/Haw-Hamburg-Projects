/***********************************************************************
 globals SP Lab
 ***********************************************************************/

// Lab 3, task 3: lowpass 2 with 32-bit and 16-bit accumulator
#include "FIR_LP2.h"              // asFirCoeLP2[119], N_FIR_LP2_COE

#define N_COE N_FIR_LP2_COE       // 119 coefficients

int16_t asFirDelays[N_COE];       // delay line (circular buffer)
int16_t sWriteIdx = 0;            // position of the newest sample

/***********************************************************************
 end of globals SP Lab
 ***********************************************************************/
/*********************************************************************
 @brief    PRU interrupt for ADC
 @param    -
 @return   -
 ***********************************************************************/
__interrupt void adcInt (void)
{
    static int16_t sX, i, k;
    static int32_t lFirAccu32;                  // 32-bit accumulator
    static int16_t sFirAccu16;                  // 16-bit accumulator (step 3-4)

    // read ADC channels
    g_i16Data[0] = PRU_addaRegs->adc[0];
    g_i16Data[1] = PRU_addaRegs->adc[1];

    // store newest sample in the circular buffer
    sX = g_i16Data[0];                          // input: ADC 0
    asFirDelays[sWriteIdx] = sX;

    lFirAccu32 = 0;
    sFirAccu16 = 0;
    k = sWriteIdx;                              // b0 * newest sample

    for (i = 0; i < N_COE; i++)
    {
        // 32 bit: keep full product, round only once at the end
        lFirAccu32 += (int32_t)asFirCoeLP2[i] * asFirDelays[k];

        // 16 bit: cut every product to 16 bit BEFORE adding     (step 3-4)
        sFirAccu16 += (int16_t)(((int32_t)asFirCoeLP2[i] * asFirDelays[k]) >> 15);

        if (--k < 0) k = N_COE - 1;             // one step back in time, wrap
    }

    if (++sWriteIdx >= N_COE) sWriteIdx = 0;    // next write position

    // 32-bit result: Q15 -> int16, with saturation
    lFirAccu32 >>= 15;
    if (lFirAccu32 > 32767) lFirAccu32 = 32767;
    if (lFirAccu32 < -32768) lFirAccu32 = -32768;

    g_i16Data[0] = (int16_t)lFirAccu32;         // DAC 0: LP2, 32-bit accumulator
    g_i16Data[1] = sFirAccu16;                  // DAC 1: LP2, 16-bit accumulator (step 5)
}
