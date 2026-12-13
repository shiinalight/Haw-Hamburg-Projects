---------------------------------------------
-- @file: boolean_logic_tb.vhd
--
-- @data 01/11/26
--
-- @autor: n/a
--
-- @description: HAW Hamburg [IE03-DIL]
--				 boolean logic testbench for lab exercise 2
--				 (PART 2)
--
---------------------------------------------
-- libraries
library ieee;
use ieee.std_logic_1164.all;


---------------------------------------------
-- entity
entity boolean_logic_tb is
end boolean_logic_tb;

---------------------------------------------
-- architecture
architecture Behavioral of boolean_logic_tb is

---------------------------------------------
-- module declaration

-- component : device under test
component boolean_logic is
	port (
		din0  : in  std_logic;
		din1  : in  std_logic_vector(1 downto 0);
		din2  : in  std_logic_vector(2 downto 0);
		dout0 : out std_logic_vector(3 downto 0);
		dout1 : out std_logic;
		dout2 : out std_logic
	);
end component;

-- declare and initialize for each port a signal
signal din0_s  : std_logic := '0';
signal din1_s  : std_logic_vector(1 downto 0) := (others => '0');
signal din2_s  : std_logic_vector(2 downto 0) := (others => '0');
signal dout0_s : std_logic_vector(3 downto 0);
signal dout1_s : std_logic;
signal dout2_s : std_logic;

-- constants
constant DELAY : time := 10 ns;

begin

---------------------------------------------
-- component instantiation
i_boolean_logic : boolean_logic
	port map (
	din0  => din0_s,
	din1  => din1_s,
	din2  => din2_s,
	dout0 => dout0_s,
	dout1 => dout1_s,
	dout2 => dout2_s
	);


---------------------------------------------
-- stimuli process (Tab. 3: din = din2 & din1 & din0)
process
begin

	-- 0 ns: din = 000001 -> din0
	din2_s <= "000"; din1_s <= "00"; din0_s <= '1';
	wait for DELAY;

	-- 10 ns: din = 000010 -> din1(0)
	din2_s <= "000"; din1_s <= "01"; din0_s <= '0';
	wait for DELAY;

	-- 20 ns: din = 000100 -> din1(1)
	din2_s <= "000"; din1_s <= "10"; din0_s <= '0';
	wait for DELAY;

	-- 30 ns: din = 001000 -> din2(0)
	din2_s <= "001"; din1_s <= "00"; din0_s <= '0';
	wait for DELAY;

	-- 40 ns: din = 010000 -> din2(1)
	din2_s <= "010"; din1_s <= "00"; din0_s <= '0';
	wait for DELAY;

	-- 50 ns: din = 100000 -> din2(2)
	din2_s <= "100"; din1_s <= "00"; din0_s <= '0';
	wait for DELAY;

	-- end of test
	wait for DELAY;
	wait;
end process;

end Behavioral;
