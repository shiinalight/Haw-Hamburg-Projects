------------------------------------------------------------------
--
-- [IE3-DI] Digital Circuits
--
-- @name:   exhaustive_tb.vhd
-- @author: Nooshin Pourkamali
-- @description: Exhaustive check of adder and addsub
--				 TESTBENCH (simulation only)
--				 Applies all 256 x 256 x 2 input combinations and
--				 compares both designs with integer arithmetic.
--				 numeric_std is used here only as a reference,
--				 never in the designs themselves.
--
------------------------------------------------------------------

library IEEE;
use IEEE.std_logic_1164.all;
use IEEE.numeric_std.all;

entity exhaustive_tb is
end entity;

architecture behavioral of exhaustive_tb is

signal A_s, B_s, S_add, S_sub : std_logic_vector(7 downto 0);
signal ci_s, co_s, sel_s       : std_logic;
signal C_s, V_s, N_s, Z_s      : std_logic;

begin

dut_adder: entity work.adder
	port map(A => A_s, B => B_s, ci => ci_s, S => S_add, co => co_s);

dut_addsub: entity work.addsub
	port map(A => A_s, B => B_s, sel => sel_s, S => S_sub, C => C_s, V => V_s, N => N_s, Z => Z_s);

check: process
	variable ua, ub     : integer;	-- operands read as unsigned
	variable sa, sb     : integer;	-- operands read as signed
	variable expected   : integer;
	variable errors     : integer := 0;
	variable c_expected : boolean;
	variable v_expected : boolean;
begin
	for a in 0 to 255 loop
		for b in 0 to 255 loop
			for c in 0 to 1 loop
				A_s   <= std_logic_vector(to_unsigned(a, 8));
				B_s   <= std_logic_vector(to_unsigned(b, 8));
				if c = 1 then
					ci_s <= '1';  sel_s <= '1';
				else
					ci_s <= '0';  sel_s <= '0';
				end if;
				wait for 1 ns;

				ua := a;  ub := b;
				sa := to_integer(signed(A_s));
				sb := to_integer(signed(B_s));

				-- adder: co & S must equal A + B + ci
				if to_integer(unsigned(co_s & S_add)) /= ua + ub + c then
					errors := errors + 1;
				end if;

				-- addsub: result modulo 256
				if c = 0 then expected := ua + ub; else expected := ua - ub; end if;
				if to_integer(unsigned(S_sub)) /= (expected mod 256) then
					errors := errors + 1;
				end if;

				-- C: carry for addition, "no borrow" for subtraction
				if c = 0 then c_expected := (ua + ub > 255); else c_expected := (ua >= ub); end if;
				if (C_s = '1') /= c_expected then
					errors := errors + 1;
				end if;

				-- V: signed result outside -128..127
				if c = 0 then expected := sa + sb; else expected := sa - sb; end if;
				v_expected := (expected > 127) or (expected < -128);
				if (V_s = '1') /= v_expected then
					errors := errors + 1;
				end if;

				-- N and Z
				if N_s /= S_sub(7) or ((Z_s = '1') /= (S_sub = "00000000")) then
					errors := errors + 1;
				end if;
			end loop;
		end loop;
	end loop;

	report "exhaustive check finished, errors: " & integer'image(errors);
	wait;
end process check;

end behavioral;
