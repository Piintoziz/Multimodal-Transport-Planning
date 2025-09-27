package pt.pa.view;

import com.brunomnsilva.smartgraph.graph.*;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import com.brunomnsilva.smartgraph.graphview.SmartGraphProperties;
import com.brunomnsilva.smartgraph.graphview.SmartRandomPlacementStrategy;
import javafx.application.Platform;
import javafx.application.Preloader;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tab;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.utils.PathCalculator;
import pt.pa.utils.PropertiesUtil;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;

import java.nio.file.Path;
import java.util.*;

import java.awt.*;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import javafx.scene.control.ScrollPane;


public class MapView extends BorderPane {

    private SmartGraphPanel graphView;
    private Tab mapTab;
    private GraphEdgeList<Stop, Route> graph;

    // For cohesion purposes, please parametrize meprivate SmartGraphPanel graphView;

    // For cohesion purposes, please parametrize me
   //  private GraphEdgeList<Stop, Route> graph;

    private Label labelNumOfRoutes;

    private Tab userInputTab;


    private TabPane tabPane;

    private TransportMap transportMap;

    private Label labelNumOfStops;

    private Label labelCentralidades;

    private ComboBox<String> startStopComboBox;

    private ComboBox<String> endStopComboBox;

    private ComboBox<String> criteriaComboBox;

    private CheckBox walkCheckBox;
    private CheckBox busCheckBox;
    private CheckBox boatCheckBox;
    private CheckBox trainCheckBox;
    private CheckBox bicycleCheckBox;

    private Label totalCostLabel;

    private BarChart<String, Number> top5BarChart;

    private HashMap<String, Integer> centralidadesMap;

    private HashMap<String, Integer> top5Map;

    private Button calculateButton;

    private Button customPathButton;

    private Button resetButton;

    private final Map<Edge<Route, Stop>, Node> edgeMap = new HashMap<>();



    public MapView(GraphEdgeList graph, TransportMap transportMap) {

        this.transportMap = transportMap;
        try {
            InputStream smartgraphProperties = getClass().getClassLoader().getResourceAsStream("smartgraph.properties");
            URL css = MapView.class.getClassLoader().getResource("styles/smartgraph.css");

            if (css != null) {
                this.graph = graph;
                this.graphView = new SmartGraphPanel(graph, new SmartGraphProperties(smartgraphProperties), new SmartRandomPlacementStrategy(), css.toURI());
                graphView.setMaxHeight(Integer.parseInt(PropertiesUtil.getInstance().getProperty("map.height")));
                graphView.setMaxWidth(Integer.parseInt(PropertiesUtil.getInstance().getProperty("map.width")));
            }


            setCenter(this.graphView);

            //graph.vertices().stream().forEach(e->graphView.setVertexPosition((Vertex) e, 50,50));


            doLayout();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(-1);
        }
    }

    public void assertStopPositions(Vertex<Stop> p, Double x, Double y) {
        graphView.setVertexPosition(p, x, y);
    }

    public void addEdgeToGraph(Edge<Route, Stop> edge, Node edgeNode) {
        // Store the visual representation of the edge
        edgeMap.put(edge, edgeNode);

        // Add the Node to the graph visualization
        graphView.getChildren().add(edgeNode); // Assuming this is the JavaFX parent container
    }

    public Vertex<Stop> getVertexByName(GraphEdgeList<Stop, Route> graph, String name) {
        for (Vertex<Stop> vertex : graph.vertices()) {
            if (vertex.element().getName().equals(name)) {
                return vertex;
            }
        }
        return null; // Return null if no vertex is found
    }


