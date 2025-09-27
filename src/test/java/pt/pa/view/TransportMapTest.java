package pt.pa.view;

import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graph.GraphEdgeList;
import com.brunomnsilva.smartgraph.graph.Vertex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.view.TransportMap;



import static org.junit.jupiter.api.Assertions.*;

class TransportMapTest {

    private TransportMap transportMap;
    private Stop stop1;
    private Stop stop2;
    private Route route;

    @BeforeEach
    void setUp() {
        // Inicializa o TransportMap e os objetos Stop e Route antes de cada teste
        transportMap = new TransportMap();
        stop1 = new Stop("S1", "Stop 1", 40.7128, -74.0060); // Coordenadas fictícias para testes
        stop2 = new Stop("S2", "Stop 2", 40.7306, -73.9352);
        route = new Route(stop1.getCode(), stop2.getCode(), 10.5, 15.0, 5.0, 30.0, 7.5, 20.0, 15.0, 10.0, 25.0, 5.5, 2.5, 1.5, 3.0, 0.5, 1.0);
    }

    @Test
    void testAddStop() {
        // Testa se um stop é adicionado corretamente
        transportMap.addStop(stop1);

        // Verifica se o stop foi realmente adicionado
        assertNotNull(transportMap.getStopByCode("S1"));
        assertEquals("Stop 1", transportMap.getStopByCode("S1").getName());
        assertEquals(1, transportMap.getGraph().vertices().size()); //Verfica se foi adicionadoum vertice no grafo
    }

    @Test
    void testAddRoute() {
        // Testa se um route é adicionado corretamente
        transportMap.addStop(stop1);
        transportMap.addStop(stop2);

        transportMap.addRoute(stop1, stop2, route);

        // Verifica se o route foi adicionado corretamente
        assertFalse(transportMap.getGraph().edges().isEmpty());
    }

    @Test
    void testGetStopByCode() {
        // Testa se é possível encontrar um stop usando o seu código
        transportMap.addStop(stop1);
        Stop retrievedStop = transportMap.getStopByCode("S1");

        assertNotNull(retrievedStop);
        assertEquals("Stop 1", retrievedStop.getName());
    }

    @Test
    void testAddDuplicateStop() {
        // Teste que evita adicionar stops duplicados
        transportMap.addStop(stop1);
        transportMap.addStop(stop1);  // Tentativa de adicionar o mesmo stop novamente

        // Verifica se o mapa contém apenas uma instância do stop1
        assertEquals(1, transportMap.getGraph().vertices().size());
    }

    @Test
    void testAddRouteWithoutStops() {
        // Teste de adicionar um route com stops não existentes
        transportMap.addRoute(stop1, stop2, route); // Nenhuma dos stops foi adicionado ainda

        // Verifica se o route não foi adicionado
        assertEquals(0, transportMap.getGraph().edges().size());
    }
}