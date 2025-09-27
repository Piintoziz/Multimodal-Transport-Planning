package pt.pa.model;

import com.opencsv.bean.CsvBindByName;

public class Route {
    @CsvBindByName(column = "stop_Code_Start")
    private String stopCodeStart;
    @CsvBindByName(column = "stop_Code_End")
    private String stopCodeEnd;
    @CsvBindByName(column = "distance_Train")
    private Double distanceTrain;
    @CsvBindByName(column = "distance_bus")
    private Double distanceBus;
    @CsvBindByName(column = "distance_boat")
    private Double distanceBoat;
    @CsvBindByName(column = "distance_Walk")
    private Double distanceWalk;
    @CsvBindByName(column = "distance_bicycle")
    private Double distanceBicycle;
    @CsvBindByName(column = "duration_Train")
    private Double durationTrain;
    @CsvBindByName(column = "duration_bus")
    private Double durationBus;
    @CsvBindByName(column = "duration_boat")
    private Double durationBoat;
    @CsvBindByName(column = "duration_walk")
    private Double durationWalk;
    @CsvBindByName(column = "duration_bicycle")
    private Double durationBicycle;
    @CsvBindByName(column = "cost_train")
    private Double costTrain;
    @CsvBindByName(column = "cost_bus")
    private Double costBus;
    @CsvBindByName(column = "cost_boat")
    private Double costBoat;
    @CsvBindByName(column = "cost_walk")
    private Double costWalk;
    @CsvBindByName(column = "cost_bicycle")
    private Double costBicycle;

    public Route(String stopCodeStart, String stopCodeEnd,
                 Double distanceTrain, Double distanceBus, Double distanceBoat, Double distanceWalk, Double distanceBicycle,
                 Double durationTrain, Double durationBus, Double durationBoat, Double durationWalk, Double durationBicycle,
                 Double costTrain, Double costBus, Double costBoat, Double costWalk, Double costBicycle) {
        this.stopCodeStart = stopCodeStart;
        this.stopCodeEnd = stopCodeEnd;
        this.distanceTrain = distanceTrain;
        this.distanceBus = distanceBus;
        this.distanceBoat = distanceBoat;
        this.distanceWalk = distanceWalk;
        this.distanceBicycle = distanceBicycle;
        this.durationTrain = durationTrain;
        this.durationBus = durationBus;
        this.durationBoat = durationBoat;
        this.durationWalk = durationWalk;
        this.durationBicycle = durationBicycle;
        this.costTrain = costTrain;
        this.costBus = costBus;
        this.costBoat = costBoat;
        this.costWalk = costWalk;
        this.costBicycle = costBicycle;
    }

    // Getters & Setters
    public String getStopCodeStart() {
        return stopCodeStart;
    }

    public String getStopCodeEnd() {
        return stopCodeEnd;
    }

    public Double getDistanceTrain() {
        return distanceTrain;
    }

    public Double getDistanceBus() {
        return distanceBus;
    }

    public Double getDistanceBoat() {
        return distanceBoat;
    }

    public Double getDistanceWalk() {
        return distanceWalk;
    }

    public Double getDistanceBicycle() {
        return distanceBicycle;
    }

    public Double getDurationTrain() {
        return durationTrain;
    }

    public Double getDurationBus() {
        return durationBus;
    }

    public Double getDurationBoat() {
        return durationBoat;
    }

    public Double getDurationWalk() {
        return durationWalk;
    }

    public Double getDurationBicycle() {
        return durationBicycle;
    }

    public Double getCostTrain() {
        return costTrain;
    }

    public Double getCostBus() {
        return costBus;
    }

    public Double getCostBoat() {
        return costBoat;
    }

    public Double getCostWalk() {
        return costWalk;
    }

    public Double getCostBicycle() {
        return costBicycle;
    }

    public void setStopCodeStart(String stopCodeStart) {
        this.stopCodeStart = stopCodeStart;
    }

    public void setStopCodeEnd(String stopCodeEnd) {
        this.stopCodeEnd = stopCodeEnd;
    }

    public void setDistanceTrain(Double distanceTrain) {
        this.distanceTrain = distanceTrain;
    }

    public void setDistanceBus(Double distanceBus) {
        this.distanceBus = distanceBus;
    }

    public void setDistanceBoat(Double distanceBoat) {
        this.distanceBoat = distanceBoat;
    }

    public void setDistanceWalk(Double distanceWalk) {
        this.distanceWalk = distanceWalk;
    }

    public void setDistanceBicycle(Double distanceBicycle) {
        this.distanceBicycle = distanceBicycle;
    }

    public void setDurationTrain(Double durationTrain) {
        this.durationTrain = durationTrain;
    }

    public void setDurationBus(Double durationBus) {
        this.durationBus = durationBus;
    }

    public void setDurationBoat(Double durationBoat) {
        this.durationBoat = durationBoat;
    }

    public void setDurationWalk(Double durationWalk) {
        this.durationWalk = durationWalk;
    }

    public void setDurationBicycle(Double durationBicycle) {
        this.durationBicycle = durationBicycle;
    }

    public void setCostTrain(Double costTrain) {
        this.costTrain = costTrain;
    }

    public void setCostBus(Double costBus) {
        this.costBus = costBus;
    }

    public void setCostBoat(Double costBoat) {
        this.costBoat = costBoat;
    }

    public void setCostWalk(Double costWalk) {
        this.costWalk = costWalk;
    }

    public void setCostBicycle(Double costBicycle) {
        this.costBicycle = costBicycle;
    }



    //@Override
    //public String toString() {
        //return "Route from " + stopCodeStart.getName() + " to " + stopCodeEnd.getName() +
        //        " | Distances [Train: " + distanceTrain + " km, Bus: " + distanceBus + " km, Boat: " + distanceBoat + " km, Walk: " + distanceWalk + " km, Bicycle: " + distanceBicycle + " km]" +
        //        " | Durations [Train: " + durationTrain + " min, Bus: " + durationBus + " min, Boat: " + durationBoat + " min, Walk: " + durationWalk + " min, Bicycle: " + durationBicycle + " min]" +
        //        " | Costs [Train: " + costTrain + " €, Bus: " + costBus + " €, Boat: " + costBoat + " €, Walk: " + costWalk + " €, Bicycle: " + costBicycle + " €]";
    //}


}
