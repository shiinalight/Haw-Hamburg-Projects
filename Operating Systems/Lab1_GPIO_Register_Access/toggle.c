/*
 * toggle.c - Bare-metal GPIO 24 toggling on the Raspberry Pi 5 (RP1 I/O chip)
 *
 * Writes directly to the RP1 GPIO registers through /dev/mem + mmap(),
 * so every pin change is a single store - no system call per toggle.
 *
 * Build:  gcc -Wall -O2 -o toggle toggle.c
 * Run:    sudo ./toggle            (Ctrl+C to stop)
 *
 * Register offsets, read on the lab Pi with  sudo grep gpio /proc/iomem :
 *   1f000d0000  IO_BANK0    -> offset 0xd0000
 *   1f000e0000  SYS_RIO0    -> offset 0xe0000
 *   1f000f0000  PADS_BANK0  -> offset 0xf0000
 *   (offset = start address - RP1 base 0x1f00000000)
 *
 * Measured on GPIO 24 (header pin 18): square wave at 19.9955 MHz.
 */
#include <stdio.h>
#include <stdint.h>      // uint32_t: exactly 32 bits, like a register
#include <fcntl.h>       // open, O_RDWR, O_SYNC
#include <unistd.h>      // close
#include <sys/mman.h>    // mmap, munmap

#define RP1_BASE        0x1f00000000ULL   // ULL: 64-bit constant
#define IO_BANK0_OFF    0x0d0000          // from /proc/iomem
#define SYS_RIO0_OFF    0x0e0000          // from /proc/iomem
#define PADS_BANK0_OFF  0x0f0000          // from /proc/iomem
#define PIN             24
#define PAGE_SIZE       0x1000
#define RIO_SIZE        0x4000            // the RIO "doors" reach up to 0x3FFF

int main(void)
{
    /* --- Step 2: open /dev/mem and map the three register blocks --- */
    int fd = open("/dev/mem", O_RDWR | O_SYNC);   // read/write, no caching
    if (fd < 0) { perror("open /dev/mem"); return 1; }

    volatile uint32_t *io_bank0 = mmap(NULL, PAGE_SIZE, PROT_READ | PROT_WRITE,
                                       MAP_SHARED, fd, RP1_BASE + IO_BANK0_OFF);
    volatile uint32_t *sys_rio0 = mmap(NULL, RIO_SIZE, PROT_READ | PROT_WRITE,
                                       MAP_SHARED, fd, RP1_BASE + SYS_RIO0_OFF);
    volatile uint32_t *pads_bank0 = mmap(NULL, PAGE_SIZE, PROT_READ | PROT_WRITE,
                                         MAP_SHARED, fd, RP1_BASE + PADS_BANK0_OFF);

    /* Your part: error check. mmap returns MAP_FAILED (not NULL) on error. */
    if (io_bank0 == MAP_FAILED || sys_rio0 == MAP_FAILED || pads_bank0 == MAP_FAILED) {
        perror("mmap");
        /* unmap whatever did succeed, then give up */
        if (io_bank0   != MAP_FAILED) munmap((void *)io_bank0,   PAGE_SIZE);
        if (sys_rio0   != MAP_FAILED) munmap((void *)sys_rio0,   RIO_SIZE);
        if (pads_bank0 != MAP_FAILED) munmap((void *)pads_bank0, PAGE_SIZE);
        close(fd);
        return 1;
    }

    /* --- Step 3: configure the pin --- */
    // FUNCSEL: CTRL register of GPIO n is at byte 8*n+4 -> index 2*n+1. Bits 4..0 = 5 (RIO).
    io_bank0[2 * PIN + 1] = (io_bank0[2 * PIN + 1] & ~0x1Fu) | 5;
    // Pad: index 0 is VOLTAGE_SELECT, GPIO n at index 1+n. Clear bit 7 (OD = output disable).
    pads_bank0[1 + PIN] &= ~(1u << 7);
    // Output enable: OE at 0x04, via the SET door (+0x2000) -> 0x2004.
    sys_rio0[0x2004 / 4] = 1u << PIN;

    /* Debug print (helps if the scope shows nothing): FUNCSEL must be 5, OD must be 0 */
    printf("FUNCSEL = %u, OD = %u\n",
           io_bank0[2 * PIN + 1] & 0x1Fu,
           (pads_bank0[1 + PIN] >> 7) & 1u);

    /* --- Step 4: toggle via the XOR door (OUT at 0x00, XOR door at +0x1000) --- */
    volatile uint32_t *out_xor = &sys_rio0[0x1000 / 4];   // & = address of
    printf("Toggling GPIO %d. Ctrl+C to stop.\n", PIN);
    while (1) {
        *out_xor = 1u << PIN;     // each write flips the pin: no if, no state variable
    }

    /* --- Step 5: clean up (never reached with the endless loop, but good practice) --- */
    munmap((void *)io_bank0,   PAGE_SIZE);
    munmap((void *)sys_rio0,   RIO_SIZE);
    munmap((void *)pads_bank0, PAGE_SIZE);
    close(fd);
    return 0;
}
