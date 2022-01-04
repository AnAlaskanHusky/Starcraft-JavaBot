package economy;

import bwapi.*; 
import javaBot.GameStatus;

public class ResearchUpgrade {
	public static void executeUpgrade(Game game, GameStatus gameStatus, UpgradeType upgradeType) {
		UnitType buildingType =upgradeType.whatUpgrades();
		int buildingID = gameStatus.getUnitTypeList(buildingType).get(0);
		if(game.getUnit(buildingID).canUpgrade(upgradeType)) {
			game.getUnit(buildingID).upgrade(upgradeType);			
		}		
	}
	
	public static void executeResearch(Game game, GameStatus gameStatus, TechType tech) {
		UnitType buildingType =tech.whatResearches();
		int buildingID = gameStatus.getUnitTypeList(buildingType).get(0);
		if(game.getUnit(buildingID).canResearch(tech)) {
			game.getUnit(buildingID).research(tech);			
		}
		
	}

}