    private void doLayout() {


        this.tabPane = new TabPane();

        // Aba de Entrada do Usuário
        userInputTab = new Tab("Procurar Paragens");
        VBox userInputLayout = new VBox(10);

        ComboBox<String> stopCodeField = new ComboBox<>();

        for (Object obj : graph.vertices()) { // Start with Object
            Vertex<Stop> vertex = (Vertex<Stop>) obj; // Cast to Vertex<Stop>
            Stop stop = vertex.element(); // Get the Stop object
            stopCodeField.getItems().add(stop.getCode());
        }

        stopCodeField.setPromptText("Código da Paragem");

        TextField nField = new TextField();
        nField.setPromptText("Número de Rotas");


        Button searchButton = new Button("Procurar Paragens");
        Text resultText = new Text();

        searchButton.setOnAction(e -> {
            String stopCode = stopCodeField.getValue();
            Stop startStop = transportMap.getStopByCode(stopCode);
            System.out.println("Paragem inicial: " + (startStop != null ? startStop.getCode() : "não encontrada"));
            try {
                int n = Integer.parseInt(nField.getText());
                List<Stop> stops = transportMap.getStopsWithinNRoutes(stopCode, n);
                if (stops.isEmpty()) {
                    resultText.setText("Nenhuma paragem encontrada dentro de " + n + " rotas.");
                } else {
                    resultText.setText("Paragens encontradas: " + listToString(stops));
                }
            } catch (NumberFormatException ex) {
                resultText.setText("Por favor, insira um número válido para n.");
            } catch (IllegalArgumentException ex) {
                resultText.setText(ex.getMessage());
            }
        });

        nField.setMaxWidth(130);    // Tamanho máximo do campo



        userInputLayout.getChildren().addAll(stopCodeField, nField, searchButton, resultText);
        userInputTab.setContent(userInputLayout);
        tabPane.getTabs().add(userInputTab);

        // Adicionar a aba do mapa
        mapTab = new Tab("Mapa");


        // Create checkboxes for transport methods
         walkCheckBox = new CheckBox("Caminhada");
         busCheckBox = new CheckBox("Autocarro");
         boatCheckBox = new CheckBox("Barco");
         trainCheckBox = new CheckBox("Train");
         bicycleCheckBox = new CheckBox("Bicicleta");

// Section title for checkboxes
        Label transportLabel = new Label("Selecione os métodos de transporte:");
        transportLabel.setStyle("-fx-font-weight: bold;");

// Layout for checkboxes
        VBox checkboxSection = new VBox(5);
        checkboxSection.getChildren().addAll(
                transportLabel,
                walkCheckBox, busCheckBox, boatCheckBox, trainCheckBox, bicycleCheckBox
        );
        checkboxSection.setPadding(new Insets(10));


        // Create the "menu" section
        Label menuLabel = new Label("Menu");
        menuLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox menuBox = new VBox(10); // Sub-VBox for the menu


        // Add fields to the menuBox
        //menuBox.getChildren().addAll();

        startStopComboBox = new ComboBox<>();
        endStopComboBox = new ComboBox<>();
        criteriaComboBox = new ComboBox<>();

        for (Object obj : graph.vertices()) { // Start with Object
            Vertex<Stop> vertex = (Vertex<Stop>) obj; // Cast to Vertex<Stop>
            Stop stop = vertex.element(); // Get the Stop object
            startStopComboBox.getItems().add(stop.getName());
            endStopComboBox.getItems().add(stop.getName());
        }

        criteriaComboBox.getItems().addAll("Duração","Distância", "Sustentabilidade");

        //Labels for ComboBoxes
        Label startLabel = new Label("Paragem Inicial:");
        Label endLabel = new Label("Paragem Destino:");
        Label criteriaLabel = new Label("Critério:");
        totalCostLabel = new Label("Custo total da viagem");

        // Add a calculate button
        calculateButton = new Button("Calcular Caminho");
        customPathButton = new Button("Calcular caminho personalizado");
        resetButton = new Button("Limpar caminho representado");

        resetButton.setOnAction(event -> {
            resetPathSelection();
        });




// Layout for the ComboBoxes
        VBox comboBoxSection = new VBox(10);
        comboBoxSection.getChildren().addAll(
                startLabel, startStopComboBox,
                endLabel, endStopComboBox,
                criteriaLabel, criteriaComboBox,
                calculateButton, resetButton, customPathButton, checkboxSection, totalCostLabel
        );
        comboBoxSection.setPadding(new Insets(10));

        // Set up the X-axis (Category Axis)
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Paragem"); // Label for X-axis

        // Set up the Y-axis (Number Axis)
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Valor"); // Label for Y-axis

        // Create the BarChart
        top5BarChart = new BarChart<>(xAxis, yAxis);
        top5BarChart.setTitle("Gráfico das top 5 paragens centrais");
        top5BarChart.setPrefHeight(100);
        top5BarChart.setPrefWidth(415);

        HBox bottom = new HBox(10);
        VBox leftVBox = new VBox(10);
        VBox centralidadesVBox = new VBox(10);
        bottom.setPadding(new Insets(30));
        leftVBox.setPadding(new Insets(10));
        setCenter(this.graphView);
        leftVBox.setStyle(" -fx-border-color: blue; -fx-border-width: 1;");


        this.labelNumOfStops = new Label("##");
        this.labelNumOfRoutes = new Label("##");
        this.labelCentralidades = new Label("##");

        // Set the preferred size for the label
        labelCentralidades.setMaxWidth(250);
        labelCentralidades.setMaxHeight(100);

        // Create a ScrollPane and set the label as its content
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(labelCentralidades);

        labelCentralidades.setPrefWidth(250);
        labelCentralidades.setPrefHeight(400);

        // Set the fixed size of the ScrollPane
        scrollPane.setPrefSize(250, 400);
        scrollPane.setFitToWidth(true);

        labelCentralidades.setMinHeight(580);


        // Add everything to the main VBox
        leftVBox.getChildren().addAll(menuLabel, menuBox, centralidadesVBox, comboBoxSection);
        bottom.getChildren().addAll(labelNumOfStops, labelNumOfRoutes);
        centralidadesVBox.getChildren().addAll(scrollPane);
        leftVBox.getChildren().addAll(top5BarChart);
        setBottom(bottom);
        setLeft(leftVBox);
        layoutPlus();
    }

