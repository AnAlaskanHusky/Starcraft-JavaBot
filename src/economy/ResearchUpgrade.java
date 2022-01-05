package economy;

import bwapi.*; 
import javaBot.GameStatus;

public class ResearchUpgrade {
	public static void executeUpgrade(Game game, GameStatus gameStatus, UpgradeType upgradeType) {		
		UnitType buildingType = upgradeType.whatUpgrades();
		if(gameStatus.getUnitTypeList(buildingType).size()>0) {
			int buildingID = gameStatus.getUnitTypeList(buildingType).get(0);
			if(game.getUnit(buildingID).canUpgrade(upgradeType)) {
				if (game.self().minerals() >= upgradeType.mineralPrice()) {
					if (game.self().gas() >= upgradeType.gasPrice()) {
						game.getUnit(buildingID).upgrade(upgradeType);		
					}
				}
			}		
		}
	}
	
	public static void executeAbilityResearch(Game game, GameStatus gameStatus, TechType ability) {
		UnitType buildingType = ability.whatResearches();
		if(gameStatus.getUnitTypeList(buildingType).size()>0) {
			int buildingID = gameStatus.getUnitTypeList(buildingType).get(0);
			if(game.getUnit(buildingID).canResearch(ability)) {
				if (game.self().minerals() >= ability.mineralPrice()) {
					if (game.self().gas() >= ability.gasPrice()) {
						game.getUnit(buildingID).research(ability);
					}
				}
			}
		}
	}

}
