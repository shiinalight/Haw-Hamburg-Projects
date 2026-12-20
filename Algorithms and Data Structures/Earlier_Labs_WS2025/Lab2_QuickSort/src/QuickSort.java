import java.util.List;
import java.util.Random;

public class QuickSort extends AbstractSort {
    private MedianStrategy medianStrategy;
    private Random random = new Random();
    private Plotter plotter;

    public QuickSort(Plotter plotter, MedianStrategy medianStrategy){
        this.plotter = plotter;
        this.medianStrategy = medianStrategy;
    }

    protected void sortAlgorithm(List<Node> data){
        quickSort(data,0,data.size()-1);
    }

    private void quickSort(List<Node> data, int start, int end){
        if(start < end){
            int medianKey = getMedianKey(data,start,end);
            int[] bounds = moveTowards(data,start,end,medianKey);
            quickSort(data,start,bounds[0]);
            quickSort(data,bounds[1],end);
        }
    }

    private int[] moveTowards(List<Node> data, int start, int end, int medianKey){
        int r=start, l=end;
        do{
            while(compareKeyToPivot(data.get(r),medianKey)<0) r++;
            while(compareKeyToPivot(data.get(l),medianKey)>0) l--;
            if(r<=l){
                swap(data,r,l);
                r++; l--;
            }
        }while(r<=l);
        return new int[]{l,r};
    }

    private int getMedianKey(List<Node> data, int start, int end){
        switch(medianStrategy){
            case FIRST_ELEMENT: return data.get(start).getKey();
            case RANDOM_ELEMENT: return data.get(start+random.nextInt(end-start+1)).getKey();
            case MIDDLE_OF_THREE:
            default:
                int mid=(start+end)/2;
                int a=data.get(start).getKey();
                int b=data.get(mid).getKey();
                int c=data.get(end).getKey();
                return middle(a,b,c);
        }
    }

    private int middle(int a,int b,int c){
        if((a<=b&&b<=c)||(c<=b&&b<=a)) return b;
        if((b<=a&&a<=c)||(c<=a&&a<=b)) return a;
        return c;
    }

    protected void onSwap(List<Node> data,int i,int j){
        if(plotter!=null) plotter.plot(data);
    }
}
