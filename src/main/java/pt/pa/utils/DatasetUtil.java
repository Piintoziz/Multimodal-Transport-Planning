package pt.pa.utils;
import com.opencsv.CSVReader;
import pt.pa.model.Route;
import pt.pa.model.Stop;

import javax.sound.midi.Soundbank;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatasetUtil {

    public List<Stop> importStopCSVFile() {
        List<Stop> stopList = new ArrayList<>();

        String stopPath = "src/main/resources/dataset/stops.csv";

        try {
            CSVReader reader = new CSVReader(new FileReader(stopPath));
            List<String[]> records = reader.readAll();
            /*
            for (int i = 1; i < records.size(); i++) {
                String[] lineArr = records.get(i);
                stopList.add(new Stop(lineArr[0], lineArr[1], localParseDouble(lineArr[2]), localParseDouble(lineArr[3])));
            }
            **/

             for (String[] record : records.subList(1, records.size())) {
                 //System.out.println(record[0] + " " + record[1]); System out pra ver se os stops estao a ser adicionados
                 stopList.add(new Stop(record[0], record[1], localParseDouble(record[2]), localParseDouble(record[3])));
             }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stopList;
    }

    public List<Route> importRouteCSVFile() {
        List<Route> routeList = new ArrayList<>();

        String routePath = "src/main/resources/dataset/routes.csv";

        try {
            CSVReader reader = new CSVReader(new FileReader(routePath));
            List<String[]> records = reader.readAll();

            for (String[] record : records.subList(1, records.size())) {
                //System.out.println(record[0] + " " + record[1] +  " " + record[4]); System out para verficar se estao a ser adicionados

                routeList.add(new Route(
                        record[0],
                        record[1],
                        localParseDouble(record[2]),
                        localParseDouble(record[3]), localParseDouble(record[4]), localParseDouble(record[5]),
                        localParseDouble(record[6]), localParseDouble(record[7]), localParseDouble(record[8]), localParseDouble(record[9]), localParseDouble(record[10]),
                        localParseDouble(record[11]), localParseDouble(record[12]), localParseDouble(record[13]), localParseDouble(record[14]), localParseDouble(record[15]),
                        localParseDouble(record[16])));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return routeList;
    }

    public Map<String, Double[]> importStopCoordinatesCSVFile() {
        Map<String, Double[]> stopCoordinatesList = new HashMap<>();

        String stopPath = "src/main/resources/dataset/xy.csv";

        try {
            CSVReader reader = new CSVReader(new FileReader(stopPath));
            List<String[]> records = reader.readAll();
            /*
            for (int i = 1; i < records.size(); i++) {
                String[] lineArr = records.get(i);
                stopList.add(new Stop(lineArr[0], lineArr[1], localParseDouble(lineArr[2]), localParseDouble(lineArr[3])));
            }
            **/

            for (String[] record : records.subList(1, records.size())) {
                //System.out.println(record[0] + " " + record[1]); System out pra ver se os stops estao a ser adicionados
                stopCoordinatesList.put(record[0], (Double[]) new Double[]{localParseDouble(record[1]), localParseDouble(record[2])});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stopCoordinatesList;
    }

    private Double localParseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null; // Se a string estiver vazia ou for nula, retorna null
        } else {
            return Double.parseDouble(value); // Converte para double normalmente
        }
    }
}

