package org.example.dto;

public class RouteSegmentDto {
    private String fromId;
    private String toId;
    private double distanceInMeters;
    private long timeInMs;

    public RouteSegmentDto() {
    }

    public RouteSegmentDto(String fromId, String toId, double distanceInMeters, long timeInMs) {
        this.fromId = fromId;
        this.toId = toId;
        this.distanceInMeters = distanceInMeters;
        this.timeInMs = timeInMs;
    }

    public String getFromId() {
        return fromId;
    }

    public void setFromId(String fromId) {
        this.fromId = fromId;
    }

    public String getToId() {
        return toId;
    }

    public void setToId(String toId) {
        this.toId = toId;
    }

    public double getDistanceInMeters() {
        return distanceInMeters;
    }

    public void setDistanceInMeters(double distanceInMeters) {
        this.distanceInMeters = distanceInMeters;
    }

    public long getTimeInMs() {
        return timeInMs;
    }

    public void setTimeInMs(long timeInMs) {
        this.timeInMs = timeInMs;
    }
}

