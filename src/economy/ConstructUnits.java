package economy;

import java.util.*;

import bwapi.*;
import economy.BuildOrder;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Reference;

public class ConstructUnits {
	
	
	public static void constructUnit(Game game, GameStatus gameStatus, 
			BuildOrder buildOrder, UnitType unitType, int orderPosition, GameMaps gameMaps, 
			boolean expansionStatus) {
		
		if (Reference.checkResourceAvailability(game.self(), unitType)) {
			if (unitType.isBuilding()) {
				ConstructBuildings.buildBuilding(game, game.self(), gameStatus, buildOrder, orderPosition, gameMaps, expansionStatus);
			}else {
				// find relevant building
				List<Integer> buildingList = gameStatus.getUnitTrainingBuildings(unitType);
				for (int unitID : buildingList) {
					if (!game.getUnit(unitID).isTraining()) {
						game.getUnit(unitID).train(unitType);
						buildOrder.addToUnitFacility(orderPosition, unitID); 
						break;
					}
				}
				
				
				
			}
		}
	}
}
