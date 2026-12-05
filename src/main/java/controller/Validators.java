package controller;

import java.util.Objects;

public class Validators {

    public boolean validate(String[] arguments, String filePath) {
        switch (filePath) {
            case ("/api/task/") -> {
                return validateTasks(arguments);
            }
            case ("/api/list/") -> {
                return validateLists(arguments);
            }
            default -> {
                return true;
            }
        }
    }

    private boolean validateTasks(String[] arguments) {
        if (arguments.length != 1) {
            return false;
        }
        if (arguments[0].indexOf("=") != arguments[0].lastIndexOf("=")) {
            return false;
        }
        String[] argument = arguments[0].split("=");
        if (!Objects.equals(argument[0], "id")) {
            return false;
        }
        if (argument.length != 2) {
            return false;
        }
        try {
            Integer.parseInt(argument[1]);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private boolean validateLists(String[] arguments) {
        return arguments.length == 0;
    }
}