package practica4_eda;

import graphsDS_ESI_UCLM_v2.*;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import utils.SequentialFile;

public class Practica4_EDa {

    public static void main(String[] args) throws FileNotFoundException {
        Graph <Escala, Vuelo> g = new TreeMapGraph<>();
        
        SequentialFile <Escala> escalas = new SequentialFile<>("escalas_migracion_aves.csv", ",");
            
        SequentialFile <Vuelo> vuelos = new SequentialFile<>("vuelos_migracion_aves.csv", ",");

        escalas.skip();
        vuelos.skip();
        
        while(!escalas.isEndOfFile()){
            Escala e = new Escala();
            escalas.read(e);
            g.insertVertex(e);
        }
        
        while(!vuelos.isEndOfFile()){
            Vuelo v = new Vuelo();
            vuelos.read(v);
            
            Vertex<Escala> origen = g.getVertex(v.getNombre_origen());
            Vertex<Escala> destino = g.getVertex(v.getNombre_destino());
            
            if(origen != null && destino != null){
                g.insertEdge(origen, destino, v);
            }   
        }
        
        Iterator <Edge<Vuelo>> it = g.getEdges();
        
        double suma = 0;
        
        while(it.hasNext()){
            suma += it.next().getData().getDistancia_km();
        }
        
        System.out.println("Distancia media de todos los tramos de vuelo: " + suma/g.getM() + " km");
        
        Scanner sc = new Scanner(System.in);
        Graph<Escala, Distancia> gEcologico = null; // grafo punto 3
        boolean salir = false;
        
        while(!salir){
            System.out.print("> ");
            String linea = sc.nextLine().trim();
            
            if(linea.isEmpty()){
                continue;
            }
            
            String[] partes = linea.split("\\s+");
            String comando = partes[0].toLowerCase();
            
            switch(comando){
                case "c": // punto 3 
                    if (partes.length < 2){
                        System.out.println("Error, formato incorrecto. Su formato es c <distancia_n>");
                        break;
                    }

                    double n = Double.parseDouble(partes[1]);
                    gEcologico = new  TreeMapGraph<>();

                    Iterator<Vertex <Escala> > iteVertices = g.getVertices();
                    while(iteVertices.hasNext()){
                        gEcologico.insertVertex(iteVertices.next().getData());
                    }

                    Iterator<Vertex<Escala>> ite1 = gEcologico.getVertices();
                    while(ite1.hasNext()){
                        Vertex<Escala> v1 = ite1.next();

                        Iterator<Vertex<Escala>> ite2 = gEcologico.getVertices();
                        while(ite2.hasNext()){
                            Vertex<Escala> v2 = ite2.next();

                            if(v1.equals(v2)){
                                continue;
                            }

                            //Calcular distancia con la formula del enunciado
                            double dist = Distancia.calcularDis(v1.getData(), v2.getData());

                            if(dist <= n){
                                Vertex<Escala> origenGrafo = g.getVertex(String.valueOf(v1.getData().getId()));  
                                Vertex<Escala> destinoGrafo = g.getVertex(String.valueOf(v2.getData().getId()));  

                                Edge<Vuelo> vueloReal = null;
                                if(origenGrafo != null && destinoGrafo != null){
                                    int id1 = v1.getData().getId();
                                    int id2 = v2.getData().getId();

                                    vueloReal = g.getEdge(id1 + " - " + id2);

                                    if(vueloReal == null){
                                        vueloReal = g.getEdge(id2 + " - " + id1);
                                    }
                                }

                                boolean condicion = false;
                                if(vueloReal == null){
                                    condicion = true; // no hay vuelo real
                                }else if(vueloReal.getData().getProb_exito() >= 0.95){
                                    condicion = true; // hay vuelo pero su exito es mayor que 0.95
                                }
                                if(condicion){
                                    gEcologico.insertEdge(v1, v2, new Distancia(dist)); 
                                }
                            }
                        }
                    }

                    System.out.println("Numero de escalas:" + gEcologico.getN());
                    System.out.println("Numero de tramos:" + gEcologico.getM());
                    break;

                case "v":
                    if(gEcologico==null){
                        System.out.println("Error, no se ha creado el grafo");
                        break;
                    }

                    // Comprobamos que el usuario haya introducido los 4 parámetros necesarios
                    if(partes.length!=4){
                        System.out.println("Error. Formato incorrecto");
                        break;
                    }

                    Vertex <Escala> origen = null;
                    Vertex <Escala> destino = null;
                    int idOrigen = Integer.parseInt(partes[1]);
                    int idDestino = Integer.parseInt(partes[2]);
                    Iterator<Vertex<Escala>> itBusqueda = gEcologico.getVertices();
                    while(itBusqueda.hasNext()){
                        Vertex<Escala> vectorAux = itBusqueda.next();
                        if(vectorAux.getData().getId() == idOrigen) origen = vectorAux;
                        if(vectorAux.getData().getId() == idDestino) destino = vectorAux;
                    }
                    String direccion = partes[3];
                    boolean encontrado = false;

                    if(origen==null || destino==null || (!direccion.equals("n") && !direccion.equals("s"))){
                        System.out.println("Error, las escalas o la direccion no son correctas");
                        break;
                    }

                    // Inicializo  los decoradores de los vertices
                    Iterator<Vertex<Escala>> itDecV = gEcologico.getVertices();
                    while(itDecV.hasNext()){
                        Vertex<Escala> aux = itDecV.next();
                        aux.setDecorator(new DecoradorVertice<>(aux.getData()));
                    }
                    
                    Queue <Vertex<Escala>> q = new LinkedBlockingQueue<>();
                    Vertex <Escala> u, v = null;
                    Edge <Distancia> e = null;
                    Iterator <Edge<Distancia>> iterador = null;
                    ((DecoradorVertice<Escala>) origen.getDecorator()).setVisited(true);
                    q.offer(origen);

                    while(!q.isEmpty() && !encontrado){
                        u = q.remove();
                        iterador = gEcologico.incidentEdges(u);
                        DecoradorVertice<Escala> decU = (DecoradorVertice<Escala>) u.getDecorator();

                        while(iterador.hasNext() && !encontrado){
                            e = iterador.next();
                            v = gEcologico.opposite(u, e);
                            DecoradorVertice<Escala> decV = (DecoradorVertice<Escala>) v.getDecorator();

                            if(!decV.isVisited()){
                                    if((direccion.equals("n") && v.getData().getLat() > u.getData().getLat()) || 
                                    (direccion.equals("s") && v.getData().getLat() < u.getData().getLat())){
                                        decV.setVisited(true);
                                        decV.setParent(decU);
                                        q.offer(v);

                                        if(v.getData().getId() == destino.getData().getId()){
                                            encontrado = true;
                                        }
                                    }
                                }
                            }
                        }

                        if(encontrado){
                            mostrarCamino(gEcologico, destino);
                        } else{
                            System.out.println("No existe camino entre las escalas indicadas");
                        }
                    break;

                case "p":
                    if(gEcologico==null){
                        System.out.println("Error, no se ha creado el grafo");
                        break;
                    }

                    // Comprobamos que el usuario haya introducido los 4 parámetros necesarios
                    if(partes.length!=3){
                        System.out.println("Error. Formato incorrecto");
                        break;
                    }
                    
                    origen = null;
                    destino = null;
                    idOrigen = Integer.parseInt(partes[1]);
                    idDestino = Integer.parseInt(partes[2]);
                    itBusqueda = gEcologico.getVertices();
                    while(itBusqueda.hasNext()){
                        Vertex<Escala> vectorAux = itBusqueda.next();
                        if(vectorAux.getData().getId() == idOrigen) origen = vectorAux;
                        if(vectorAux.getData().getId() == idDestino) destino = vectorAux;
                    }
                    
                    if(origen == null || destino == null){
                        System.out.println("Error, las ecalas indicadas no existen");
                        break;
                    }
                    
                    if(!esTipoValido(origen.getData()) || !esTipoValido(destino.getData())){
                        System.out.println("Error, el origen y el destino deben ser de tipo parada o paso crítico");
                        break;
                    }
                    
                    Iterator<Vertex<Escala>> itDecP = gEcologico.getVertices();
                    while(itDecP.hasNext()){
                        Vertex<Escala> aux = itDecP.next();
                        aux.setDecorator(new DecoradorVertice<>(aux.getData()));
                    }
                    
                    boolean encontradoP = dfsEcologico(gEcologico, origen, destino);
                    
                    if(encontradoP){
                        mostrarCamino(gEcologico, destino);
                    }else{
                        System.out.println("No existe camino que cumpla las condiciones entre las escalas indicadas");
                    }
                    
                    break;
                case "s":
                    salir = true;
                    break;
                default:
                    System.out.println("Comando no reconocido.");
                    break;
            }
        }
        
        System.out.println(g.toString());
        sc.close();
    }
    private static void mostrarCamino(Graph<Escala, Distancia> gEcologico, Vertex<Escala> destino){
        DecoradorVertice<Escala> z = null;
        Stack <Escala> p = new Stack<>();

        //Obtenemos el decorador del destino
        DecoradorVertice<Escala> decDestino = (DecoradorVertice<Escala>) destino.getDecorator();
        if(decDestino != null){
            p.push((Escala) decDestino.getData());
            z = decDestino.getParent();
        }

        while(z!=null){
            p.push((Escala) z.getData());
            z = z.getParent();
        }

        int numEscalas = p.size();

        // Imprimimos el camino scándolo de la pila
        while(!p.isEmpty()){
            Escala esc = p.pop();
            System.out.println(esc.getNombre() + ", " + esc.getLat() + ", " + esc.getLon());
            
            //Si todavía quedan escalas en la pila, buscamos la arista haci ala siguiente
            if(!p.isEmpty()){
                Escala siguiente = p.peek();
                Vertex<Escala> escActual = gEcologico.getVertex(esc.getID());
                Vertex<Escala> escSiguiente = gEcologico.getVertex(siguiente.getID());

                Iterator<Edge<Distancia>> itAristas = gEcologico.incidentEdges(escActual);
                while(itAristas.hasNext()){
                Edge<Distancia> arista = itAristas.next();

                    if(gEcologico.opposite(escActual, arista).equals(escSiguiente)){
                        System.out.println("Distancia: " + arista.getData().getValor() + " km");
                    }
                }
            }
        }
        System.out.println("Nº escalas: " + numEscalas);
    }
    private static boolean dfsEcologico(Graph<Escala, Distancia> g, Vertex<Escala> actual, Vertex<Escala> destino){
        DecoradorVertice<Escala> decActual = (DecoradorVertice<Escala>) actual.getDecorator();
        decActual.setVisited(true);
        
        if(actual.equals(destino)){
            return true;
        }
        
        Iterator<Edge<Distancia>> itAristas = g.incidentEdges(actual);
        
        while(itAristas.hasNext()){
            Edge<Distancia> arista = itAristas.next();
            
            if(arista.getData().getValor() < 500.0){
                Vertex<Escala> vecino = g.opposite(actual, arista);
                DecoradorVertice<Escala> decVecino = (DecoradorVertice<Escala>) vecino.getDecorator();
                
                if(!decVecino.isVisited() && esTipoValido(vecino.getData())){
                    decVecino.setParent(decActual);
                    
                    if(dfsEcologico(g, vecino, destino)){
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private static boolean esTipoValido(Escala e){
        String tipo = e.getTipo().toString();
        return tipo.equals("Parada_Occidental") || tipo.equals("Parada_Oriental") || tipo.equals("Parada_Africana") || tipo.equals("Paso_Critico") || tipo.equals("Paso_Critico_Occidental") || tipo.equals("Paso_Critico_Oriental");
    }
    
}
