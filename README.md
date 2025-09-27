# Projeto Programação Avançada 2024/25 - Época Normal

:gb: [English version](README_EN.md)

O enunciado do projeto está disponível no Moodle da Unidade Curricular.

A execução do método `main` deverá apresentar o seguinte resultado:

![Figura 1](images/example.png)

## Bibliotecas/dependências

O projeto tem as seguintes bibliotecas importadas a partir do _Maven_:

- JUnit 5.8.1
- SmartGraph 2.0.0
- OpenCSV 5.9

## Java Development Kit

Deve utilizar uma versão do Java Development Kit (JDK) com suporte para JavaFX. A versão recomendada para a Unidade Curricular é a BellSoft Liberica JDK, versão **17 LTS (FULL)**. Transferência disponível em https://bell-sw.com/pages/downloads/#/java-17-lts

## Resumo do trabalho e do codigo desenvolvido

O projeto desenvolvido tem como objetivo criar uma aplicação gráfica para a visualização de um **mapa de transportes públicos**, representando **stops** e **routes** de diferentes tipos de transportes (como comboio, autocarro, barco, etc.). A aplicação foi construída utilizando **JavaFX** para a interface gráfica e uma estrutura de grafos para modelar o sistema de transporte.

O projeto foi estruturado em várias classes que têm funções específicas, como manipulação de dados, visualização de mapas e execução de operações de grafos.

## Principais Classes e Funcionalidades

### :one: **Main**
- Esta é a classe principal, que contém o método `start` que é executado quando a aplicação é iniciada.
- Responsável por carregar os dados dos **stops** e das **rotas** a partir de arquivos CSV, utilizando a classe **DatasetUtil**.
- Cria e popula um grafo (**TransportMap**) com os **stops** e **rotas** importados.
- A classe também inicializa a interface gráfica, configurando o tamanho e a aparência do mapa e exibindo-o usando a classe **MapView**.

### :map: **TransportMap**
- Representa o grafo de transporte, onde os **stops** são os vértices e as **rotas** são as arestas.
- Possui métodos para:
    - Adicionar **stops** (`addStop`)
    - Adicionar **rotas** (`addRoute`)
    - Recuperar **stops** por código (`getStopByCode`)
- Garante que um **stop** não seja adicionado duplicadamente ao grafo e valida a inserção de **rotas** somente entre **stops** existentes.

### :art: **MapView**
- Responsável pela visualização do grafo na interface gráfica, utilizando a biblioteca **SmartGraph** para representar o grafo de maneira visual.
- Permite que as posições dos vértices (**stops**) sejam definidas manualmente a partir das coordenadas fornecidas.
- Implementa um painel para exibir o grafo e possibilitar a interação com ele.

### :file_folder: **DatasetUtil**
- Responsável pela importação dos dados dos arquivos CSV que contêm as informações dos **stops** e das **rotas** dos transportes.
- Contém métodos para ler os arquivos CSV e popular listas de objetos **Stop** e **Route**.
- A classe também importa as coordenadas a partir de um arquivo separado e as associa aos **stops** correspondentes.

### :round_pushpin: **Stop**
- Representa os **stops** de transporte, contendo informações como o código, nome e coordenadas geográficas.
- A classe tem métodos para aceder a essas propriedades e utilizá-las para criar os vértices no grafo.

### :bus: **Route**
- Representa uma **rota** de transporte entre dois **stops**.
- Contém informações sobre o tipo de transporte, distâncias e outros dados relevantes que descrevem o percurso.
- A classe é usada para criar as arestas entre os **stops** no grafo, de acordo com o tipo de **rota**.


## Detalhes sobre a estrutura de dados concebida para suportar a rede de transportes

O uso de **grafos** como estrutura de dados para representar a rede de transportes no projeto é uma escolha natural e eficiente, dada a sua capacidade de modelar relações entre entidades de forma clara e flexível.

Na aplicação, a rede é composta por **vértices**, que representam os locais de interesse, como **cidades**, **estações** ou **paragens**, e **arestas**, que representam as conexões entre esses locais, tais como **estradas**, **linhas de transporte público** ou **rotas aéreas**.

Cada aresta pode ser enriquecida com atributos relevantes, como:
- **Distância** (por exemplo, 20 km)
- **Tempo de viagem** (por exemplo, 30 minutos)
- **Custo** associado (por exemplo, €5 por bilhete)

Essa riqueza de detalhes torna os **grafos** particularmente adequados para o problema, pois permite incorporar informações úteis para análises mais complexas, como o cálculo de rotas mais rápidas, mais baratas ou mais curtas.

Além disso, dependendo das características da rede de transporte, o grafo pode ser:

- **Direcionado**, quando as conexões têm sentido específico (por exemplo, uma linha de autocarro que só vai de A para B).
- **Não-direcionado**, quando as conexões são bidirecionais (por exemplo, uma estrada que permite ida e volta).

Essa abordagem é conveniente porque os **grafos** são amplamente utilizados para resolver problemas como:
- **Caminho mínimo** (por exemplo, através do algoritmo de Dijkstra)
- **Identificação de componentes conectados**
- **Otimização de rotas**

Assim, a estrutura não só organiza os dados de maneira intuitiva, mas também facilita o desenvolvimento de funcionalidades essenciais para a gestão e análise da rede de transporte.

## Mockup
![Figura 2](images/Mockup.png)
