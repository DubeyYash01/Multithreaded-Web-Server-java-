// package MultiThreaded;

// import java.io.PrintWriter;
// import java.net.ServerSocket;
// import java.net.Socket;
// import java.util.function.Consumer;

// public class Server {

//     public Consumer<Socket> getConsumer() {
//         return (clienSocket) -> {
//             try {
//                 PrintWriter toClient = new PrintWriter(clienSocket.getOutputStream());
//                 toClient.println("Hello from the server!");
//                 toClient.close();
//                 clienSocket.close();
//             } catch (Exception e) {
//                 e.printStackTrace();
//             }
//             ;
//         };
//     }

//     public static void main(String[] args) {
//         int port = 8010;
//         Server server = new Server();
//         try {
//             ServerSocket serverSocket = new ServerSocket(port);
//             // serverSocket.setSoTimeout(10000);
//             System.out.println("Server is listening on port " + port);
//             while (true) {
//                 Socket acceptedSocket = serverSocket.accept();
//                 Thread thread = new Thread(() -> server.getConsumer().accept(acceptedSocket));
//                 thread.start();
//             }
//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }

package MultiThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class Server {

    public Consumer<Socket> getConsumer() {
        return (clientSocket) -> {
            try (
                    PrintWriter toClient = new PrintWriter(clientSocket.getOutputStream(), true);
                    BufferedReader fromClient = new BufferedReader(
                            new InputStreamReader(clientSocket.getInputStream()));) {
                // The server should read from the client first.
                // This will keep the connection open until the client sends a message.
                String clientMessage = fromClient.readLine();
                System.out.println("Received from client: " + clientMessage);

                // Now send the response.
                toClient.println("Hello from the server!");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (clientSocket != null) {
                        clientSocket.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public static void main(String[] args) {
        int port = 8010;
        Server server = new Server();
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server is listening on port " + port);
            while (true) {
                Socket acceptedSocket = serverSocket.accept();
                Thread thread = new Thread(() -> server.getConsumer().accept(acceptedSocket));
                thread.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