    private void layoutPlus()
    {
        centralidadesMap = new HashMap<>();
        top5Map = new HashMap<>();
        String numOfRoutes = "" + graph.numEdges();
        String numOfStops = "" + graph.numVertices();

        Collection<Vertex<Stop>> vertices = graph.vertices();
        Iterator<Vertex<Stop>> it = vertices.iterator();

        int i = 0;
        int mostCentralStopRoutes = -1;
        while(it.hasNext())
        {
            Vertex<Stop> v = it.next();
            int size = graph.incidentEdges(v).size();
            centralidadesMap.put(v.element().getName(), size);
        }

        HashMap<String, Integer> temp = sortByValues(centralidadesMap);
        Iterator<String> tempIt = temp.keySet().iterator();

        int count = 0;

        // Create a data series
        XYChart.Series<String, Number> dataSeries1 = new XYChart.Series<>();
        dataSeries1.setName("Dezembro 2024"); // Legend name

        while(tempIt.hasNext() && count<5)
        {
            String tempName = tempIt.next();
            top5Map.put(tempName, temp.get(tempName));
            dataSeries1.getData().add(new XYChart.Data<>(tempName, temp.get(tempName)));
            count++;
        }
        top5Map = sortByValues(top5Map);

        // Add the data series to the bar chart
        top5BarChart.getData().add(dataSeries1);

        labelNumOfStops.setText("Numero total de Paragens: " + numOfStops);
        labelNumOfRoutes.setText("Numero total de Rotas: " + numOfRoutes);
        labelCentralidades.setText(mapToString(temp));
    }


    public  String listToString(List<Stop> l) {
        StringBuilder sb = new StringBuilder();
        sb.append("Lista de Paragens: \n");
        for (Stop entry : l) {

            sb.append(entry.getName())
                    .append(";\n");

        }
        return sb.toString();
    }

