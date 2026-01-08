package org.example.dto;

import java.util.List;

public class TspRequestDto {

    private List<LocationDto> locations;

    private String startLocationId;

    private String endLocationId;

    private boolean roundTrip = true;

    public TspRequestDto() {
    }

    public List<LocationDto> getLocations() {
        return locations;
    }

    public void setLocations(List<LocationDto> locations) {
        this.locations = locations;
    }

    public String getStartLocationId() {
        return startLocationId;
    }

    public void setStartLocationId(String startLocationId) {
        this.startLocationId = startLocationId;
    }

    public String getEndLocationId() {
        return endLocationId;
    }

    public void setEndLocationId(String endLocationId) {
        this.endLocationId = endLocationId;
    }

    public boolean isRoundTrip() {
        return roundTrip;
    }

    public void setRoundTrip(boolean roundTrip) {
        this.roundTrip = roundTrip;
    }
}


