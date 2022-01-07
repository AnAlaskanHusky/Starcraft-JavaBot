package economy;

import java.util.*;
import javaBot.Site;
//import java.util.List;
//import java.util.Map;

import bwapi.*;
import bwem.*;
//import bwapi.Player;
//import bwapi.UnitType;
import economy.BuildOrder;
import javaBot.CodePattern;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Reference;

public class MacroEconomyNew {
	
	//private BuildOrder buildOrderNew = new BuildOrder(); 
	
	private boolean allowDistanceMining = false; 	
	private int desiredMaxNumberOfWorkers = 100;
	private int desiredGlobalNumberOfWorkers = 0; 	
	private int numberOfGasGatherers = 0; 
	private int numberOfMineralGatherers = 0;
	private int numberOfIdleWorkers = 0;
	
	int availableMinerals = 0; 
	int availableGas = 0;
	
	private List<Integer> underConstruction = new LinkedList<>(); 
	
	private HashMap<Integer,List<Integer>> siteIDToWorkerListMap = new HashMap<Integer,List<Integer>>();
	private HashMap<Integer,Integer> workerIDToSiteIDMap = new HashMap<Integer,Integer>();
	
	private HashMap<Integer,Integer> ownUnitIDToSiteMap = new HashMap<Integer,Integer>(); 	
	
	private HashMap<Integer,Integer> siteIDToDesiredNumberOfWorkers = new HashMap<Integer,Integer>();
	private HashMap<Integer,Integer> siteIDToNumberOfIdleWorkers = new HashMap<Integer,Integer>();
	private HashMap<Integer,Integer> siteIDToNumberOfMineralWorkers = new HashMap<Integer,Integer>();
	private HashMap<Integer,Integer> siteIDToNumberOfGasWorkers = new HashMap<Integer,Integer>();
	private HashMap<Integer,Integer> siteIDToNumberOfMiscWorkers = new HashMap<Integer,Integer>();
	
	public void executeBuildingOrder(Game game, GameStatus gameStatus, 
			BuildOrder buildOrder, GameMaps gameMaps, boolean expansionStatus) {
		Player self = game.self(); 
		
		availableMinerals = game.self().minerals();
		availableGas = game.self().gas();
		UnitType unitInQueue = null;
		int orderPosition = -1; 
		for (int i = 0; i < buildOrder.getBuildingQueueLength(); i++) {
			unitInQueue = buildOrder.getBuildingQueue(i);
			orderPosition = i; 
			if (unitInQueue != null) {
				if (2*buildOrder.getBuildingSupply(i) <= self.supplyUsed()) {
					if(buildOrder.getAssignedWorker(i)==-1) {
						ConstructBuildings.buildBuilding(game, self, gameStatus, buildOrder, orderPosition, gameMaps, expansionStatus);
						if(!buildOrder.isBuildingUnderConstruction(i)) {
							availableMinerals = availableMinerals - unitInQueue.mineralPrice(); 
							availableGas = availableGas - unitInQueue.gasPrice();
						}
					}else {
						if (!game.getUnit(buildOrder.getAssignedWorker(i)).isConstructing()) {
							if (buildOrder.getAssignedTile(orderPosition)==null) {
								game.printf("Problem");
							}
							ConstructBuildings.pushWorkerToBuild(game, self, buildOrder, orderPosition, gameMaps, expansionStatus);
						}
					}

				}
			}
		}
				
		for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
			orderPosition = i; 
			unitInQueue = buildOrder.getUnitQueue(i);
			if (unitInQueue != null) {
				if(availableMinerals >= unitInQueue.mineralPrice() && availableGas >= unitInQueue.gasPrice()) {
					if (2*buildOrder.getUnitSupply(i) <= self.supplyUsed()) {
						ConstructUnits.constructUnit(game, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps, expansionStatus);
						
						if(!buildOrder.isUnitUnderConstruction(i)) {
							availableMinerals = availableMinerals - unitInQueue.mineralPrice(); 
							availableGas = availableGas - unitInQueue.gasPrice();
						}
					}
				}
			}
		}
		
