package sorting_algo;

public class Sort {
	private Dequeue input;
	private Dequeue temp = new Dequeue();
	private Dequeue sorted = new Dequeue();
	
	public Sort(Dequeue input){
		this.input = input;
	}
	
	public void moveTemptoInput() {
		while(!temp.isEmpty()) {
			input.insertToEnd(temp.deleteFirstElem());
		}
	}
	
	public int findMin(){
		int min = Integer.MAX_VALUE;
		while(!(input.isEmpty())) {
			int deleted = input.deleteFirstElem();
			if(deleted < min) {
				min = deleted;
			}
			temp.insertToEnd(deleted);
		}
		
		moveTemptoInput();
		return min;
	}
	
	public void removeMin(int min) {
		while(!input.isEmpty()) {
			int value = input.deleteFirstElem();
			if(value == min ) {
				sorted.insertToEnd(value);
			}                                     
			else {
				temp.insertToEnd(value);
			}
		}
		
		moveTemptoInput();
	}
	
	public void sort() {
		while(!input.isEmpty()) {
			int min = findMin();
			removeMin(min);
		}
	}
	
	public void printSorted(){
		System.out.print("Sorted Deque:  ");
		sorted.print();
	}

}
