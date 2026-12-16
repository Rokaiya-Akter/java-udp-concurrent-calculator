package socketsU;
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPCalcClient {
  private static final int MAX = 1024; // Maximum size of a datagram

  public static void main(String[] args) throws IOException {
    if ((args.length < 1) || (args.length > 2)) {
      throw new IllegalArgumentException("Parameters: <Server> [<Port>]");
    }

    InetAddress serverAddress = InetAddress.getByName(args[0]);
    int servPort = (args.length == 2) ? Integer.parseInt(args[1]) : 4000;

    Scanner keyboard = new Scanner(System.in);

    try (DatagramSocket socket = new DatagramSocket(0)) {
      socket.setSoTimeout(10000);

      // 1. Read X and Y and send them to the server as text "X Y"
      System.out.print("Enter X: ");
      int x = Integer.parseInt(keyboard.nextLine().trim());
      System.out.print("Enter Y: ");
      int y = Integer.parseInt(keyboard.nextLine().trim());
      send(socket, x + " " + y, serverAddress, servPort);

      // 2. Receive and show the menu
      System.out.println(receive(socket));

      // 3. Read the choice and send it to the server
      System.out.print("Your choice: ");
      String choice = keyboard.nextLine().trim();
      send(socket, choice, serverAddress, servPort);

      // 4. Receive and show the result
      System.out.println(receive(socket));
    } catch (NumberFormatException ex) {
      System.out.println("X and Y must be int numbers!");
    } catch (IOException ex) {
      ex.printStackTrace();
    }
    keyboard.close();
  }

  private static void send(DatagramSocket socket, String message,
      InetAddress address, int port) throws IOException {
    byte[] bytesToSend = message.getBytes();
    DatagramPacket sendPacket = new DatagramPacket(bytesToSend,
        bytesToSend.length, address, port);
    socket.send(sendPacket);
  }

  private static String receive(DatagramSocket socket) throws IOException {
    DatagramPacket receivePacket = new DatagramPacket(new byte[MAX], MAX);
    socket.receive(receivePacket);
    return new String(receivePacket.getData(), 0, receivePacket.getLength());
  }
}
