import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class SimpleHTTPServer {
    public static ArrayList<Task> tasks = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        Task task1 = new Task();
        task1.setId(0);
        task1.setName("HttpServer");
        task1.setComplete(false);
        tasks.add(task1);
        Task task2 = new Task();
        task2.setId(1);
        task2.setName("Update CV");
        task2.setComplete(false);
        tasks.add(task2);
        final ServerSocket server = new ServerSocket(8080);
        System.out.println("Listening for connection on port 8080...");

        while (true) {
            try (Socket socket = server.accept()) {
                RequestHandler requestHandler = new RequestHandler(socket);
                String responseRoute = requestHandler.getRoute();
                ResponseHandler responseHandler = new ResponseHandler(socket, responseRoute);
                System.out.println(responseRoute);
                responseHandler.getResponse();
            } catch (Exception e) {
                System.out.println("Request Failed: " + e);
            }
        }
    }
}