		for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
			orderPosition = i; 
			unitInQueue = buildOrder.getUnitQueue(i);
			if (unitInQueue != null) {
				if(availableMinerals >= unitInQueue.mineralPrice() && availableGas >= unitInQueue.gasPrice()) {
					if (2*buildOrder.getUnitSupply(i) <= self.supplyUsed()) {
						ConstructUnits.constructUnit(game, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps, expansionStatus);
						availableMinerals = availableMinerals - unitInQueue.mineralPrice(); 
						availableGas = availableGas - unitInQueue.gasPrice();
					}
				}
			}
		}
		
		TechType abilityInQueue; 
		for (int i = 0; i < buildOrder.getAbilityQueueLength(); i++) {
			orderPosition = i;
			abilityInQueue = buildOrder.getAbilityQueue(i); 
			if (abilityInQueue != null) {
				if(availableMinerals >= abilityInQueue.mineralPrice() && 
						availableGas >= abilityInQueue.gasPrice()) {
					if (2*buildOrder.getAbilitySupply(i) <= self.supplyUsed()) {
						
						availableMinerals = availableMinerals - abilityInQueue.mineralPrice(); 
						availableGas = availableGas - abilityInQueue.gasPrice();
					}
				}
			}
		}
		
		UpgradeType upgradeInQueue; 
		for (int i = 0; i < buildOrder.getUpgradeQueueLength(); i++) {
			orderPosition = i;
			upgradeInQueue = buildOrder.getUpgradeQueue(i);
			if (upgradeInQueue != null) {
				if(availableMinerals >= upgradeInQueue.mineralPrice() && 
						availableGas >= upgradeInQueue.gasPrice()) {
					if (2*buildOrder.getAbilitySupply(i) <= self.supplyUsed()) {
						
						availableMinerals = availableMinerals - upgradeInQueue.mineralPrice(); 
						availableGas = availableGas - upgradeInQueue.gasPrice();
					}
				}
			}
		}
		
	}

	public int getAvailableGas(){
		return availableGas; 
	}
	
	public int getAvailableMinerals(){
		return availableMinerals; 
	}
	
	public int getDesiredNumberOfWorkers() {
		return desiredGlobalNumberOfWorkers; 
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
	
	public void initialize(GameMaps gameMaps) {
		
		int siteNumber;
		Site site; 
		for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
			site = gameMaps.getSite(i);
			siteNumber = site.getSiteNumber();
			siteIDToDesiredNumberOfWorkers.put(siteNumber,0);
			siteIDToNumberOfIdleWorkers.put(siteNumber,0);
			siteIDToNumberOfMineralWorkers.put(siteNumber,0); 
			siteIDToNumberOfGasWorkers.put(siteNumber,0); 
			siteIDToNumberOfMiscWorkers.put(siteNumber,0); 
		}
		
	}
	
	public boolean isDistanceMiningAllowed() {
		return allowDistanceMining;
	}

	public void maintain(Game game, GameStatus gameStatus, GameMaps gameMaps,
			BuildOrder buildOrder, boolean expansionStatus, String gameStage) {
		Site site;
		int siteNumber; 
		numberOfIdleWorkers = 0; 
		desiredGlobalNumberOfWorkers = 0; 
		for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
			// check own site.
			site = gameMaps.getSite(i);
			if (game.self().getID()==site.getOwnerID()) {
				
				siteNumber = site.getSiteNumber();
				// remove
				
				// end remove
				
				numberOfIdleWorkers = numberOfIdleWorkers + site.getNumberOfIdleWorkers();
				siteIDToNumberOfIdleWorkers.replace(siteNumber,site.getNumberOfIdleWorkers());
				
				 
				siteIDToNumberOfMineralWorkers.replace(siteNumber,site.getNumberOfMineralWorkers());
				siteIDToNumberOfGasWorkers.replace(siteNumber,site.numberOfGasWorkers());
				
				// move to "update"
				siteIDToDesiredNumberOfWorkers.replace(siteNumber, site.getDesiredNumberOfWorkers());
				//siteIDToNumberOfMiscWorkers.replace(siteNumber,); 
				
				int desiredNumberOfGasWorkers = 3*site.getNumberOfRefineries();
				int desiredNumberOfMineralWorkers = 3*site.getNumberOfMineralPatches(); 
				
				if (desiredNumberOfGasWorkers!=site.getDesiredNumberOfGasWorkers()) {
					site.setDesiredNumberOfGasWorkers(desiredNumberOfGasWorkers);
				}
				
				if (desiredNumberOfMineralWorkers!=site.getDesiredNumberOfMineralWorkers()) {
					site.setDesiredNumberOfMineralWorkers(desiredNumberOfMineralWorkers);
				}
				
				if (site.getNumberOfWorkers() != desiredNumberOfGasWorkers + desiredNumberOfMineralWorkers) {
					site.setDesiredNumberOfWorkers(desiredNumberOfGasWorkers + desiredNumberOfMineralWorkers);
				}

				desiredGlobalNumberOfWorkers = desiredGlobalNumberOfWorkers + site.getDesiredNumberOfWorkers(); 
				if(desiredGlobalNumberOfWorkers > desiredMaxNumberOfWorkers) {
					desiredGlobalNumberOfWorkers = desiredMaxNumberOfWorkers;
				}
				
				site.maintainActivity(game, gameStatus, buildOrder);
				
				if (gameStage!="early") {
					if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries() > 0) {
						// total number of refineries? 
						buildOrder.addToQueue(UnitType.Terran_Refinery, 0 
								, site.getSiteNumber());
						
					}
					
					
					if (site.getNumberOfMineralPatches()<3) {
						if(gameMaps.numberOfExploredNeutralSites(game)>0) {
							if (!buildOrder.inBuildingQueue(UnitType.Terran_Command_Center)) {
								buildOrder.addToQueue(UnitType.Terran_Command_Center, 0, gameMaps.getStartingSite());								
							}
						}
					}
					
				}
			}
		}
		
		executeBuildingOrder(game, gameStatus, buildOrder, gameMaps, expansionStatus);
		maintainWorkerCount(game, buildOrder, gameMaps, gameStatus);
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
				}
			}
			unitType = buildOrder.getUnitQueue(i); 
			if(unitType != null) {
				if(unitType.supplyRequired()>0) {
					//currentSupply = currentSupply - unitType.supplyRequired(); 
					neededSupply = neededSupply + unitType.supplyRequired();
				}
			}
				
		}
		supplyDifferential = currentSupply + addedSupply - neededSupply; 
		
		if (supplyDifferential < 12 && game.self().supplyTotal() > 40) {
			int waitingTime = nearestConstructionCompletion(game, UnitType.Terran_Command_Center);
			int waitingTime2 = nearestConstructionCompletion(game, UnitType.Terran_Supply_Depot);
			
			if(waitingTime2 < waitingTime) {
				waitingTime = waitingTime2; 
			}
			
			if (waitingTime > UnitType.Terran_Supply_Depot.buildTime()) {		
				if (game.self().supplyTotal() + addedSupply < 400) {		
					if(!buildOrder.inBuildingQueue(UnitType.Terran_Supply_Depot)) {
						buildOrder.addToQueue(UnitType.Terran_Supply_Depot, 0, gameMaps.getStartingSite());
					}
				}
			}
		}
		
		
		
	}
	
	
	private void maintainWorkerCount(Game game, BuildOrder buildOrder, GameMaps gameMaps,
			GameStatus gameStatus) {
		Site site1;
		Site site2;
		boolean resolved = false; 
		
		
		// count workers being built
		int workersInTraining = buildOrder.numberOfUnitQueued(UnitType.Terran_SCV); 		
		int numOfAdditionalWorkersNeeded = 0; 
		int numOfWorkersToReassign = 0;
		//int workerID; 
		int newTrainingRequests = 0; 
		
		for (int i = 0; i < gameMaps.getNumberOfSites() - 1; i++) {
			site1 = gameMaps.getSite(i);
			if (site1.getOwnerID()==game.self().getID()) {
				numOfAdditionalWorkersNeeded = site1.getDesiredNumberOfWorkers() - site1.getNumberOfWorkers();  
				// pull workers from other places				
				if (numOfAdditionalWorkersNeeded > 0) {
					for (int j = i + 1; j < gameMaps.getNumberOfSites(); j++) {
						site2 = gameMaps.getSite(j);
						if (site2.getOwnerID()==game.self().getID()) {
							if(site2.getNumberOfIdleWorkers()>0) {
								for (int workerID : site2.idleWorkersList()) {
								//for (int k = 0; k < site2.idleWorkersList().size(); k++) {
									if (numOfAdditionalWorkersNeeded>0) {
										//workerID = k;
										site2.unassignWorkerFromSite(game.getUnit(workerID));
										site1.assignWorkerToSite(workerID);
										//game.getUnit(workerID).move(new Position(site1.getLocation())); 
										numOfAdditionalWorkersNeeded = numOfAdditionalWorkersNeeded - 1;
									}else {
										break; 
									}
								}
							}
						}
					}
					
					
								
					continue; 
				}				
				
				// push workers to places 
				numOfWorkersToReassign = site1.getNumberOfIdleWorkers();  
				
				for (int j = i + 1; j < gameMaps.getNumberOfSites(); j++) {
					if (numOfWorkersToReassign > 0) {
						site2 = gameMaps.getSite(j);
						if (site2.getOwnerID()==game.self().getID()) {
							numOfAdditionalWorkersNeeded = site2.getDesiredNumberOfWorkers() - site2.getNumberOfWorkers();
							//for (int k = 0; k < site1.idleWorkersList().size(); k++) {
							if (numOfWorkersToReassign>0) {
								for (int workerID : site1.idleWorkersList()) {
									if (numOfAdditionalWorkersNeeded>0) { //&& numOfWorkersToReassign>0) {
										//workerID = k;
										site1.unassignWorkerFromSite(game.getUnit(workerID));
										numOfWorkersToReassign = numOfWorkersToReassign - 1; 
										site2.assignWorkerToSite(workerID);
										//game.getUnit(workerID).move(new Position(site2.getLocation()));
										numOfAdditionalWorkersNeeded = numOfAdditionalWorkersNeeded - 1;
									}else {
										break; 
									}
									
								}
							}
						}
					}else {
						break; 
					}
				}
				
			}
		}
		
		/*
		System.out.println("Desired: " + desiredGlobalNumberOfWorkers); 
		System.out.println("Idle: " + numberOfIdleWorkers); 
		System.out.println("Number of Workers: " + gameStatus.getWorkerNumbers());
		System.out.println("Number in Training: " + workersInTraining);
		System.out.println("New Training Requests: " + newTrainingRequests);
		*/
		int numOfGlobalAdditionalWorkersNeeded = desiredGlobalNumberOfWorkers - 
				(gameStatus.getWorkerNumbers() + workersInTraining + newTrainingRequests); 
		if (numOfGlobalAdditionalWorkersNeeded > 0) {
			for (int j = 0; j < numOfGlobalAdditionalWorkersNeeded; j++) {
				buildOrder.addToUnitQueue(UnitType.Terran_SCV, 0);
				//newTrainingRequests = newTrainingRequests + 1; 
			}
		}		
		
		
		
	}
	
	private int nearestConstructionCompletion(Game game, UnitType unitType) {
		int minimumTime = Integer.MAX_VALUE;
		Unit building; 
		for (int i = 0; i < underConstruction.size(); i++) {
			building = game.getUnit(underConstruction.get(i));	
			if(building.getType()==unitType){
				if (building.getRemainingBuildTime() < minimumTime){
					minimumTime = building.getRemainingBuildTime();
				}
			}
		}
		return minimumTime; 
	}
	
	public int numberOfIdleWorkers() {
		return numberOfIdleWorkers;
	}
	
	public void setWorkerNumbersMax(int val) {
		desiredMaxNumberOfWorkers = val;
	}
	
	public void update(Game game, GameMaps gameMaps, GameStatus gameStatus, BuildOrder buildOrder,
			Unit unit) {
		if (hasMacroEconomicValue(unit) && unit.getPlayer()==game.self()) {
			if (unit.exists()) {
				
				int siteID = gameMaps.getUnitSiteID(unit);
				if (siteID == -1) {
					siteID = gameMaps.findNearestSite(unit);
				}
				ownUnitIDToSiteMap.put(unit.getID(),siteID);
				
				//System.out.println(unit.getID() + " assigned Site " + siteID);
				
				//System.out.println("Site Assigned: " + siteID);
				//System.out.println("UnitType: " + unit.getType());
				//if (unit.getType().isWorker()) {	
				//	gameMaps.getSite(siteID).addWorkerToSite(unit.getID());
				//}
			}else {
				ownUnitIDToSiteMap.replace(unit.getID(),null);
			}
		}
		
		//if (unit.getType().supplyRequired()>0) {
		//	maintainSupply(game,buildOrder,gameMaps);
		//}
	}
	
	public void updateUnderConstruction(Unit unit) {
		
		if(unit.getType().isBuilding()) {
			if(unit.isBeingConstructed()) {
				underConstruction.add(unit.getID());
			}else if (unit.isCompleted()) {
				CodePattern.removeIntFromList(underConstruction, unit.getID());
			}
		}
	}
	

}
