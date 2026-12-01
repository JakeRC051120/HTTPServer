import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.ArrayList;

public class RequestHandler {

    private final Socket socket;

    public RequestHandler(Socket socket) {
        this.socket = socket;
    }

    public String getRoute() throws IOException {
        InputStreamReader isr = new InputStreamReader(socket.getInputStream());
        BufferedReader reader = new BufferedReader(isr);
        ArrayList<String> request = new ArrayList<>();
        String line = reader.readLine();
        while (!line.isEmpty()) {
            request.add(line);
            line = reader.readLine();
        }
        if (request.isEmpty()) {
            return "";
        }
        String[] requestLine = request.getFirst().split(" ");
        String path = requestLine[1];
        if (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }
}
