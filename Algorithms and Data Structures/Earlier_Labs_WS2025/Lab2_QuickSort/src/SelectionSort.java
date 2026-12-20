import java.util.List;

public class SelectionSort extends AbstractSort {
    private Plotter plotter;

    public SelectionSort(Plotter plotter){
        this.plotter = plotter;
    }

    protected void sortAlgorithm(List<Node> data){
        int n=data.size();
        for(int i=0;i<n-1;i++){
            int min=i;
            for(int j=i+1;j<n;j++){
                if(compare(data.get(j),data.get(min))<0) min=j;
            }
            if(min!=i) swap(data,i,min);
        }
    }

    protected void onSwap(List<Node> data,int i,int j){
        if(plotter!=null) plotter.plot(data);
    }
}
