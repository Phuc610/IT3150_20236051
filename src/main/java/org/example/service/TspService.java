package org.example.service;

import org.example.dto.LocationDto;
import org.example.dto.RouteSegmentDto;
import org.example.dto.TspRequestDto;
import org.example.dto.TspResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TspService {

    private final RoutingService routingService;

    @Value("${graphhopper.profile.name:car}")
    private String profileName;

    public TspService(RoutingService routingService) {
        this.routingService = routingService;
    }

    public TspResponseDto solve(TspRequestDto request) {
        List<LocationDto> locations = request.getLocations();
        if (locations == null || locations.size() < 2) {
            throw new IllegalArgumentException("Cần ít nhất 2 điểm để giải TSP");
        }

        Map<String, Integer> indexById = new HashMap<>();
        for (int i = 0; i < locations.size(); i++) {
            indexById.put(locations.get(i).getId(), i);
        }

        String startId = request.getStartLocationId() != null
                ? request.getStartLocationId()
                : locations.get(0).getId();

        Integer startIdx = indexById.get(startId);
        if (startIdx == null) {
            throw new IllegalArgumentException("Không tìm thấy điểm startId=" + startId);
        }

        String endId = request.isRoundTrip()
                ? startId
                : (request.getEndLocationId() != null ? request.getEndLocationId() : startId);
        Integer endIdx = indexById.get(endId);
        if (endIdx == null) {
            throw new IllegalArgumentException("Không tìm thấy điểm endId=" + endId);
        }

        DistanceMatrix matrix = buildDistanceMatrix(locations);

        List<Integer> order = nearestNeighborOrder(locations.size(), startIdx, endIdx, request.isRoundTrip(), matrix.distances);
        // Cải thiện tour với 2-opt dựa trên đường thực tế (matrix.distances)
        order = twoOpt(order, matrix.distances, request.isRoundTrip(), endIdx);

        long totalDistance = computeTotalDistance(order, matrix.distances, request.isRoundTrip());
        long totalTime = computeTotalTime(order, matrix.times, request.isRoundTrip());
        
        RouteGeometryResult geometryResult = buildRouteGeometries(order, locations);
        
        List<LocationDto> ordered = new ArrayList<>();
        for (Integer idx : order) {
            ordered.add(locations.get(idx));
        }

        return new TspResponseDto(ordered, totalDistance, totalTime, geometryResult.geometries, geometryResult.segments);
    }

    private DistanceMatrix buildDistanceMatrix(List<LocationDto> locations) {
        int n = locations.size();
        double[][] dist = new double[n][n];
        long[][] time = new long[n][n];

        for (int i = 0; i < n; i++) {
            dist[i][i] = 0;
            time[i][i] = 0;
        }

        for (int i = 0; i < n; i++) {
            LocationDto from = locations.get(i);
            for (int j = i + 1; j < n; j++) {
                LocationDto to = locations.get(j);
                RoutingService.RouteResult r = routingService.route(
                        from.getLat(), from.getLng(),
                        to.getLat(), to.getLng(),
                        profileName
                );
                dist[i][j] = r.getDistanceInMeters();
                dist[j][i] = r.getDistanceInMeters();
                time[i][j] = r.getTimeInMs();
                time[j][i] = r.getTimeInMs();
            }
        }
        return new DistanceMatrix(dist, time);
    }

    private List<Integer> nearestNeighborOrder(int n, int startIdx, int endIdx, boolean roundTrip, double[][] dist) {
        boolean[] visited = new boolean[n];
        List<Integer> order = new ArrayList<>();
        order.add(startIdx);
        visited[startIdx] = true;

        int current = startIdx;
        int remaining = n - 1;
        boolean hasFixedEnd = !roundTrip && endIdx != startIdx;

        while (remaining > 0) {
            if (hasFixedEnd && remaining == 1 && !visited[endIdx]) {
                order.add(endIdx);
                visited[endIdx] = true;
                break;
            }

            double bestDist = Double.MAX_VALUE;
            int next = -1;
            for (int cand = 0; cand < n; cand++) {
                if (visited[cand]) {
                    continue;
                }
                if (hasFixedEnd && cand == endIdx && remaining > 1) {
                    continue;
                }
                if (dist[current][cand] < bestDist) {
                    bestDist = dist[current][cand];
                    next = cand;
                }
            }

            if (next == -1) {
                next = endIdx;
            }

            order.add(next);
            visited[next] = true;
            current = next;
            remaining--;
        }

        if (roundTrip && order.get(order.size() - 1) != startIdx) {
            order.add(startIdx);
        }

        return order;
    }

    private List<Integer> twoOpt(List<Integer> order, double[][] dist, boolean roundTrip, int endIdx) {
        boolean hadClosingNode = roundTrip && order.size() > 1 && order.get(order.size() - 1).equals(order.get(0));
        List<Integer> best = new ArrayList<>(order);
        if (hadClosingNode) {
            best.remove(best.size() - 1);
        }

        double bestCost = routeCost(best, dist, roundTrip);
        boolean hasFixedEnd = !roundTrip && endIdx != best.get(0);

        boolean improved;
        do {
            improved = false;
            int lastIndex = best.size() - 1;
            int endLimit = hasFixedEnd ? lastIndex - 1 : lastIndex;

            for (int i = 1; i < endLimit - 1; i++) { // giữ điểm đầu cố định
                for (int k = i + 1; k < endLimit; k++) {
                    reverseSubList(best, i, k);
                    double newCost = routeCost(best, dist, roundTrip);
                    if (newCost + 1e-6 < bestCost) {
                        bestCost = newCost;
                        improved = true;
                    } else {
                        reverseSubList(best, i, k);
                    }
                }
            }
        } while (improved);

        if (hadClosingNode) {
            best.add(best.get(0));
        }

        return best;
    }

    private void reverseSubList(List<Integer> list, int i, int k) {
        while (i < k) {
            int tmp = list.get(i);
            list.set(i, list.get(k));
            list.set(k, tmp);
            i++;
            k--;
        }
    }

    private double routeCost(List<Integer> order, double[][] dist, boolean roundTrip) {
        double cost = 0;
        for (int i = 0; i < order.size() - 1; i++) {
            cost += dist[order.get(i)][order.get(i + 1)];
        }
        if (roundTrip && order.size() > 1 && !order.get(0).equals(order.get(order.size() - 1))) {
            cost += dist[order.get(order.size() - 1)][order.get(0)];
        }
        return cost;
    }

    private long computeTotalDistance(List<Integer> order, double[][] dist, boolean roundTrip) {
        long total = 0;
        for (int i = 0; i < order.size() - 1; i++) {
            total += (long) dist[order.get(i)][order.get(i + 1)];
        }
        if (roundTrip && order.size() > 1 && !order.get(0).equals(order.get(order.size() - 1))) {
            total += (long) dist[order.get(order.size() - 1)][order.get(0)];
        }
        return total;
    }

    private long computeTotalTime(List<Integer> order, long[][] time, boolean roundTrip) {
        long total = 0;
        for (int i = 0; i < order.size() - 1; i++) {
            total += time[order.get(i)][order.get(i + 1)];
        }
        if (roundTrip && order.size() > 1 && !order.get(0).equals(order.get(order.size() - 1))) {
            total += time[order.get(order.size() - 1)][order.get(0)];
        }
        return total;
    }

    private record DistanceMatrix(double[][] distances, long[][] times) {
    }

    private RouteGeometryResult buildRouteGeometries(List<Integer> order, List<LocationDto> locations) {
        List<List<double[]>> geoms = new ArrayList<>();
        List<RouteSegmentDto> segments = new ArrayList<>();
        
        for (int i = 0; i < order.size() - 1; i++) {
            LocationDto from = locations.get(order.get(i));
            LocationDto to = locations.get(order.get(i + 1));
            RoutingService.RouteResult r = routingService.route(
                    from.getLat(), from.getLng(),
                    to.getLat(), to.getLng(),
                    profileName,
                    true
            );
            if (r.getPoints() != null) {
                geoms.add(toLatLngList(r.getPoints()));
            }
            segments.add(new RouteSegmentDto(from.getId(), to.getId(), r.getDistanceInMeters(), r.getTimeInMs()));
        }
        return new RouteGeometryResult(geoms, segments);
    }

    private List<double[]> toLatLngList(com.graphhopper.util.PointList points) {
        List<double[]> list = new ArrayList<>(points.size());
        for (int i = 0; i < points.size(); i++) {
            list.add(new double[]{points.getLat(i), points.getLon(i)});
        }
        return list;
    }
    
    private record RouteGeometryResult(List<List<double[]>> geometries, List<RouteSegmentDto> segments) {
    }
}


