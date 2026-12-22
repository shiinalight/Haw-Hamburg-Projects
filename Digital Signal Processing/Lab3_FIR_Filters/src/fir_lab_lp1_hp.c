/***********************************************************************
 globals SP Lab
 ***********************************************************************/

// Lab 3, task 2: FIR lowpass 1 + highpass
#include "FIR_LP1.h"              // asFirCoeLP1[67], N_FIR_LP1_COE
#include "FIR_HP.h"               // asFirCoeHP[67], N_FIR_HP_COE

#define N_COE N_FIR_LP1_COE       // 67 coefficients for both filters

int16_t asFirDelays[N_COE];       // shared delay line (circular buffer)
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
    static int32_t lFirAccu32LP, lFirAccu32HP; // accumulators: lowpass 1, highpass

    // read ADC channels
    g_i16Data[0] = PRU_addaRegs->adc[0];
    g_i16Data[1] = PRU_addaRegs->adc[1];

    // store newest sample in the circular buffer
    sX = g_i16Data[0];                          // input: ADC 0
    asFirDelays[sWriteIdx] = sX;

    lFirAccu32LP = 0;
    lFirAccu32HP = 0;
    k = sWriteIdx;                              // b0 * newest sample

    for (i = 0; i < N_COE; i++)
    {
        lFirAccu32HP += (int32_t)asFirCoeHP[i] * asFirDelays[k];
        lFirAccu32LP += (int32_t)asFirCoeLP1[i] * asFirDelays[k];   // step 4
        if (--k < 0) k = N_COE - 1;             // one step back in time, wrap
    }

    if (++sWriteIdx >= N_COE) sWriteIdx = 0;    // next write position

    // Q15 -> int16, with saturation
    lFirAccu32HP >>= 15;
    lFirAccu32LP >>= 15;
    if (lFirAccu32HP > 32767) lFirAccu32HP = 32767;
    if (lFirAccu32HP < -32768) lFirAccu32HP = -32768;
    if (lFirAccu32LP > 32767) lFirAccu32LP = 32767;
    if (lFirAccu32LP < -32768) lFirAccu32LP = -32768;

    g_i16Data[0] = (int16_t)lFirAccu32HP;       // DAC 0: highpass
    g_i16Data[1] = (int16_t)lFirAccu32LP;       // DAC 1: lowpass 1     (step 4)
}
