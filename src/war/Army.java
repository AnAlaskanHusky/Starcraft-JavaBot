package war;

import java.util.*; 
import javaBot.CodePattern;

public class Army {
	List<Integer> unitList = new LinkedList<Integer>();
		
	
	public void assign(int unitID){
		unitList.add(unitID);
	}
	
	public void attack(int siteID) {
		
	}
	
	public void unassign(int unitID) {
		CodePattern.removeIntFromList(unitList, unitID); 
	}
}
