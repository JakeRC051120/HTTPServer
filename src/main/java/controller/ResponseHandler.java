package controller;

import model.Task;
import operator.Startup;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResponseHandler {

    byte[] emptyBody = "".getBytes(StandardCharsets.UTF_8);

    Socket socket;

    Validators validators = new Validators();

    private byte[] body = "".getBytes(StandardCharsets.UTF_8);
    private String code = "";
    private String contentType = "";

    public ResponseHandler(String responseRoute, Socket socket) {
        RouteHandler routeHandler = new RouteHandler();
        RouteHandler.Route route = routeHandler.getRoute(responseRoute);
        getResponse(route.page(), route.arguments());
        this.socket = socket;
    }

    public void sendResponse() {
        if (body.length == 0) {
            set404Response();
        }
        String headers = "HTTP/1.1 " + code + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        try {
            OutputStream out = socket.getOutputStream();
            out.write(headers.getBytes(StandardCharsets.UTF_8));
            out.write(body);
            out.flush();
        } catch (IOException e) {
            System.out.println("An error occurred: could not use socket's outstream");
        }
    }

    private void getResponse(String path, String[] arguments) {
        switch (path) {
            case ("/webapp/api/task/") -> {
                if (validators.validate(arguments, "/webapp/api/task/")) {
                    int id = Integer.parseInt(arguments[0].split("=")[1]);
                    setResponse(getJSONResponse(Startup.tasks.get(id), "/webapp/api/task.json"), "200 Ok", "application/JSON");
                }
                else {
                    body = emptyBody;
                }
            }
            case ("/webapp/api/list/") -> {
                setResponse(getJSONResponse(Startup.tasks, "/webapp/api/list.json"), "200 Ok", "application/JSON");
            }
            default -> {
                if (path.endsWith("/webapp/favicon.ico/")) {
                    try {
                        setResponse(resolveFile("resources/favicon.ico"), "200 Ok", "image/x-icon");
                    } catch (IOException e) {
                        setResponse("No Webpage Returned: there has been a catastrophic error.".getBytes(StandardCharsets.UTF_8), "404 Not Found", "text/html");
                    }
                }
                else {
                    body = emptyBody;
                }
            }
        }
    }

    private void setResponse(byte[] body, String code, String contentType) {
        this.body = body;
        this.code = code;
        this.contentType = contentType;
    }

    private byte[] resolveFile(String path) throws IOException {
        Path file = Path.of("src/res/", path);
        if (!Files.exists(file)) {
            return new byte[] {};
        }
        return Files.readAllBytes(file);
    }

    private void set404Response() {
        try {
            setResponse(resolveFile("webpages/notfound.html"), "404 Not Found", "text/html");
        } catch (IOException e) {
            setResponse("No Webpage Returned: there has been a catastrophic error.".getBytes(StandardCharsets.UTF_8), "404 Not Found", "text/html");
            System.out.println("/webpages/notfound.html could not be found");
        }
    }

    private String getTaskJsonResponse(String[] arguments) {
        if (validators.validate(arguments, "/webapp/api/task/")) {
            return "";
        }
        int id = Integer.parseInt(arguments[0].split("=")[1]);
        Task task = null;
        for (Task t : Startup.tasks) {
            if (t.getId() == id) {
                task = t;
            }
        }
        if (task == null) {
            return "";
        }
        String file;
        try {
            file = Files.readString(Path.of("src/res/api/task.json"));
        } catch(IOException e) {
            return "";
        }
        file = file.replace("\"{$id}\"", Integer.toString(task.getId()));
        file = file.replace("${name}", task.getName());
        file = file.replace("\"${completed}\"", Boolean.toString(task.isComplete()));

        return file;
    }

    private String getListJSONResponse(String[] arguments) {
        if (validators.validate(arguments, "/webapp/api/list/")) {
            return "";
        }
        String file;
        try {
            file = Files.readString(Path.of("src/res/api/list.json"));
        } catch(IOException e) {
            return "";
        }
        StringBuilder tasks = new StringBuilder();
        for (Task t : Startup.tasks) {
            tasks.append(getTaskJsonResponse(new String[]{"id=" + t.getId()})).append(",\r\n");
        }
        tasks.delete(tasks.length() - 3 , tasks.length());
        file = file.replace("\"{$tasks}\"", tasks.toString());
        return file;
    }

    private byte[] getJSONResponse(Object model, String filePath) {
        String file;
        try {
            file = Files.readString(Path.of("src/res" + filePath));
        } catch (IOException e) {
            return emptyBody;
        }
        //determine how many variables in the api template and model:
        String tempModel = model.toString();
        int collectionCount = charCount(tempModel, ']');
        String[] collections = new String[collectionCount];
        //now we need to find a way of getting all collections
        for (int i = 0; i < collectionCount; i++) {
            int startIndex = tempModel.indexOf("[");
            int endIndex = tempModel.indexOf("]");
            collections[i] = tempModel.substring(startIndex, endIndex + 1);
            tempModel = tempModel.replace(collections[i], "$collection" + i);
        }
        String[] modelAttributes = tempModel.split("[{]")[1].split("[}]")[0].split(",");
        int foundCollections = 0;
        for (int i = 0; i < modelAttributes.length; i++) {
            int index = modelAttributes[i].indexOf('=');
            if (index != -1) {
                String value = modelAttributes[i].substring(index + 1);
                if (value.matches("[$]collection\\d+")) {
                    value = collections[foundCollections];
                    foundCollections++;
                }
                modelAttributes[i] = value;
            }
        }
        int templateAttributeCount = charCount(file, '$');
        if (modelAttributes.length != templateAttributeCount) {
            return emptyBody;
        }
        String[] variables = new String[templateAttributeCount];
        String tempFile = file.substring(1, file.length() - 1);
        for (int i = 0; i < templateAttributeCount; i++) {
            int startIndex = tempFile.indexOf('{');
            int endIndex = tempFile.substring(startIndex).indexOf('}') + startIndex;
            String variable = tempFile.substring(startIndex - 2, endIndex + 2);
            tempFile = tempFile.replace(variable, "");
            variables[i] = variable;
        }
        for (int i = 0; i < templateAttributeCount; i++) {
            String replacer = modelAttributes[i].replace("'", "\"");
            file = file.replace(variables[i], replacer);
        }
        return file.getBytes(StandardCharsets.UTF_8);
    }

    private int charCount(String word, char letter) {
        int count = 0;
        for (char c : word.toCharArray()) {
            if (c == letter) {
                count++;
            }
        }
        return count;
    }
}