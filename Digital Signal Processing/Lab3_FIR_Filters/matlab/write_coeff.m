% How to create header file FIR_LP.h 
% Assumption :
% The coefficients of an FIR filter with N_Coe filter coefficients are 
% stored in b_FIR_coe. The FIR filter thus has a degree of (N_Coe-1)

function write_coeff(fid, asFirCoeLP, b_fir_coe, N_Coe);
fprintf(fid, 'int16_t ');
fprintf(fid, asFirCoeLP);
fprintf(fid,['[',num2str(N_Coe),']={\n']);
 
k = 0;
for p= 1: N_Coe;
   fprintf(fid,' %6.0f,', round(b_fir_coe(p)*32768) );
   k = k + 1;
   if k >5
     fprintf(fid, '\n');
     k = 0;
  end
end
fprintf(fid,'};\n\n');

%------------------------------------------------------------------
