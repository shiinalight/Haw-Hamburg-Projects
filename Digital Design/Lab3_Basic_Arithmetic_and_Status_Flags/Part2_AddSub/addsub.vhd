------------------------------------------------------------------
--
-- [IE3-DI] Digital Circuits
--
-- @name:   addsub.vhd
-- @author: Nooshin Pourkamali
-- @description: Adder and Subtractor Unit with Status Flags
--				 DESIGN FILE
--				 sel = 0: S = A + B
--				 sel = 1: S = A - B = A + not(B) + 1 (2's complement)
--
-- (c) 2025 HAW Hamburg
--
------------------------------------------------------------------

---------------------------------
-- libraries
-- only std_logic_1164: numeric_std (and its "+") is not allowed here
library IEEE;
use IEEE.std_logic_1164.all;

---------------------------------
-- entity
-- ci/co of the adder are removed: ci now comes from sel, co is flag C
entity addsub is
	port(
		A  	 : IN  std_logic_vector(7 downto 0);	-- Operand A (bitwidth 8)
     	B  	 : IN  std_logic_vector(7 downto 0);    -- Operand B (bitwidth 8)
        sel	 : IN  std_logic;						-- Select: 0 = add, 1 = subtract

		S 	 : OUT std_logic_vector(7 downto 0);	-- Result (bitwidth 8)
        C	 : OUT std_logic;						-- Carry flag: unsigned overflow
        V	 : OUT std_logic;						-- Overflow flag: signed overflow
        N	 : OUT std_logic;						-- Negative flag: result < 0 (signed)
        Z	 : OUT std_logic						-- Zero flag: result = 0
		);
end entity;

---------------------------------
-- architecture
architecture rtl of addsub is
begin

---------------------------------
-- combinatorial process
-- sensitivity list: ci replaced by sel; the MUXes only read A, B, sel
add: process(A, B, sel)

-- variable declarations (_v = variable, updated immediately)
variable c_v  : std_logic;						-- carry passed from stage to stage
variable c7_v : std_logic;						-- carry INTO bit 7 (needed for V)
variable S_v  : std_logic_vector(7 downto 0);	-- collects the 8 result bits
variable A_v, B_v : std_logic_vector(7 downto 0);	-- copies of the operands
variable C_flag_v, V_flag_v, N_flag_v, Z_flag_v : std_logic;	-- status flags

begin
	-- 1. variable assignment: input signals -> variables (incl. multiplexers)
	A_v := A;
	if sel = '1' then
		B_v := not B;		-- MUX on B:  subtract -> invert every bit of B
		c_v := '1';			-- MUX on ci: subtract -> carry in = 1 (the "+1")
	else
		B_v := B;			-- add -> B unchanged
		c_v := '0';			-- add -> no carry in
	end if;
	c7_v := '0';			-- default value, avoids a latch

	-- 2. data processing
	-- 2a. ripple-carry adder: each loop iteration i = one full adder FAi
	for i in 0 to 7 loop
		if i = 7 then
			c7_v := c_v;	-- save the carry going INTO the MSB before it is overwritten
		end if;
		S_v(i) := A_v(i) xor B_v(i) xor c_v;							-- sum bit
		c_v    := (A_v(i) and B_v(i)) or (c_v and (A_v(i) xor B_v(i)));	-- carry out
	end loop;

	-- 2b. status flags (Tab. 1 of the lab sheet)
	C_flag_v := c_v;						-- C = co (carry out of bit 7)
	V_flag_v := c_v xor c7_v;			-- V = co xor c7 (carry in/out of MSB differ -> wrong sign)
	N_flag_v := S_v(7);					-- N = MSB of the result (sign bit)
	if S_v = "00000000" then		-- Z = 1 only if all result bits are 0
		Z_flag_v := '1';
	else
		Z_flag_v := '0';
	end if;

	-- 3. signal assignment: variables -> output ports
	S <= S_v;
	C <= C_flag_v;
	V <= V_flag_v;
	N <= N_flag_v;
	Z <= Z_flag_v;

end process add;

end architecture rtl;
