package util;

public class WeightedGraph {

    private int[][] edges; // adjacency matrix
    private Object[] point;

    public WeightedGraph(int n) {
        edges = new int[n][n];
        point = new Object[n];
    }

    public int size() {
        return point.length;
    }

    public void setLabel(int vertex, Object label) {
        point[vertex] = label;
    }

    public int getVertex(Object value){
        int temp = 0;
        for (int i=0; i<size();i++){
            if (getLabel(i).equals(value)){
                temp=i;
            }
        }
        return temp;
    }

    public Object getLabel(int vertex) {
        return point[vertex];
    }
    public void addEdge(int from, int to, int distance) {
        edges[from][to] = distance;
    }
    public int getWeight(int from, int to) {// get distance between two point
        return edges[from][to];
    }
    public int[] neighbors(int vertex) {
        int index = 0;
        for (int i = 0; i < edges[vertex].length; i++) {
            if (edges[vertex][i] > 0)
                index++;
        }
        final int[] back = new int[index];
        index = 0;
        for (int i = 0; i < edges[vertex].length; i++) {
            if (edges[vertex][i] > 0)
                back[index++] = i;
        }
        return back;
    }
}