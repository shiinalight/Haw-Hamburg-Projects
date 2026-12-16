------------------------------------------------------------------
--
-- [IE3-DI] Digital Circuits
--
-- @name:   addsub_tb.vhd
-- @author: Nooshin Pourkamali
-- @description: Adder and Subtractor Unit with Status Flags
--				 TESTBENCH
--
-- (c) 2025 HAW Hamburg
--
------------------------------------------------------------------

---------------------------------
-- libraries / packages 
-- numeric_std not needed: values are written as bit vectors
library IEEE;
use IEEE.std_logic_1164.all;

---------------------------------
-- entity
-- a testbench has no ports: it is a closed test environment around the DUT
entity addsub_tb is
end entity;

---------------------------------
-- architecture
architecture behavioral of addsub_tb is

-- signal/constant declarations
-- one signal per DUT port (_s = signal), connected in the port map below
signal cycle		: std_logic :='0';
signal A_s, B_s		: std_logic_vector(7 downto 0);
signal S_s			: std_logic_vector(7 downto 0);
signal sel_s		: std_logic;
signal C_s, V_s, N_s, Z_s : std_logic;

constant PERIOD		: time := 100 ns;
constant OFFSET		: time := 20 ns;

---------------------------------
-- component declaration for device under test (DUT)
-- must match the entity in addsub.vhd (sel instead of ci, flags instead of co)
component addsub
	port( 	
		A  	 : IN  std_logic_vector(7 downto 0);	-- Operand A (bitwidth 8)
     	B  	 : IN  std_logic_vector(7 downto 0);    -- Operand B (bitwidth 8)
        sel	 : IN  std_logic;						-- Select: 0 = add, 1 = subtract

		S 	 : OUT std_logic_vector(7 downto 0);	-- Result (bitwidth 8)
        C	 : OUT std_logic;						-- Carry flag (unsigned overflow)
        N	 : OUT std_logic;						-- Negative flag
        V	 : OUT std_logic;						-- Overflow flag (signed overflow)
        Z	 : OUT std_logic						-- Zero flag
		);
end component;

---------------------------------
-- data type for an 8 bit test-vector (stimulus-response record)
-- one record = inputs (stimulus) + expected outputs (response)
type stimulus_response_type is record
	operand_A	: std_logic_vector (7 downto 0);
    operand_B	: std_logic_vector (7 downto 0);
    select_in	: std_logic;
    result_S	: std_logic_vector (7 downto 0);
    carry		: std_logic;
    overflow	: std_logic;
    negative	: std_logic;
    zero		: std_logic;
end record;

-- data type for a complete test-vector set, 
-- NOTE: "range <>" means "unconstrained array" of arbitrary size
type stimulus_response_array_type is array (natural range <>) of stimulus_response_type;

-- definition of test-vector set
constant TEST_DATA: stimulus_response_array_type := (
--    A,          B,         sel,  S,          C,   V,   N,   Z
	("00000010", "00000001", '0', "00000011", '0', '0', '0', '0'),
	("00000010", "00000001", '1', "00000001", '1', '0', '0', '0'),
	("01000000", "01111000", '0', "10111000", '0', '1', '1', '0'),
	("01000000", "01111000", '1', "11001000", '0', '0', '1', '0'),
	("00000101", "00000101", '1', "00000000", '1', '0', '0', '1'),	-- 5 - 5 = 0: Z, no borrow
	("01111111", "00000001", '0', "10000000", '0', '1', '1', '0'),	-- 127 + 1: signed overflow
	("10000000", "00000001", '1', "01111111", '1', '1', '0', '0'),	-- -128 - 1: signed overflow (sub)
	("10000000", "10000000", '0', "00000000", '1', '1', '0', '1'),	-- 128 + 128: C, V and Z
	("00000001", "00000010", '1', "11111111", '0', '0', '1', '0'),	-- 1 - 2 = -1: borrow (C=0), N
	("01100100", "00110010", '0', "10010110", '0', '1', '1', '0'),	-- 100 + 50: V, N
	("11001000", "00010100", '1', "10110100", '1', '0', '1', '0'),	-- 200 - 20 = 180 / -56 - 20 = -76
	("11111111", "00000001", '0', "00000000", '1', '0', '0', '1')	-- 255 + 1 (fixed: S = 0, not "00001000")
    );

begin

---------------------------------
-- simulation cycle
-- time reference only, the combinational DUT does not use it
cycle <= not cycle after PERIOD/2;

---------------------------------
-- device under test (DUT) instantiation
-- connects the testbench signals to the addsub ports
i_addsub : addsub	
	port map( 	
		A  	=> A_s,
     	B  	=> B_s,
        sel	=> sel_s,

		S 	=> S_s,
        C	=> C_s,
        N	=> N_s,
        V	=> V_s,
        Z	=> Z_s
		);


---------------------------------
-- stimuli process
-- applies every test vector and checks the DUT outputs (self-checking)
stimuli: process
begin

	-- iterate through all test vectors
	for I in TEST_DATA'range loop 
		-- STIMULI: apply current data set from TEST DATA
        A_s <= TEST_DATA(I).operand_A;  
        B_s <= TEST_DATA(I).operand_B; 	
        sel_s <= TEST_DATA(I).select_in;
		-- propagation delay modeling: short wait, enough for behavioral simulation
        wait for OFFSET;
		
        -- RESPONSE: compare results with expected results from test vector:
        -- a mismatch prints a warning in the console, no warning = passed
        assert S_s = TEST_DATA(I).result_S report "error in sum" severity warning;
		assert N_s = TEST_DATA(I).negative report "error in negative flag" severity warning;
		assert C_s = TEST_DATA(I).carry report "error in carry flag" severity warning;
		assert V_s = TEST_DATA(I).overflow report "error in overflow flag" severity warning;
		assert Z_s = TEST_DATA(I).zero report "error in zero flag" severity warning;
		
    end loop; 
	
   ---------------------------------
   -- test finished
	wait for 3*PERIOD; 
	-- this stops simulation, don't be confused by the "failure" keyword
    -- (intended end, not an error)
    assert false report "planned end of simulation" severity failure; 
    wait;
end process stimuli;

end behavioral;
