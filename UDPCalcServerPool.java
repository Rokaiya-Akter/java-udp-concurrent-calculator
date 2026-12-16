package socketsU;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.logging.Level;
import java.util.logging.Logger;

// Version 2: thread pool concurrent UDP server
public class UDPCalcServerPool {
  public static void main(String[] args) throws IOException {
    if (args.length > 2) {
      throw new IllegalArgumentException("Parameter(s): [<Port>] [<Threads>]");
    }
    int servPort = (args.length >= 1) ? Integer.parseInt(args[0]) : 4000;
    int threadPoolSize = (args.length == 2) ? Integer.parseInt(args[1]) : 3;

    final DatagramSocket socket = new DatagramSocket(servPort);
    final Logger logger = Logger.getLogger("practical");
    logger.info("Thread pool UDP server started on port " + servPort);

    // Spawn a fixed number of threads to service clients
    for (int i = 0; i < threadPoolSize; i++) {
      Thread thread = new Thread() {
        public void run() {
          while (true) {
            try {
              // All threads wait on the same socket; each datagram is
              // delivered to only one of them
              DatagramPacket packet = new DatagramPacket(
                  new byte[UDPCalcProtocol.MAX], UDPCalcProtocol.MAX);
              socket.receive(packet); // Wait for a client request
              UDPCalcProtocol.handleCalcClient(socket, packet, logger); // Handle it
            } catch (IOException ex) {
              logger.log(Level.WARNING, "Client receive failed", ex);
            }
          }
        }
      };
      thread.start();
      logger.info("Created and started Thread = " + thread.getName());
    }
  }
}
