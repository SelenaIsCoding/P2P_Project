package util;

public class Dijkstra {
    public static int[] dijkstra(WeightedGraph G, int s) {
        final int[] before = new int[G.size()];
        final int[] after = new int[G.size()];
        final boolean[] visited = new boolean[G.size()];

        for (int i = 0; i < before.length; i++) {
            before[i] = Integer.MAX_VALUE;
        }
        before[s] = 0;

        for (int i = 0; i < before.length; i++) {
            final int next = minVertex(before, visited);
            visited[next] = true;

            final int[] n = G.neighbors(next);
            for (int j = 0; j < n.length; j++) {
                final int v = n[j];
                final int d = before[next] + G.getWeight(next, v);
                if (before[v] > d) {
                    before[v] = d;
                    after[v] = next;
                }
            }
        }
        return after;
    }

    // find the min vertex
    private static int minVertex(int[] before, boolean[] booleans) {
        int x = Integer.MAX_VALUE;
        int y = -1;
        for (int i = 0; i < before.length; i++) {
            if (!booleans[i] && before[i] < x) {
                y = i;
                x = before[i];
            }
        }
        return y;
    }

    public static int printPath(WeightedGraph G, int[] after, int s, int e) {
        final java.util.ArrayList path = new java.util.ArrayList();
        int temp=0;
        int x = e;
        while (x != s) {
            path.add( G.getLabel(x));
            x = after[x];
        }
        path.add( G.getLabel(s));
        for (int i = 0; i<path.size()-1;i++){
            int from = G.getVertex(path.get(i));
            int to =G.getVertex(path.get(i+1));
            temp = G.getWeight(to,from)+temp;
            // find the length of path by using the from and to vertex
        }
        return temp; // return the shortest path
    }
}