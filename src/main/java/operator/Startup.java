package operator;

import model.Task;

import java.util.ArrayList;

public class Startup {
    public static ArrayList<Task> tasks = new ArrayList<>();

    public void start() {
        Task task1 = new Task();
        task1.setId(0);
        task1.setName("HttpServer");
        task1.setComplete(false);
        task1.setPeople(new String[] {"Jake", "Placeholder"});
        tasks.add(task1);
        Task task2 = new Task();
        task2.setId(1);
        task2.setName("Update CV");
        task2.setComplete(false);
        task2.setPeople(new String[] {"Jake", "Placeholder"});
        tasks.add(task2);
    }
}
