import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

public class ResponseHandler {

    private final Socket socket;

    private final Response response = new Response();

    public ResponseHandler(Socket socket) {
        this.socket = socket;
    }

    private record Resource(String file, String contentType) { }

    private static final Map<String, Resource> ROUTES = Map.of(
        "/task",   new Resource("task",           "application/json"),
        "/list",    new Resource("list",            "application/json"),
        "/favicon.ico", new Resource("favicon.ico", "image/x-icon")
    );

    public void getResponse(String route) throws IOException {
        String page = "";
        String[] arguments = new String[] {};
        if (route.contains("?")) {
            arguments = route.split("[?]|&");
            page = arguments[0];
            arguments = Arrays.copyOfRange(arguments, 1, arguments.length);
        }
        else {
            page = route;
        }
        System.out.println(Arrays.toString(arguments));
        Resource resource = ROUTES.get(page);
        if (resource == null) {
            set404Response();
        }
        else if (Objects.equals(resource.contentType, "application/json")) {
            if (arguments.length == 0) {
                set404Response();
                page = "";
            }
            switch (page) {
                case ("/task") -> setTaskJsonResponse(arguments);
                //case ("/list") ->
                default -> set404Response();
            }
        }
        else {
            response.setBody(getBody(resource.file));
            response.setCode("200 OK");
            response.setContentType(resource.contentType);
        }
        send(response);
    }

    private void send(Response response) throws IOException {
        OutputStream out = socket.getOutputStream();
        String headers = "HTTP/1.1 " + response.getCode() + "\r\n"
                + "Content-Type: " + response.getContentType() + "\r\n"
                + "Content-Length: " + response.getBody().length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(response.getBody());
        out.flush();
    }

    private byte[] getBody(String path) throws IOException {
        Path file = Path.of("src/res/", path);
        if (!Files.exists(file)) {
            throw new IOException("File Not Found");
        }
        return Files.readAllBytes(file);
    }

    private void set404Response() throws IOException {
        response.setBody(getBody("notfound.html"));
        response.setCode("404 Not Found");
        response.setContentType("text/html");
    }

    private void setTaskJsonResponse(String[] arguments) throws IOException {
        if (arguments.length > 1) {
            set404Response();
            return;
        }
        String[] argument = arguments[0].split("=");
        if (!Objects.equals(argument[0], "id")) {
            set404Response();
            return;
        }
        int id;
        try {
            id = Integer.parseInt(argument[1]);
        } catch (NumberFormatException e) {
            set404Response();
            return;
        }
        Task task = null;
        for (Task t : SimpleHTTPServer.tasks) {
            if (t.getId() == id) {
                task = t;
            }
        }
        if (task == null) {
            set404Response();
            return;
        }
        String JSON = "{\r\n" +
                "\"id\": " + task.getId() + ",\r\n" +
                "\"name\": \"" + task.getName() + "\",\r\n" +
                "\"completed\": " + task.isComplete() + "\r\n" +
                "}";
        response.setBody(JSON.getBytes(StandardCharsets.UTF_8));
        response.setCode("201 Created");
        response.setContentType("application/json");
    }
}
