package practica4_eda;
import graphsDS_ESI_UCLM_v2.Decorator;

public class DecoradorVertice<V> extends Decorator{
	private boolean visited;
	private DecoradorVertice parent;

	public DecoradorVertice(V data) {
		super(data);
		visited=false;
    	parent=null;
	}

	public boolean isVisited() {
		return visited;
	}

	public void setVisited(boolean visited) {
		this.visited = visited;
	}

	public DecoradorVertice getParent() {
		return parent;
	}

	public void setParent(DecoradorVertice parent) {
		this.parent = parent;
	}
	
	@Override 
	public String toString() { 
		return "visited="+visited; 
	}
}