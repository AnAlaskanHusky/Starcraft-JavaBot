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
	
	private HashMap<Integer,Integer> unitIDToSiteMap = new HashMap<Integer,Integer>(); 
	private HashMap<Integer,Integer> ownUnitIDToSiteMap = new HashMap<Integer,Integer>(); 
	
	
	private void assignSite(Game game, GameMaps gameMaps, Unit unit) {
		// very crude heuristic 
		int siteID = closestSite(gameMaps, unit);
		unitIDToSiteMap.put(unit.getID(),siteID);
		if (unit.getPlayer()==game.self()){
			ownUnitIDToSiteMap.put(unit.getID(),siteID); 
		}
	}
	

	
	private int closestSite(GameMaps gameMaps, Unit unit) {
		List<Base> baseList = gameMaps.getBWMap().getBases();
		int minDistance = Integer.MAX_VALUE; 
		int distance;
		Base nearestBase = null; 
		for (Base base : baseList) {
			
			distance = Reference.getTileDistance(base.getLocation(), unit.getTilePosition());
			if (distance < minDistance) {
				nearestBase = base; 
				minDistance = distance; 
			}
			
		}
		return gameMaps.getSiteID(nearestBase.getLocation()); 		
	}
	
	public void executeBuildOrder(Game game, GameStatus gameStatus, 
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
					ConstructUnits.constructUnit(game, self, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps, strategy);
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

	public boolean isDistanceMiningAllowed() {
		return allowDistanceMining;
	}

	public void maintain(Game game, GameStatus gameStatus, GameMaps gameMaps,
			BuildOrder buildOrder, Strategy strategy) {
		for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
			// check own site. 
			if (game.self().getID()==gameMaps.getSite(i).getOwner()) {
				
			};
		}
		
		executeBuildOrder(game, gameStatus, buildOrder, gameMaps, strategy);
	}
	
	private boolean meetsSiteTrackingCriteria(Unit unit) {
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
	
	public void update(Game game, GameMaps gameMaps, GameStatus gameStatus, Unit unit) {
		if (unit.exists()) {
			if (meetsSiteTrackingCriteria(unit)) {				
				assignSite(game, gameMaps, unit);
				int siteID = unitIDToSiteMap.get(unit.getID()); 
				Site site = gameMaps.getSite(siteID);
				site.update(game, unit);				
			}			
		}else {
			int siteID = unitIDToSiteMap.get(unit.getID()); 
			Site site = gameMaps.getSite(siteID);
			site.update(game, unit);
		}
	}
}
