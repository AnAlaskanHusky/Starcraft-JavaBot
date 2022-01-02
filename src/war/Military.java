package war;

import java.util.*;
import javaBot.BuildOrder;
import bwapi.*;

public class Military {

	private HashMap<UnitType,Integer> unitTypeToUnitCountMap = new HashMap<UnitType,Integer>();
	
	public void initialize(Game game) {

		for (UnitType unitType : UnitType.values()) {
			if (unitType.height()>=3) {
				if (!unitType.isBuilding()) {
					if (!unitType.isWorker()) {
						unitTypeToUnitCountMap.put(unitType, 0);
						System.out.println(unitType);
					}
				}
			}
			 
		}
	}
	
	public void maintainUnitProduction(BuildOrder buildOrder) {
		
	}
	
	public void update(Unit unit) {
		int unitCount = unitTypeToUnitCountMap.get(unit.getType()); 
		if (unit.exists()){
			unitCount = unitCount + 1; 
		}else {
			unitCount = unitCount - 1; 
		}
		unitTypeToUnitCountMap.replace(unit.getType(), unitCount); 
	}
}
