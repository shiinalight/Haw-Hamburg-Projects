package binaryTree;

public class BinaryTree {
	private Node root;
	
	public BinaryTree() {
		root = null;
		

	}
	
	public Boolean empty() {
		return root ==null;
	}
	
	public void add(int data) {
		Node newNode = new Node (data);
		
		if ( empty( )) {
			root = newNode;
			
		} else {
			add(newNode, root);
		}
			Node current = root;
			while(current.getLeft() != null) {
				current = current.getLeft();
			root.addLeft(newNode);
		}
			
			private void add(int data, Node current) {
				if (newNode.getdata() < currrent.getData()) {
					if (current.getLeft == null) {
						current.addLeft(newNode);
					}
				
				}else {
					add(newNode, current.getleft());
					
				}
				else { //right branch
					if (current.getRight() == null) {
						current.addRight(newNode);
						else {
							add(newNode, current.getRight());
						}
					}
				}
				
			public void print() {
				print( root );
				
				
			}
			
			privtae void print(Node current) {
				if (current != null) {
			     system.out.print("current:' +curretn.getData()");
			     if (current.getLeft() != null) {
			     system.out.print("left:' +curretn.getLeft.getData()");
			     
			     if (current.getRight() != null) {
			     system.out.print("right:' +curretn.getRight.getData()");
				}
				print(current.getLeft());
				print(current.getRight());
			}
		
			public void print() {
				System.out.printIn("Print Tree: ");
				Node current = root;
				while( current!= null) {
					System.out.print (current.getData()+" ");
					current
				}
			}
			
				
			}
	}

}
