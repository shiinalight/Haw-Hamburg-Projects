library ieee;
use ieee.std_logic_1164.all;
entity boolean_logic is
  port (
    din0  : in  std_logic;
    din1  : in  std_logic_vector(1 downto 0);
    din2  : in  std_logic_vector(2 downto 0);
    dout0 : out std_logic_vector(3 downto 0);
    dout1 : out std_logic;
    dout2 : out std_logic
  );
end boolean_logic;
architecture rtl of boolean_logic is
begin
process(din0,din1,din2)
    variable x1: std_logic;
    variable x2: std_logic;
    variable x3: std_logic;
begin
    x1 := din0 NOR din1(0);
    x2:=din0 AND din2(0);
    dout0(0) <= x1 OR x2;
    x3:= din2(0) XNOR  din2(2);
    dout0(1) <= NOT x2;
    dout0(2) <= NOT x2;
    dout0(3)  <= x3 NOR din1(1);
    dout1  <= din2(1);
    dout2  <= din2(1);
end process;
end rtl;
