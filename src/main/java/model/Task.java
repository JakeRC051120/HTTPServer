package model;

import java.util.Arrays;

public class Task {
    private int id;
    private String name;
    private boolean complete;
    private String[] people;
    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean completed) {
        this.complete = completed;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String[] getPeople() { return people; }

    public void setPeople(String[] people) { this.people = people; }

    @Override
    public String toString() {
        StringBuilder people = new StringBuilder("[");
        for (String s : this.people) {
            people.append("'").append(s).append("',");
        }
        people.deleteCharAt(people.length() - 1);
        people.append("]");
        return "{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", complete=" + complete +
                ", people=" + people +
                '}';
    }

}
