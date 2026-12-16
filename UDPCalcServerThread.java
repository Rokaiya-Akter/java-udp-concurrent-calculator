package socketsU;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.logging.Logger;

// Version 1: thread-per-client concurrent UDP server
public class UDPCalcServerThread {
  public static void main(String[] args) throws IOException {
    if (args.length > 1) { // Test for correct # of args
      throw new IllegalArgumentException("Parameter: [<Port>]");
    }
    int servPort = (args.length == 1) ? Integer.parseInt(args[0]) : 4000;

    try (DatagramSocket socket = new DatagramSocket(servPort)) {
      Logger logger = Logger.getLogger("practical");
      logger.info("Thread-per-client UDP server started on port " + servPort);
      // Run forever, receiving and spawning a thread for each client request
      while (true) {
        // A new packet (with its own buffer) for every request, because
        // the thread keeps using it after the main thread goes on
        DatagramPacket packet = new DatagramPacket(
            new byte[UDPCalcProtocol.MAX], UDPCalcProtocol.MAX);
        socket.receive(packet);
        // Spawn thread to handle the new request
        Thread thread = new Thread(new UDPCalcProtocol(socket, packet, logger));
        thread.start();
        logger.info("Created and started Thread " + thread.getName());
      }
    } catch (IOException ex) {
      System.out.println("Server exception: " + ex.getMessage());
      ex.printStackTrace();
    }
  }
}
