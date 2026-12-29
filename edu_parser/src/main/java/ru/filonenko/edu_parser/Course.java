package ru.filonenko.edu_parser;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String title;
    private String link;
    private List<String> directions = new ArrayList<>();
    private String rating;
    private String reviews;
    private String address;
    private String workTime;
    private String lon;
    private String lat;

    public String getLon() { return lon; }
    public void setLon(String lon) { this.lon = lon; }

    public String getLat() { return lat; }
    public void setLat(String lat) { this.lat = lat; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public List<String> getDirections() { return directions; }
    public void setDirections(List<String> directions) { this.directions = directions; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getReviews() { return reviews; }
    public void setReviews(String reviews) { this.reviews = reviews; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getWorkTime() { return workTime; }
    public void setWorkTime(String workTime) { this.workTime = workTime; }
}