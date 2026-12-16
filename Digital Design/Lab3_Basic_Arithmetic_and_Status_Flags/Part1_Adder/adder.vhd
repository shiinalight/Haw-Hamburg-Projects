------------------------------------------------------------------
--
-- [IE3-DI] Digital Circuits
--
-- @name:   adder.vhd
-- @author: Nooshin Pourkamali
-- @description: Ripple-Carry-Adder Unit
--				 DESIGN FILE
--				 8 full adders in a chain: S = A + B + ci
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
-- outside view of the circuit: its input and output ports
entity adder is
	port(
		A  	 : IN  std_logic_vector(7 downto 0);	-- Operand A (bitwidth 8)
     	B  	 : IN  std_logic_vector(7 downto 0);    -- Operand B (bitwidth 8)
        ci	 : IN  std_logic;						-- Carry In (bitwidth 1)

		S 	 : OUT std_logic_vector(7 downto 0);	-- Sum (bitwidth 8)
        co	 : OUT std_logic						-- Carry Out (bitwidth 1)
		);
end entity;

---------------------------------
-- architecture
-- inside view: what the circuit does
architecture rtl of adder is
begin

---------------------------------
-- combinatorial process
-- sensitivity list = all signals the process reads (A, B, ci)
add: process(A, B, ci)

-- variable declarations (_v = variable, updated immediately)
variable c_v : std_logic;						-- carry passed from stage to stage
variable S_v : std_logic_vector(7 downto 0);	-- collects the 8 sum bits
variable A_v, B_v : std_logic_vector(7 downto 0);	-- copies of the operands

begin
	-- 1. variable assignment: input signals -> variables
	A_v := A;
	B_v := B;
	c_v := ci;							-- carry into the first full adder (FA0)

	-- 2. data processing: ripple-carry adder
	-- the loop is unrolled by synthesis: each iteration i = one full adder FAi
	for i in 0 to 7 loop
		-- sum bit: 1 if an odd number of inputs is 1
		S_v(i) := A_v(i) xor B_v(i) xor c_v;
		-- carry out: a and b both 1 (generate), or carry in and a xor b (propagate)
		-- must come AFTER the sum line, because the sum needs the incoming carry
		c_v    := (A_v(i) and B_v(i)) or (c_v and (A_v(i) xor B_v(i)));
	end loop;

	-- 3. signal assignment: variables -> output ports
	S  <= S_v;
	co <= c_v;							-- carry out of FA7

end process add;

end architecture rtl;
