import java.util.List;

public abstract class AbstractSort {
    protected long comparisons, swaps;
    public final void start(List<Node> data){
        comparisons=0;swaps=0;
        if(data==null||data.size()<2) return;
        sortAlgorithm(data);
    }
    protected abstract void sortAlgorithm(List<Node> data);
    protected void swap(List<Node> data,int i,int j){
        if(i==j)return;
        Node t=data.get(i);
        data.set(i,data.get(j));
        data.set(j,t);
        swaps++;
        onSwap(data,i,j);
    }
    protected void onSwap(List<Node> data,int i,int j){}
    protected int compare(Node a,Node b){comparisons++;return Integer.compare(a.getKey(),b.getKey());}
    protected int compareKeyToPivot(Node a,int p){comparisons++;return Integer.compare(a.getKey(),p);}
    public long getComparisons(){return comparisons;}
    public long getSwaps(){return swaps;}
}