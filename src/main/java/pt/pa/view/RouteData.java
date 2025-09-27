package pt.pa.view;

public class RouteData {
    private double cost;
    private double distance;
    private double time;

    public RouteData(double cost, double distance, double time) {
        this.cost = cost;
        this.distance = distance;
        this.time = time;
    }

    public double getCost() {
        return cost;
    }

    public double getDistance() {
        return distance;
    }

    public double getTime() {
        return time;
    }
}

