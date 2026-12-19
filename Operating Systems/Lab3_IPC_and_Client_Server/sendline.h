/* sendline.h - provided with the lab (not my code): TCP client helper.
   Connects to the server, sends one line, closes; retries once. */
#include <arpa/inet.h>
#include <string.h>
#include <sys/socket.h>
#include <sys/time.h>
#include <unistd.h>
/* one attempt: connect, send the line, close */
static int send_once(const char *ip, int port, const char *msg)
{
    struct sockaddr_in a = {0};
    struct timeval tv = {1, 500000}; /* give up after 1.5 s */
    int s = socket(AF_INET, SOCK_STREAM, 0);
    if (s < 0) return -1;
    setsockopt(s, SOL_SOCKET, SO_SNDTIMEO, &tv, sizeof tv);
    a.sin_family = AF_INET;
    a.sin_port = htons(port);
    inet_pton(AF_INET, ip, &a.sin_addr);
    if (connect(s, (struct sockaddr *)&a, sizeof a) < 0) { close(s); return -1; }
    write(s, msg, strlen(msg));
    close(s);
    return 0;
}
/* Send one line. If the connection fails, try once more:
   a single lost packet must not lose the message. */
static int send_line(const char *ip, int port, const char *msg)
{
    int attempt;
    for (attempt = 0; attempt < 2; attempt++) {
        if (send_once(ip, port, msg) == 0) return 0;
        usleep(200000); /* wait 0.2 s, then try again */
    }
    return -1;
}
