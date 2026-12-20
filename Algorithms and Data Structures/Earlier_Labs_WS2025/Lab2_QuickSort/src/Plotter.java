import java.util.*; 
import worksheet1.GraphPanel; // expecting Lab1 project on build path

public class Plotter {
    private final GraphPanel graph;
    public Plotter(GraphPanel g){this.graph=g;}
    public void plot(List<Node> data){
        List<Double> vals=new ArrayList<>();
        for(Node n:data) vals.add((double)n.getKey());
        graph.setHistogramData(vals);
        graph.toggleHistogram();
    }
}