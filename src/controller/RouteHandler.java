package controller;

import java.util.Arrays;

public class RouteHandler {

    public record Route(String page, String[] arguments) {}

    public Route getRoute(String route) {
        String page;
        String[] arguments = new String[] {};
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
        return new Route(page, arguments);
    }
}