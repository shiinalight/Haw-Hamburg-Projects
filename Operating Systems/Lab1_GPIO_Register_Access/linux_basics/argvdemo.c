/* argvdemo.c - argc = number of words on the command line (incl. program name),
 * argv[0] = program name, argv[1..argc-1] = the arguments (as strings).
 * Build: gcc -Wall -o argvdemo argvdemo.c     Run: ./argvdemo one two three */
#include <stdio.h>
int main(int argc, char *argv[])
{
    printf("argc = %d, argv[0] = %s\n", argc, argv[0]);
    for (int i = 1; i < argc; i++)
        printf("command line argument no. %d is %s\n", i, argv[i]);
    return 0;
}
