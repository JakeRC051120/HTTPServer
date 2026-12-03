import controller.RequestHandler;
import controller.ResponseHandler;
import operator.Startup;

import java.net.ServerSocket;
import java.net.Socket;

public class SimpleHTTPServer {

    public static void main(String[] args) throws Exception {
        Startup startup = new Startup();
        startup.start();
        final ServerSocket server = new ServerSocket(8080);
        System.out.println("Listening for connection on port 8080...");

        while (true) {
            try (Socket socket = server.accept()) {
                RequestHandler requestHandler = new RequestHandler(socket);
                ResponseHandler responseHandler = new ResponseHandler(requestHandler.getRoute(), socket);
                responseHandler.sendResponse();
            } catch (Exception e) {
                System.out.println("Request Failed: " + e);
            }
        }
    }
}