    public static String mapToString(HashMap<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        if(map.keySet().size() == 5)
        {
            sb.append("Lista de Top5 paragens mais centrais: \n");
        }
        else {
            sb.append("Lista de Centralidades: \n");
        }
        for (HashMap.Entry<String, Integer> entry : map.entrySet()) {

            sb.append(entry.getKey())
                    .append(" -> ")
                    .append(entry.getValue())
                    .append(";\n");

        }
        return sb.toString();
    }
    public static HashMap<String, Integer> sortByValues(HashMap<String, Integer> map) {
        // Convert the map entries into a list
        List<Map.Entry<String, Integer>> entryList = new ArrayList<>(map.entrySet());

        // Sort the list by values
        entryList.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        // Create a LinkedHashMap to maintain the insertion order of sorted entries
        HashMap<String, Integer> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : entryList) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }

        return sortedMap;
    }

    private Vertex<Stop> getClickedStop(double mouseX, double mouseY) {
        // Iterador para os vértices
        Iterator<Vertex<Stop>> iterator = graph.vertices().iterator();

        while (iterator.hasNext()) {
            Vertex vertex = iterator.next();

            // Verifica se o elemento do vértice é uma instância de Stop
            if (vertex.element() instanceof Stop) {
                double vertexX = graphView.getVertexPositionX(vertex);
                double vertexY = graphView.getVertexPositionY(vertex);

                // Defina um limite para verificar a proximidade do clique ao vértice
                double distance = Math.sqrt(Math.pow(mouseX - vertexX, 2) + Math.pow(mouseY - vertexY, 2));
                if (distance < 15) {  // Ajuste o valor de 15 para definir o tamanho da área de clique
                    return (Vertex<Stop>) vertex; // Cast para Vertex<Stop>
                }
            }
        }
        return null;
    }

    private Edge<Route, Stop> getClickedRoute(double mouseX, double mouseY) {
        Iterator<Edge<Route, Stop>> iterator = graph.edges().iterator(); // Iterador das arestas

        while (iterator.hasNext()) {
            Edge<Route, Stop> edge = iterator.next(); // Obtém a próxima aresta

            // Obtém as coordenadas das extremidades da aresta
            Vertex<?> vertex1 = edge.vertices()[0];
            Vertex<?> vertex2 = edge.vertices()[1];
            double x1 = graphView.getVertexPositionX(vertex1);
            double y1 = graphView.getVertexPositionY(vertex1);
            double x2 = graphView.getVertexPositionX(vertex2);
            double y2 = graphView.getVertexPositionY(vertex2);

            // Verifica se o clique está próximo da linha entre os vértices
            if (isNearLine(mouseX, mouseY, x1, y1, x2, y2)) {
                return edge; // Retorna a aresta clicada
            }
        }

        return null;
    }

    // Verifica se um ponto está próximo de uma linha
    private boolean isNearLine(double px, double py, double x1, double y1, double x2, double y2) {
        double distance = Math.abs((y2 - y1) * px - (x2 - x1) * py + x2 * y1 - y2 * x1) /
                Math.sqrt(Math.pow(y2 - y1, 2) + Math.pow(x2 - x1, 2));
        return distance < 3; // Ajusta o valor de 3 conforme necessário para a área de clique
    }


    private void showStopInformation(Vertex<Stop> stopVertex) {
        Stop stop = stopVertex.element();

        Stage stopStage = new Stage();
        stopStage.setTitle("Informações da paragem");

        VBox stopInfoBox = new VBox(10);
        stopInfoBox.setPadding(new Insets(10));

        Label nameLabel = new Label ("Nome: " + stop.getName());
        Label codeLabel = new Label ("Código: " + stop.getCode());
        Label coordenadasLabel = new Label("Coordenadas: " + stop.getLatitude() + "," + stop.getLongitude());

        stopInfoBox.getChildren().addAll(nameLabel, codeLabel, coordenadasLabel);

        Scene stopScene = new Scene (stopInfoBox, 300, 200);
        stopStage.setScene(stopScene);
        stopStage.show();
    }

    private void showRouteInformation(Edge<Route, Stop> routeEdge) {
        Route route = routeEdge.element();

        Stage routeStage = new Stage();
        routeStage.setTitle("Informações da Rota");

        VBox routeInfoBox = new VBox(10);
        routeInfoBox.setPadding(new Insets(10));

        Label startLabel = new Label("Início: " + routeEdge.vertices()[0].element().getName());
        Label endLabel = new Label("Fim: " + routeEdge.vertices()[1].element().getName());

        TableView<Map.Entry<String, RouteData>> costTable = new TableView<>();

        TableColumn<Map.Entry<String, RouteData>, String> costTypeColumn = new TableColumn<>("Meio de Transporte");
        TableColumn<Map.Entry<String, RouteData>, Double> costValueColumn = new TableColumn<>("Custo");
        TableColumn<Map.Entry<String, RouteData>, Double> distanceValueColumn = new TableColumn<>("Distância");
        TableColumn<Map.Entry<String, RouteData>, Double> timeValueColumn = new TableColumn<>("Tempo");

// Configuração das colunas
        costTypeColumn.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().getKey()));
        costValueColumn.setCellValueFactory(param -> new SimpleDoubleProperty(param.getValue().getValue().getCost()).asObject());
        distanceValueColumn.setCellValueFactory(param -> new SimpleDoubleProperty(param.getValue().getValue().getDistance()).asObject());
        timeValueColumn.setCellValueFactory(param -> new SimpleDoubleProperty(param.getValue().getValue().getTime()).asObject());

        costTable.getColumns().addAll(costTypeColumn, costValueColumn, distanceValueColumn, timeValueColumn);

