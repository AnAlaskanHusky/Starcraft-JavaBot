package war;

import bwapi.*;
import java.util.*; 
import javaBot.CodePattern;
import javaBot.GameMaps;

public class Army {
	List<Integer> unitList = new LinkedList<Integer>();
		
	
	public void assign(int unitID){
		unitList.add(unitID);
	}
	
	public void attack(Game game, GameMaps gameMaps, int siteID) {
		Unit unit;
		TilePosition tilePosition = gameMaps.getSite(siteID).getLocation();
		TilePosition attackSpot = new TilePosition(tilePosition.getX()-2,tilePosition.getY()+2);
		for (int i = 0; i < unitList.size(); i++) {
			unit = game.getUnit(unitList.get(i));
			if(unit.canAttack()) {
				 unit.attack(new Position(attackSpot)); 
			}else {
				unit.move(new Position(attackSpot));
			}
		}
	}
	
	protected int getStrength() {
		return unitList.size(); 
	}
	
	public void unassign(int unitID) {
		CodePattern.removeIntFromList(unitList, unitID); 
	}
}
