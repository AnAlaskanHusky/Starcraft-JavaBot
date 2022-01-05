package war;

import java.util.*;
import economy.BuildOrder;
import javaBot.GameMaps;
import javaBot.GameStatus;
import bwapi.*;

public class Military {
	private Map<UnitType,Integer> unitTypeToDesiredCountMap = new HashMap<UnitType,Integer>();
	private Map<UnitType,Integer> unitTypeToUnitCountMap = new HashMap<UnitType,Integer>();
	private Army army = new Army(); 
	

	public void attack(Game game, GameMaps gameMaps, GameStatus gameStatus, int siteID) {
		army.attack(game, gameMaps, siteID);
	}
	
	public void execute(Game game, GameMaps gameMaps, GameStatus gameStatus, BuildOrder buildOrder) {
		
	}
	
	public int getDesiredUnitTypeCount(UnitType unitType) {
		return unitTypeToDesiredCountMap.get(unitType); 
	}
	
	protected int getArmySize(int armyNumber) {
		return army.getStrength(); 
	}
	
	public int getUnitTypeCount(UnitType unitType) {
		return unitTypeToUnitCountMap.get(unitType); 
	}
	
	public void initialize(Game game) {

		for (UnitType unitType : UnitType.values()) {
			if (unitType.height()>=3) {
				if (!unitType.isBuilding()) {
					if (!unitType.isWorker()) {
						unitTypeToUnitCountMap.put(unitType, 0);
						unitTypeToDesiredCountMap.put(unitType, 0);
						System.out.println(unitType);
					}
				}
			}
			 
		}
	}
	
	public void maintainUnitProduction(BuildOrder buildOrder) {
		int desiredNumberOfUnit;
		int actualNumberOfUnit; 
		int unitQueued; 
		for (Map.Entry<UnitType, Integer> set : unitTypeToDesiredCountMap.entrySet()) {
			desiredNumberOfUnit = set.getValue();
			actualNumberOfUnit = unitTypeToUnitCountMap.get(set.getKey());
			unitQueued = buildOrder.numberOfUnitQueued(set.getKey());
			while (actualNumberOfUnit + unitQueued < desiredNumberOfUnit) {
				 buildOrder.addToUnitQueue(set.getKey(), 0);
				 unitQueued = unitQueued + 1; 
			}		
		}
	}
	
	public void setDesiredUnitTypeCount(UnitType unitType, int count) {
		unitTypeToDesiredCountMap.replace(unitType, count); 
	}
	
	public void update(Unit unit) {
		if (unitTypeToUnitCountMap.containsKey(unit.getType())){
			int unitCount = unitTypeToUnitCountMap.get(unit.getType()); 
			if (unit.exists()){
				unitCount = unitCount + 1; 
				army.assign(unit.getID());
			}else {
				unitCount = unitCount - 1; 
				army.unassign(unit.getID());
			}
			unitTypeToUnitCountMap.replace(unit.getType(), unitCount);
		}
		
	}
}