// Obter custos, distâncias e tempos da rota
        Map<String, RouteData> routeData = getRouteData(route);
        ObservableList<Map.Entry<String, RouteData>> dataEntries = FXCollections.observableArrayList(routeData.entrySet());
        costTable.setItems(dataEntries);


        routeInfoBox.getChildren().addAll(startLabel, endLabel, costTable);

        Scene routeScene = new Scene(routeInfoBox, 500, 300);
        routeStage.setScene(routeScene);
        routeStage.show();
    }



    private Map<String, RouteData> getRouteData(Route route) {
        Map<String, RouteData> data = new HashMap<>();

        data.put("Autocarro", new RouteData(
                route.getCostBus() != null ? route.getCostBus() : 0.0,
                route.getDistanceBus() != null ? route.getDistanceBus() : 0.0,
                route.getDurationBus() != null ? route.getDurationBus() : 0.0
        ));

        data.put("Comboio", new RouteData(
                route.getCostTrain() != null ? route.getCostTrain() : 0.0,
                route.getDistanceTrain() != null ? route.getDistanceTrain() : 0.0,
                route.getDurationTrain() != null ? route.getDurationTrain() : 0.0
        ));

        data.put("Barco", new RouteData(
                route.getCostBoat() != null ? route.getCostBoat() : 0.0,
                route.getDistanceBoat() != null ? route.getDistanceBoat() : 0.0,
                route.getDurationBoat() != null ? route.getDurationBoat() : 0.0
        ));

        data.put("Bicicleta", new RouteData(
                route.getCostBicycle() != null ? route.getCostBicycle() : 0.0,
                route.getDistanceBicycle() != null ? route.getDistanceBicycle() : 0.0,
                route.getDurationBicycle() != null ? route.getDurationBicycle() : 0.0
        ));

        data.put("Caminhar", new RouteData(
                route.getCostWalk() != null ? route.getCostWalk() : 0.0,
                route.getDistanceWalk() != null ? route.getDistanceWalk() : 0.0,
                route.getDurationWalk() != null ? route.getDurationWalk() : 0.0
        ));

        return data;
    }

