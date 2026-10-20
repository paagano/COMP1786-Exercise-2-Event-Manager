
package com.example.eventmanager;

/**
 * Represents an event entered by the user.
 * For Exercise 2, I keep these objects in memory.
 * For Exercise 3 I will add persistent database storage.
 */
public class Event {

    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;

    public Event(
            String name,
            String date,
            String location,
            String organiser,
            String type
    ) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }
}
