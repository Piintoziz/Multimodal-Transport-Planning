package pt.pa;

import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.utils.DatasetUtil;
import pt.pa.utils.PathCalculator;
import pt.pa.utils.Logger;//
import pt.pa.view.MapView;
import pt.pa.view.TransportMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Main class
 *
 * @author amfs
 */
public class Main extends Application {

    /**
     * The default entry point of the application
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        // Boilerplate. Need your own class, parametrized

        TransportMap graph = new TransportMap();


        //Criação da classe que vai importar os dados dos ficheiros CSVs
        DatasetUtil importBot = new DatasetUtil();

        //Importação dos ficheiros CSVs para listas
        List<Stop> stopList = importBot.importStopCSVFile();
        List<Route> routeList = importBot.importRouteCSVFile();
        Map<String, Double[]> coordinatesMap = importBot.importStopCoordinatesCSVFile();

        int count1 = 0;
        int count2 = 0;

        for (Stop p : stopList) {
            graph.addStop(p);

            /**If para verficar se estao a ser adicionados os stops ao grafo
             if(graph.getGraph().vertices().size() > count1)
             {
             System.out.println(p.getCode() + " " + p.getName());
             System.out.println(count1);
             }
             count1++;
             **/

        }
        for (Route r : routeList) {
            graph.addRoute(graph.getStopMap().get(r.getStopCodeStart()), graph.getStopMap().get(r.getStopCodeEnd()), r);

            /** If para verficar que estao a ser adicionados os routes ao grafo
             if(graph.getGraph().edges().size() > count2)
             {
             System.out.println(r.getStopCodeStart() + " " + r.getStopCodeEnd());
             }
             count2++;
             */

        }


        MapView view = new MapView(graph.getGraph(), graph);

        view.getMapTab().setContent(view);
        view.getTabPane().getTabs().add(view.getMapTab());
        //view.getTabPane().getTabs().add(view.getUserInputTab());

        view.getGraphView().setAutomaticLayout(false);

        PathCalculator pathCalculator = new PathCalculator(graph);
        HashMap<Route, String> pathsMap = new HashMap<>();
        view.getCustomPathsButton().setOnAction(event -> {

        });
        view.getCalculateButton().setOnAction(event -> {
            String startStopName = view.getStartStopComboBox().getValue();
            String endStopName = view.getEndStopComboBox().getValue();
            String criteria = view.getCriteriaComboBox().getValue();

            if (startStopName == null || endStopName == null || criteria == null) {
                Logger.getInstance().error("Please select all options.");
                System.out.println("Please select all options.");
                return;
            }

            List<String> selectedTransportMethods = view.getSelectedTransportMethods();

            System.out.println("Selected transport methods: " + selectedTransportMethods);
            Logger.getInstance().info("Selected transport methods: " + selectedTransportMethods);


            // Get the Start and End Vertices
            Vertex<Stop> startVertex = view.getVertexByName(graph.getGraph(), startStopName);
            Vertex<Stop> endVertex = view.getVertexByName(graph.getGraph(), endStopName);
            System.out.println(startVertex + "" + endVertex);

            if (startVertex == null || endVertex == null) {
                Logger.getInstance().error("Invalid stops selected.");
                System.out.println("Invalid stops selected.");
                return;
            }       /*
                    // Calcular o caminho de menor custo
                    pathCalculator.findPaths(startVertex.element(), endVertex.element(), criteria, selectedTransportMethods);
                    // Exibir o caminho e o custo
                    if (result != null) {
                        System.out.println("\nCaminho otimizado:");
                        for (Stop stop : result.getPath()) {
                            System.out.print(stop.getName() + " -> ");
                        }
                        System.out.println("\nCusto total: " + result.getTotalCost());
                    } else {
                        System.out.println("Não foi possível encontrar um caminho.");
                    }
                    */
                    PathCalculator.PathResult caminho= pathCalculator.findPath(startVertex.element(),endVertex.element(), criteria, selectedTransportMethods);
                    HashMap<Route, String> mapaCaminhos = view.convertStopsToRouteMap(graph.getGraph(), caminho.getPath(), caminho.getTransports());
                    //System.out.println(view.convertStopsToRouteMap(graph.getGraph(), pathCalculator.findPath(startVertex.element(),endVertex.element(), criteria, selectedTransportMethods).getPath(), selectedTransportMethods));
                    Logger.getInstance().info("Caminho percorrido: " + view.listToString(caminho.getPath()));
                    Logger.getInstance().info("Custo total do caminho: " + caminho.getTotalCost());
                    view.getTotalCostLabel().setText("Custo total do caminho: " + caminho.getTotalCost());
                    view.highlightPath(mapaCaminhos.keySet(), caminho.getTransports());

        });



        Scene scene = new Scene(view.getTabPane(), 1024, 720);

        Platform.runLater(() -> {
            // Set vertex positions before initializing the graph
            view.getGraphView().init(); // Initialize the graph after layout is calculated

            for (Vertex<Stop> v : graph.getGraph().vertices()) {
                for (String stopCode : coordinatesMap.keySet()) {
                    if (v.element().getCode().equals(stopCode)) {
                        // Set the position using coordinates from the CSV
                        view.assertStopPositions(v, coordinatesMap.get(stopCode)[0], coordinatesMap.get(stopCode)[1]);
                    }
                }
            }

        });
        view.setupVertexClickHandlers(pathCalculator, view.getCriteriaComboBox().getValue(), view.getSelectedTransportMethods());
        String cssFile = getClass().getResource("/styles/smartgraph.css").toExternalForm();
        scene.getStylesheets().add(cssFile);

        Stage stage = new Stage(StageStyle.DECORATED);



        stage.setTitle("Projeto PA 2024/25 - Maps");
        stage.setScene(scene);
        stage.show();
    }
}