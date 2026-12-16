package socketsU;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * The calculator protocol from Assignment 6, written so that it can be used
 * by all three concurrent servers (thread-per-client, thread pool, executor).
 *
 * UDP has no connections, and the client sends BOTH of its datagrams
 * (the operands and then the choice) to the same server port. So the server
 * remembers the operands of every client that is still choosing an operation
 * in a table, where the key is the client's address and port.
 * One datagram = one job for a thread:
 *   - client is not in the table -> datagram holds X and Y -> send the menu
 *   - client is in the table     -> datagram holds the choice -> send the result
 * While one client is thinking about the choice, no thread is blocked, so the
 * other clients are served at the same time.
 */
public class UDPCalcProtocol implements Runnable {
  public static final int MAX = 1024; // Maximum size of a datagram
  private static final String MENU = "Choose an operation\n"
      + "1. Addition (+)\n"
      + "2. Subtraction (-)\n"
      + "3. Multiplication (*)\n"
      + "4. Division (/)";

  // Operands {X, Y} of the clients that got the menu and still have to send the choice.
  // Shared by all threads, so it must be a thread-safe map.
  private static final Map<SocketAddress, int[]> operands = new ConcurrentHashMap<>();

  private DatagramSocket socket; // Server socket (shared by all threads)
  private DatagramPacket packet; // Datagram received from the client
  private Logger logger;

  public UDPCalcProtocol(DatagramSocket sock, DatagramPacket pack, Logger log) {
    socket = sock;
    packet = pack;
    logger = log;
  }

  public static void handleCalcClient(DatagramSocket socket, DatagramPacket packet, Logger logger) {
    try {
      SocketAddress client = packet.getSocketAddress();
      String text = new String(packet.getData(), 0, packet.getLength()).trim();
      String thread = Thread.currentThread().getName();

      // Was the menu already sent to this client? (remove - the dialog ends with the choice)
      int[] xy = operands.remove(client);

      if (xy == null) {
        // 1. First datagram of the client: the two operands X and Y (text "X Y")
        int x, y;
        try {
          String[] parts = text.split("\\s+");
          x = Integer.parseInt(parts[0]);
          y = Integer.parseInt(parts[1]);
        } catch (RuntimeException e) { // not two int numbers
          send(socket, "Wrong operands!", packet);
          logger.info(thread + ": Client " + client + ", wrong operands: " + text);
          return;
        }
        // 2. Remember the operands and send the menu to the client
        operands.put(client, new int[] { x, y });
        send(socket, MENU, packet);
        logger.info(thread + ": Client " + client + ", operands X = " + x + ", Y = " + y);
      } else {
        // 3. Second datagram of the client: the choice (1, 2, 3, 4 or +, -, *, /)
        int x = xy[0], y = xy[1];
        // 4. Calculate and send the result
        String result;
        switch (text) {
          case "1": case "+":
            result = "RESULT = " + (x + y);
            break;
          case "2": case "-":
            result = "RESULT = " + (x - y);
            break;
          case "3": case "*":
            result = "RESULT = " + (x * y);
            break;
          case "4": case "/":
            if (y == 0) {
              result = "Division by zero!";
            } else {
              result = "RESULT = " + (x / y);
            }
            break;
          default:
            result = "Wrong choice!";
        }
        send(socket, result, packet);
        logger.info(thread + ": Client " + client + ", choice " + text + ", sent: " + result);
      }
    } catch (IOException ex) {
      logger.log(Level.WARNING, "Exception in calc protocol", ex);
    }
  }

  // Sends a text message back to the sender of the given packet
  private static void send(DatagramSocket socket, String message, DatagramPacket from)
      throws IOException {
    byte[] data = message.getBytes();
    DatagramPacket response = new DatagramPacket(data, data.length,
        from.getAddress(), from.getPort());
    socket.send(response);
  }

  public void run() {
    handleCalcClient(socket, packet, logger);
  }
}
