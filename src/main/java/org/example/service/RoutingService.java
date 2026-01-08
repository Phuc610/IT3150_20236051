package org.example.service;

import com.graphhopper.GHRequest;
import com.graphhopper.GHResponse;
import com.graphhopper.GraphHopper;
import com.graphhopper.ResponsePath;
import org.springframework.stereotype.Service;

@Service
public class RoutingService {

    private final GraphHopper graphHopper;

    public RoutingService(GraphHopper graphHopper) {
        this.graphHopper = graphHopper;
    }

    public RouteResult route(double fromLat, double fromLng, double toLat, double toLng, String profileName) {
        return route(fromLat, fromLng, toLat, toLng, profileName, false);
    }

    public RouteResult route(double fromLat, double fromLng, double toLat, double toLng, String profileName, boolean withPoints) {
        GHRequest request = new GHRequest(fromLat, fromLng, toLat, toLng)
                .setProfile(profileName);

        GHResponse response = graphHopper.route(request);
        if (response.hasErrors()) {
            throw new IllegalStateException("Routing error: " + response.getErrors());
        }

        ResponsePath best = response.getBest();
        return new RouteResult(best.getDistance(), best.getTime(), withPoints ? best.getPoints() : null);
    }

    public static class RouteResult {
        private final double distanceInMeters;
        private final long timeInMs;
        private final com.graphhopper.util.PointList points;

        public RouteResult(double distanceInMeters, long timeInMs, com.graphhopper.util.PointList points) {
            this.distanceInMeters = distanceInMeters;
            this.timeInMs = timeInMs;
            this.points = points;
        }

        public double getDistanceInMeters() {
            return distanceInMeters;
        }

        public long getTimeInMs() {
            return timeInMs;
        }

        public com.graphhopper.util.PointList getPoints() {
            return points;
        }
    }
}


