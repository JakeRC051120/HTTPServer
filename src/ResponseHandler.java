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

    private static String[] arguments;

    private String page;

    private static final Map<String, String> TYPE = Map.of(
        "/task/",   "application/json",
        "/list/",    "application/json",
        "/favicon.ico/", "image/x-icon"
    );

    public ResponseHandler(Socket socket, String route) {
        if (route.contains("?")) {
            arguments = route.split("[?]|&");
            page = arguments[0];
            arguments = Arrays.copyOfRange(arguments, 1, arguments.length);
        }
        else {
            page = route;
        }
        if (!page.endsWith("/")) {
            page += "/";
        }
        this.socket = socket;
    }

    public void getResponse() throws IOException {
        //System.out.println(Arrays.toString(arguments));
        byte[] body = getBody(page);
        if (body.length == 0) {
            set404Response();
        }
        else {
            response.setBody(body);
            response.setCode("200 OK");
            response.setContentType(TYPE.get(page));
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
        switch (path) {
            case ("/task/") -> {
                return getTaskJsonResponse(arguments).getBytes(StandardCharsets.UTF_8);
            }
            case ("/list/") -> {
                return getListJSONResponse(arguments).getBytes(StandardCharsets.UTF_8);
            }
            case("/favicon.ico/") -> {
                return resolveFile("favicon.ico");
            }
            default -> {
                return Files.readAllBytes(Path.of("src/res/notfound.html"));
            }
        }
    }

    private byte[] resolveFile(String path) throws IOException {
        Path file = Path.of("src/res/", path);
        if (!Files.exists(file)) {
            return new byte[] {};
        }
        return Files.readAllBytes(file);
    }

    private void set404Response() throws IOException {
        response.setBody(getBody("notfound.html"));
        response.setCode("404 Not Found");
        response.setContentType("text/html");
    }

    private String getTaskJsonResponse(String[] arguments) {
        if (arguments.length > 1) {
            return "";
        }
        String[] argument = arguments[0].split("=");
        if (!Objects.equals(argument[0], "id")) {
            return "";
        }
        int id;
        try {
            id = Integer.parseInt(argument[1]);
        } catch (NumberFormatException e) {
            return "";
        }
        Task task = null;
        for (Task t : SimpleHTTPServer.tasks) {
            if (t.getId() == id) {
                task = t;
            }
        }
        if (task == null) {
            return "";
        }
        return "{\r\n" +
                "\"id\": " + task.getId() + ",\r\n" +
                "\"name\": \"" + task.getName() + "\",\r\n" +
                "\"completed\": " + task.isComplete() + "\r\n" +
                "}";
    }

    private String getListJSONResponse(String[] arguments) {
        if (arguments != null) {
            return "";
        }
        StringBuilder response = new StringBuilder();
        response.append("{\r\n\"Tasks\": [\r\n");
        for (Task t : SimpleHTTPServer.tasks) {
            response.append(getTaskJsonResponse(new String[]{"id=" + t.getId()})).append(",\r\n");
        }
        response = response.delete(response.length() - 3 ,response.length() - 1);
        response.append("]\r\n}");
        return response.toString();
    }
}
