package org.example.dto;

import java.util.List;

public class TspResponseDto {

    private List<LocationDto> orderedLocations;

    private long totalDistanceInMeters;

    private long totalTimeInMs;

    private List<List<double[]>> routeGeometries;

    private List<RouteSegmentDto> routeSegments;

    public TspResponseDto() {
    }

    public TspResponseDto(List<LocationDto> orderedLocations, long totalDistanceInMeters, long totalTimeInMs, 
                         List<List<double[]>> routeGeometries, List<RouteSegmentDto> routeSegments) {
        this.orderedLocations = orderedLocations;
        this.totalDistanceInMeters = totalDistanceInMeters;
        this.totalTimeInMs = totalTimeInMs;
        this.routeGeometries = routeGeometries;
        this.routeSegments = routeSegments;
    }

    public List<LocationDto> getOrderedLocations() {
        return orderedLocations;
    }

    public void setOrderedLocations(List<LocationDto> orderedLocations) {
        this.orderedLocations = orderedLocations;
    }

    public long getTotalDistanceInMeters() {
        return totalDistanceInMeters;
    }

    public void setTotalDistanceInMeters(long totalDistanceInMeters) {
        this.totalDistanceInMeters = totalDistanceInMeters;
    }

    public long getTotalTimeInMs() {
        return totalTimeInMs;
    }

    public void setTotalTimeInMs(long totalTimeInMs) {
        this.totalTimeInMs = totalTimeInMs;
    }

    public List<List<double[]>> getRouteGeometries() {
        return routeGeometries;
    }

    public void setRouteGeometries(List<List<double[]>> routeGeometries) {
        this.routeGeometries = routeGeometries;
    }

    public List<RouteSegmentDto> getRouteSegments() {
        return routeSegments;
    }

    public void setRouteSegments(List<RouteSegmentDto> routeSegments) {
        this.routeSegments = routeSegments;
    }
}


