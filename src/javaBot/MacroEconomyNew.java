package javaBot;

import java.util.*;
//import java.util.List;
//import java.util.Map;

import bwapi.*;
import bwem.*;
//import bwapi.Player;
//import bwapi.UnitType;

public class MacroEconomyNew {
	
	
	private boolean allowDistanceMining = false; 	
	private int desiredMaxNumberOfWorkers = 100;
	private int desiredNumberOfWorkers = 0; 	
	private int numberOfGasGatherers = 0; 
	private int numberOfMineralGatherers = 0;
	private int numberOfIdleWorkers = 0;

	private HashMap<Integer,List<Integer>> siteIDToWorkerListMap = new HashMap<Integer,List<Integer>>();
	private HashMap<Integer,Integer> workerIDToSiteIDMap = new HashMap<Integer,Integer>();
	
	private HashMap<Integer,Integer> ownUnitIDToSiteMap = new HashMap<Integer,Integer>(); 
	
	

	

	
	public void executeBuildingOrder(Game game, GameStatus gameStatus, 
			BuildOrder buildOrder, GameMaps gameMaps, Strategy strategy) {
		Player self = game.self(); 
		
		UnitType unitInQueue = null;
		int orderPosition = -1; 
		for (int i = 0; i < buildOrder.getBuildingQueueLength(); i++) {
			unitInQueue = buildOrder.getBuildingQueue(i);
			orderPosition = i; 
			if (unitInQueue != null) {
				if (2*buildOrder.getBuildingSupply(i) <= self.supplyUsed()) {
					if(buildOrder.getAssignedWorker(i)==-1) {
						ConstructBuildings.buildBuilding(game, self, gameStatus, buildOrder, orderPosition, gameMaps, strategy);						
					}else {
						if (!game.getUnit(buildOrder.getAssignedWorker(i)).isConstructing()) {
							if (buildOrder.getAssignedTile(orderPosition)==null) {
								game.printf("Problem");
							}
							ConstructBuildings.pushWorker(game, self, buildOrder, orderPosition, gameMaps, strategy);
						}
					}

				}
			}
		}
		
		
		for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
			orderPosition = i; 
			unitInQueue = buildOrder.getUnitQueue(i);
			if (unitInQueue != null) {
				if (2*buildOrder.getUnitSupply(i) <= self.supplyUsed()) {
					ConstructUnits.constructUnit(game, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps, strategy);
				}
			}
		}
		
	}

	
	public int getDesiredNumberOfWorkers() {
		return desiredNumberOfWorkers; 
	}

	public int getWorkerNumbersMax() {
		return desiredMaxNumberOfWorkers ;
	}
	
	public int getWorkerNumbersGas() {
		return numberOfGasGatherers; 
	}
	
	public int getWorkerNumbersMinerals() {
		return numberOfMineralGatherers ;
	}

	public static boolean hasMacroEconomicValue(Unit unit) {
		UnitType unitType = unit.getType(); 
		if (unitType.isBuilding()) {
			return true; 
		}else if (unitType.isWorker()) {
			return true; 	
		}else if (unitType.isMineralField()) {
			return true; 
		}else if (unitType==UnitType.Resource_Vespene_Geyser ){
			return true; 
		}else {
			return false; 
		}
	}
	
	public boolean isDistanceMiningAllowed() {
		return allowDistanceMining;
	}

	public void maintain(Game game, GameStatus gameStatus, GameMaps gameMaps,
			BuildOrder buildOrder, Strategy strategy) {
		Site site; 
		for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
			// check own site.
			site = gameMaps.getSite(i);
			if (game.self().getID()==site.getOwner()) {
				int desiredNumberOfGasWorkers = 3*site.getNumberOfRefineries();
				int desiredNumberOfMineralWorkers = 3*site.getNumberOfMineralPatches(); 
				
				if (desiredNumberOfGasWorkers!=site.getNumberOfGasWorkers()) {
					site.setDesiredNumberOfGasWorkers(desiredNumberOfGasWorkers);
				}
				
				if (desiredNumberOfMineralWorkers!=site.getNumberOfMineralWorkers()) {
					site.setDesiredNumberOfMineralWorkers(desiredNumberOfMineralWorkers);
				}
				
				if (site.getNumberOfWorkers() != desiredNumberOfGasWorkers + desiredNumberOfMineralWorkers) {
					site.setDesiredNumberOfWorkers(desiredNumberOfGasWorkers + desiredNumberOfMineralWorkers);
				}
				
				site.maintainActivity(game, buildOrder);
				
				if (strategy.getGameStage()!="early") {
					if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries() > 0) {
						buildOrder.addToQueue(UnitType.Terran_Refinery, 0 
								, site.getSiteNumber());
					}
				}
			};
		}
		
		executeBuildingOrder(game, gameStatus, buildOrder, gameMaps, strategy);
		
		maintainSupply(game,buildOrder,gameMaps); 
	}
	

	private void maintainSupply(Game game, BuildOrder buildOrder, GameMaps gameMaps) {
		int currentSupply = Reference.checkAvailableSupply(game.self());
		int supplyDifferential = 0; 
		int addedSupply = 0;
		int neededSupply = 0; 
		UnitType unitType; 
		for (int i = 0; i <buildOrder.getBuildingQueueLength(); i++) {
			
			unitType = buildOrder.getBuildingQueue(i);
			if (unitType != null) {	
				if (unitType.supplyProvided()>0){
					//currentSupply = currentSupply + unitType.supplyProvided();
					addedSupply = addedSupply + unitType.supplyProvided(); 
				}else{
					//currentSupply = currentSupply - unitType.supplyRequired(); 
					neededSupply = neededSupply + 	unitType.supplyRequired();
				}
			}
				
		}
		supplyDifferential = currentSupply + addedSupply - neededSupply; 
		
		if (supplyDifferential < 8 && game.self().supplyTotal() > 40) {
			if (game.self().supplyTotal() + addedSupply <400) {
				buildOrder.addToQueue(UnitType.Terran_Supply_Depot, 0, gameMaps.getStartingSite());
			}	
		}
		
	}
	
	
	public void update(Game game, GameMaps gameMaps, GameStatus gameStatus, Unit unit) {
		if (hasMacroEconomicValue(unit) && unit.getPlayer()==game.self()) {
			if (unit.exists()) {
				
				int siteID = gameMaps.getUnitSiteID(unit); 
				ownUnitIDToSiteMap.put(unit.getID(),siteID);
				//System.out.println("Site Assigned: " + siteID);
				//System.out.println("UnitType: " + unit.getType());
				//if (unit.getType().isWorker()) {	
				//	gameMaps.getSite(siteID).addWorkerToSite(unit.getID());
				//}
			}else {
				ownUnitIDToSiteMap.replace(unit.getID(),null);
			}
		}
	}
}