public void highlightPath(Set<Route> routes, Collection<String> transportModes) {
    if (routes.size() != transportModes.size()) {
        throw new IllegalArgumentException("The number of routes must match the number of transport modes.");
    }

    clearEdgeStyles(graph);

    Iterator<Route> routeIterator = routes.iterator();
    Iterator<String> modeIterator = transportModes.iterator();

    while (routeIterator.hasNext() && modeIterator.hasNext()) {
        Route route = routeIterator.next();
        String transportMode = modeIterator.next();
        String styleClass = getStyleClassForVehicle(transportMode);

        // Find the edge for the route
        Edge<Route, Stop> edge = findEdgeForRoute(graph, route);
        if (edge != null) {
            graphView.getStylableEdge(edge).addStyleClass(styleClass);
        }
    }

    graphView.update();
}

    private void clearEdgeStyles(GraphEdgeList<Stop, Route> graph) {
        for (Edge<Route, Stop> edge : graph.edges()) {
            graphView.getStylableEdge(edge).setStyleClass("edge"); // Reset to default style
        }

    }

    // In MapView or Main class
    private List<Stop> selectedStops = new ArrayList<>(); // This will hold the sequence of selected stops

    public void setupVertexClickHandlers(PathCalculator pathCalculator, String criterio, List<String> transportModes) {
        for (Vertex<Stop> vertex : graph.vertices()) {
            // Add event handler for each vertex
            graphView.setOnMouseClicked(event -> {
                if(event.getClickCount() == 1) {
                    if (null != getClickedStop(event.getX(), event.getY()).element()) {
                        Stop clickedStop = getClickedStop(event.getX(), event.getY()).element();
                        System.out.println(clickedStop.getName());
                        // Add clicked stop to the list if it's not already present
                        if (!selectedStops.contains(clickedStop)) {
                            System.out.println(selectedStops.size());

                            selectedStops.add(clickedStop);
                        }


                        // If there are at least 2 stops selected, calculate the path
                        if (selectedStops.size() >= 2) {
                            PathCalculator.PathResult path = pathCalculator.customPath(selectedStops, criteriaComboBox.getValue(), getSelectedTransportMethods());

                            //System.out.println(path);

                            if (path != null) {
                                // Convert stops to routes and highlight the path
                                HashMap<Route, String> routeMap = convertStopsToRouteMap(graph, path.getPath(), path.getTransports());

                                System.out.println(routeMap.keySet());
                                System.out.println(routeMap.values());

                                highlightPath(routeMap.keySet(), routeMap.values());
                            }
                        }
                    }
                }else if(event.getClickCount() == 2) {
                        Vertex<Stop> clickedStop = getClickedStop(event.getX(), event.getY());
                        if(clickedStop != null) {
                            showStopInformation(clickedStop);
                        }
                        else {
                            Edge<Route, Stop> clickedRoute = getClickedRoute(event.getX(), event.getY());
                            if(clickedRoute != null) {
                                showRouteInformation(clickedRoute);
                            }
                        }
                    }
            });
        }
    }


    public void resetPathSelection() {
        selectedStops.clear(); // Clear selected stops
        clearEdgeStyles(graph);     // Clear any highlighted paths
    }


    private Edge<Route, Stop> findEdgeForRoute(Graph<Stop, Route> graph, Route route) {
        for (Edge<Route, Stop> edge : graph.edges()) {
            if (edge.element().equals(route)) {
                return edge; // Found the edge
            }
        }
        return null; // No matching edge found
    }

    // Helper method to map vehicle types to CSS classes
    private String getStyleClassForVehicle(String vehicleType) {
        switch (vehicleType.toLowerCase()) {
            case "comboio":
                return "edge-train";
            case "autocarro":
                return "edge-bus";
            case "barco":
                return "edge-boat";
            case "caminhada":
                return "edge-walk";
            case "bicicleta":
                return "edge-bicycle";
            default:
                return "edge"; // Default style
        }
    }

    public ComboBox<String> getStartStopComboBox() {
        return startStopComboBox;
    }

    public ComboBox<String> getEndStopComboBox() {
        return endStopComboBox;
    }

    public ComboBox<String> getCriteriaComboBox() {
        return criteriaComboBox;
    }

    public Button getCalculateButton() {
        return calculateButton;
    }

    public Button getCustomPathsButton() {
        return customPathButton;
    }

    public List<String> getSelectedTransportMethods() {
        List<String> selectedMethods = new ArrayList<>();

        // Check each checkbox and add its value if selected
        if (walkCheckBox.isSelected()) selectedMethods.add("caminhada");
        if (busCheckBox.isSelected()) selectedMethods.add("autocarro");
        if (boatCheckBox.isSelected()) selectedMethods.add("barco");
        if (trainCheckBox.isSelected()) selectedMethods.add("comboio");
        if (bicycleCheckBox.isSelected()) selectedMethods.add("bicicleta");

        return selectedMethods;
    }

    public HashMap<Route, String> convertStopsToRouteMap(Graph<Stop, Route> graph, List<Stop> pathStops, List<String> transportMethods) {
        HashMap<Route, String> routeMap = new LinkedHashMap<>();

        if (pathStops.size() < 2) {
            System.out.println("Path must have at least two stops to determine routes.");
            return routeMap;
        }

        // Iterate through consecutive stops
        for (int i = 0; i < pathStops.size() - 1; i++) {
            Stop currentStop = pathStops.get(i);
            Stop nextStop = pathStops.get(i + 1);

            // Find the edge (Route) connecting the two stops
            Edge<Route, Stop> edge = findEdgeBetweenStops(graph, currentStop, nextStop);
            if (edge != null) {
                // Assign the transport method (use i to index into transportMethods list)
                String transport = (i < transportMethods.size()) ? transportMethods.get(i) : "Unknown";
                routeMap.put(edge.element(), transport);
            } else {
                System.out.println("No edge found between " + currentStop.getName() + " and " + nextStop.getName());
            }
        }

        return routeMap;
    }

    private Edge<Route, Stop> findEdgeBetweenStops(Graph<Stop, Route> graph, Stop stop1, Stop stop2) {
        for (Edge<Route, Stop> edge : graph.edges()) {
            Vertex<Stop> vertex1 = edge.vertices()[0];
            Vertex<Stop> vertex2 = edge.vertices()[1];

            // Check if the edge connects the two stops
            if ((vertex1.element().equals(stop1) && vertex2.element().equals(stop2)) ||
                    (vertex1.element().equals(stop2) && vertex2.element().equals(stop1))) {
                return edge;
            }
        }
        return null; // No edge found
    }

    public SmartGraphPanel getGraphView() {
        return graphView;
    }

    public Label getTotalCostLabel() {
        return totalCostLabel;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public Tab getMapTab() {
        return mapTab;
    }

    public TabPane getTabPane() {
        return tabPane;
    }

    public Tab getUserInputTab() {
        return userInputTab;
    }
}
