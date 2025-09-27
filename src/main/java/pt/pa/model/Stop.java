package pt.pa.model;
import com.brunomnsilva.smartgraph.graphview.SmartLabelSource;
import com.opencsv.bean.CsvBindByName;

import java.util.ArrayList;
import java.util.List;

public class Stop {
    @CsvBindByName(column = "stop_code")
    private String code;
    @CsvBindByName(column = "stop_name")
    private String name;
    @CsvBindByName(column = "latitude")
    private Double latitude;
    @CsvBindByName(column = "longitude")
    private Double longitude;
    private List<Route> routes;

    public Stop(String code, String name, Double latitude, Double longitude){
        this.code=code;
        this.name=name;
        this.latitude=latitude;
        this.longitude=longitude;
        this.routes = new ArrayList<>();
    }

    public void addRoute(Route route){
        routes.add(route);
    }

    public List<Route> getRoutes() {
        return routes;
    }

    //Getters & Setters
    public String getCode() {
        return code;
    }
    @SmartLabelSource
    public String getName() {
        return name;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return "Stop{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", routes=" + routes +
                '}';
    }
}
