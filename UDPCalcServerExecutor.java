package socketsU;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

// Version 3: concurrent UDP server with Executor
public class UDPCalcServerExecutor {
  public static void main(String[] args) throws IOException {
    if (args.length > 1) {
      throw new IllegalArgumentException("Parameter: [<Port>]");
    }
    int servPort = (args.length == 1) ? Integer.parseInt(args[0]) : 4000;

    try (DatagramSocket socket = new DatagramSocket(servPort)) {
      Logger logger = Logger.getLogger("practical");
      logger.info("Executor UDP server started on port " + servPort);
      Executor service = Executors.newCachedThreadPool(); // variable-size thread pool
      while (true) {
        DatagramPacket packet = new DatagramPacket(
            new byte[UDPCalcProtocol.MAX], UDPCalcProtocol.MAX);
        socket.receive(packet); // Wait for a client request
        service.execute(new UDPCalcProtocol(socket, packet, logger));
      }
    } catch (IOException ex) {
      System.out.println("Server exception: " + ex.getMessage());
      ex.printStackTrace();
    }
  }
}
