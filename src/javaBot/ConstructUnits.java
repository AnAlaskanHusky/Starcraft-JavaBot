package javaBot;

import java.util.*;

import bwapi.*;

public class ConstructUnits {
	
	
	public static void constructUnit(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, UnitType unitType, int orderPosition, GameMaps gameMaps, 
			Strategy strategy) {
		
		if (Reference.checkResourceAvailability(self, unitType)) {
			if (unitType.isBuilding()) {
				ConstructBuildings.buildBuilding(game, self, gameStatus, buildOrder, orderPosition, gameMaps, strategy);
			}else {
				// find relevant building
				List<Integer> buildingList = gameStatus.getUnitTrainingBuildings(unitType);
				for (int unitID : buildingList) {
					if (!game.getUnit(unitID).isTraining()) {
						game.getUnit(unitID).train(unitType);
						break;
					}
				}
				
				
				
			}
		}
	}
}
