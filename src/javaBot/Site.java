package javaBot;

import bwapi.*;
import java.util.*;

import botMath.IntMath;
import economy.BuildOrder;

public class Site {
	
	// metaData
	private int ownerPlayerID = -1; 
	private TilePosition location = null; 
	private Region region = null; 
	private int siteNumber = -1; 
	boolean explored = false; 
	private boolean walkable = true; 
	
	// resources and workers
	private Set<Integer> gasGeysers = new HashSet<Integer>();
	private int refineries = 0; 
	private int gasReserves = 0; 
	private Set<Integer> mineralPatches = new HashSet<Integer>();
	private int mineralReserves = 0;
	
	private Set<Integer> workersList =  new HashSet<Integer>();
	private Set<Integer> idleWorkersList =  new HashSet<Integer>();
	//private int numberOfGasWorkers = 0;
	private int numberOfMineralWorkers = 0;
	
	private int desiredNumberOfWorkers = 0; 
	private int desiredNumberOfGasWorkers = 0;
	private int desiredNumberOfMineralWorkers = 0;
	
	
	// infrastructure
	private Set<Integer> listOfOwnBuildings = new HashSet<Integer>();
	private Set<Integer> listOfAllyBuildings = new HashSet<Integer>();
	private Set<Integer> listOfEnemyBuildings = new HashSet<Integer>();

	private List<Integer> commandBuilding = new LinkedList<Integer>(); 
	private List<Integer> supplyBuildings = new LinkedList<Integer>();
	
	
	// hashmaps
	private HashMap<UnitType,List<Integer>> ownProductionFacilityMap = initializeProductionFacilityMap(); 
	private HashMap<UnitType,List<Integer>> ownDefenseStructureMap = initializeDefenseStructureMap();

	private HashMap<UnitType,List<Integer>> allyProductionFacilityMap = initializeProductionFacilityMap(); 
	private HashMap<UnitType,List<Integer>> allyDefenseStructureMap = initializeDefenseStructureMap();

	private HashMap<UnitType,List<Integer>> enemyProductionFacilityMap = initializeProductionFacilityMap(); 
	private HashMap<UnitType,List<Integer>> enemyDefenseStructureMap = initializeDefenseStructureMap();

	
	// mineral -> worker, worker -> mineral
	private HashMap<Integer,Set<Integer>> mineralIDToWorkerListsMap = new HashMap<Integer,Set<Integer>>();	
	private HashMap<Integer,Integer> workerIDToMineralIDMap = new HashMap<Integer,Integer>();
		
	// gas -> worker, worker -> gas
	private HashMap<Integer,Set<Integer>> gasIDToWorkerListsMap = new HashMap<Integer,Set<Integer>>();	
	private HashMap<Integer,Integer> workerIDToGasIDMap = new HashMap<Integer,Integer>();
	
	private Map<Integer,Set<Integer>> playerBuildingMap = new HashMap<Integer,Set<Integer>>();
	
	private void addAllyBuilding(int buildingID, UnitType buildingType) {
		if (!listOfAllyBuildings.contains(buildingID)) {
			listOfAllyBuildings.add(buildingID);
			if (buildingType.canAttack()) {
				allyDefenseStructureMap.get(buildingType).add(buildingID); 
			}else if (buildingType.canProduce()) {
				allyProductionFacilityMap.get(buildingType).add(buildingID); 
			}
		}
	}
	
	private void addBuilding(Game game, Unit building, UnitType buildingType) {
		int buildingID = building.getID(); 
		if(!listOfOwnBuildings.contains(buildingID)) { 
			listOfOwnBuildings.add(buildingID);
			if (buildingType.canAttack()) {
				ownDefenseStructureMap.get(buildingType).add(buildingID); 
			}else if (buildingType.canProduce()) {
				ownProductionFacilityMap.get(buildingType).add(buildingID); 
			}else if (buildingType.isRefinery()) {
				System.out.println("Refinery ID:" + buildingID); 
				refineries = refineries + 1;
				if(!gasIDToWorkerListsMap.containsKey(buildingID)) {
					Set<Integer> set = new HashSet<Integer>(); 					
					int workerID = -1;
					int d2;
					int minDistance = Integer.MAX_VALUE;
					for(int i : workersList) {
						
						d2 = IntMath.distanceSquared(game.getUnit(i).getPosition(),building.getPosition());
						if(!game.getUnit(i).isGatheringMinerals() && !workerIDToGasIDMap.containsKey(i)) {
							if(d2 < minDistance) {
								minDistance = d2;
								workerID = i; 
							}
						}
					}
					workerIDToGasIDMap.put(workerID, buildingID); 
					gasIDToWorkerListsMap.put(buildingID, set);
					
				}
						
			}
		}
	}
	
	private void addEnemyBuilding(int buildingID, UnitType buildingType) {
		
		if (!listOfEnemyBuildings.contains(buildingID)) {
			listOfEnemyBuildings.add(buildingID);
			if (buildingType.canAttack()) {
				enemyDefenseStructureMap.get(buildingType).add(buildingID); 
			}else if (buildingType.canProduce()) {
				enemyProductionFacilityMap.get(buildingType).add(buildingID); 
			}
		}
	}
	
	public void assignOutOfBoundsEnemyBuilding(Unit unit) {
		addEnemyBuilding(unit.getID(), unit.getType()); 
	}
	
	private void assignWorker(Unit resourceUnit, Unit worker){
		int resourceID = resourceUnit.getID(); 
		int workerID = worker.getID();
		
		worker.gather(resourceUnit);
				
		if(resourceUnit.getType().isMineralField()) {
			SiteMicro.removeWorkerFromResourceMapSet(gasIDToWorkerListsMap, workerIDToGasIDMap, workerID);
			SiteMicro.addWorkerToResourceMapSet(mineralIDToWorkerListsMap, workerIDToMineralIDMap, workerID, resourceID);			
		}else if (resourceUnit.getType().isRefinery()) {
			if (siteNumber==0) {
				System.out.println("Assigned Worker " + workerID + " to Gas " + resourceID); 
			}
			SiteMicro.removeWorkerFromResourceMapSet(mineralIDToWorkerListsMap, workerIDToMineralIDMap, workerID);
			SiteMicro.addWorkerToResourceMapSet(gasIDToWorkerListsMap,workerIDToGasIDMap, workerID, resourceID);
			
		}
	}
	
	public void assignWorkerToRefinery2(Game game, Unit worker, TilePosition tilePosition) {
		List<Unit> unitList = game.getUnitsOnTile(tilePosition);
		int workerID = worker.getID();
		int resourceID; 
		for (int i = 0; i < unitList.size(); i++) {
			 
			if (unitList.get(i).getType().isRefinery() || 
					unitList.get(i).getType() == UnitType.Resource_Vespene_Geyser) {
				
				resourceID = unitList.get(i).getID();
				if(gasGeysers.contains(resourceID)) {
					SiteMicro.addWorkerToResourceMapSet(gasIDToWorkerListsMap,workerIDToGasIDMap, workerID, resourceID);
					break;
				}
				
			}
		}
	}
	
	public void assignWorkerToSite(int workerID) {
		if (!workersList.contains(workerID)) {
			workersList.add(workerID);
		}
		
	}
	
	public int findAvailableWorker(GameStatus gameStatus, BuildOrder buildOrder, int badID) {
		
		int workerID = -1; 
		if (getNumberOfWorkers()>0) {
			if (idleWorkersList.size()>0) {
				workerID = CodePattern.findDifferentIntFromSet(idleWorkersList, badID); 
				if (workerID > -1 && workerID != badID) {
					if (!buildOrder.isWorkerAssigned(workerID)) {
						if (!gameStatus.isScout(workerID)) {
							return workerID;
						}
					}
				}				 
			}
			
			if(workerIDToMineralIDMap.size()>0) {
				workerID = CodePattern.findNonNullKey(workerIDToMineralIDMap);
				if (workerID > -1 && workerID != badID) {
					if (!buildOrder.isWorkerAssigned(workerID)) { 
						if (!gameStatus.isScout(workerID)) {
							return workerID;
						}
					}
				}
			}
			
			if(workerIDToGasIDMap.size()>0) {
				workerID = CodePattern.findNonNullKey(workerIDToGasIDMap);
				if (workerID > -1 && workerID != badID) {
					if (!buildOrder.isWorkerAssigned(workerID)) { 
						if (!gameStatus.isScout(workerID)) {
							return workerID;
						}
					}
				}
			}
			
			if (workerID==-1) {
				workerID = CodePattern.findDifferentIntFromSet(workersList, badID);
				if (!buildOrder.isWorkerAssigned(workerID)) { 
					if (!gameStatus.isScout(workerID)) {
						return workerID;
					}
				}
			}
			
		}
		return workerID; 
		
	}
	
	public int findAvailableWorkerFromSet(Set<Integer> excludeSet) {
		
		//excludeSet.
		Set<Integer> availableWorkerSet = new HashSet<Integer>(); 
		if (getNumberOfWorkers()>0) {
			if (idleWorkersList.size()>0) {
				availableWorkerSet.addAll(idleWorkersList);
				availableWorkerSet.removeAll(excludeSet); 				
			}
			
			if(availableWorkerSet.size()>0) {
				 for (int i : availableWorkerSet) {
					 return i; 
				 }

			}else {
				availableWorkerSet.addAll(workersList);
				availableWorkerSet.removeAll(excludeSet);
				 for (int i : availableWorkerSet) {
					 return i; 
				 }
			}
		}
		return -1; 
	}
	
	public int getDesiredNumberOfGasWorkers() {
		return desiredNumberOfGasWorkers;
	}

	public int getDesiredNumberOfMineralWorkers() {
		return desiredNumberOfMineralWorkers;
	}
	
	public int getDesiredNumberOfWorkers() {
		return desiredNumberOfWorkers;
	}
	
	public TilePosition getFreeGeyserPosition(Game game) {
		
		Unit geyserUnit; 
		if (gasGeysers.size() - gasIDToWorkerListsMap.size() > 0) {
			for (int i : gasGeysers) {
				geyserUnit = game.getUnit(i); 
				if (geyserUnit.exists()) {
					if (geyserUnit.getType()==UnitType.Resource_Vespene_Geyser){
						return geyserUnit.getTilePosition(); 
					}
				}
			}
		}
		return null;
		
		
	}
	
	public TilePosition getLocation() {
		return location; 
	}
	
	public int getNumberOfGasGeysers() {
		return gasGeysers.size();
	}
	
	public int getNumberOfIdleWorkers() {
		return idleWorkersList.size(); 
	}
	
	public int getNumberOfMineralPatches() {
		return mineralPatches.size(); 
	}
	
	public int getNumberOfMineralWorkers() {
		return workerIDToMineralIDMap.size(); 
	}
	
	public int getNumberOfRefineries() {
		return refineries; 
	}
	
	public int getNumberOfWorkers() {
		return workersList.size();
	}
	
	public int getOwnerID() {
		return ownerPlayerID; 
	}
	
	public int getSiteNumber() {
		return siteNumber; 
	}
	
	
	public int getWorker(int place) {
		for(int i : workersList) {
			if (i==place) {
				return i; 
			}
		}
		
		return -1; 
	}
	
	public List<Integer> idleWorkersList(){
		List<Integer> list = new LinkedList<Integer>(); 
		for (int i : idleWorkersList) {
			list.add(i);
		}
		return list; 
	}
	
	public void initialize(Game game) {
		List<Player> playerList = game.getPlayers();
		
		int playerID = -1; 
		for (int i = 0; i < playerList.size(); i++) {
			Set<Integer> list = new HashSet<Integer>();
			playerID = playerList.get(i).getID(); 
			playerBuildingMap.put(playerID,list); 
		}
		
	}
	
	
	private HashMap<UnitType,List<Integer>> initializeDefenseStructureMap(){
		HashMap<UnitType,List<Integer>> hashMap = new HashMap<UnitType,List<Integer>>();
		
		for (UnitType unitType : UnitType.values()) {
			if(unitType.isBuilding()) {
				if(unitType.canAttack()) {				
					hashMap.put(unitType, new LinkedList<Integer>());
					//System.out.println(unitType + " is a Defensive Facility ");
				}else if(unitType == UnitType.Terran_Bunker) {
					hashMap.put(unitType, new LinkedList<Integer>());
					//System.out.println(unitType + " is a Defensive Facility ");
				}
				
				
			}
		}
		return hashMap; 
	}
	
	private HashMap<UnitType,List<Integer>> initializeProductionFacilityMap(){
		HashMap<UnitType,List<Integer>> hashMap = new HashMap<UnitType,List<Integer>>();
			
		for (UnitType unitType : UnitType.values()) {
			
			List<Integer> listOfHatcheries = new LinkedList<Integer>();
			if(unitType.isBuilding() && unitType.canProduce()) {
				if(unitType==UnitType.Zerg_Hatchery) {
					hashMap.put(unitType, listOfHatcheries);
				}else if(unitType==UnitType.Zerg_Lair) {
					hashMap.put(unitType, listOfHatcheries);
				}else if(unitType==UnitType.Zerg_Hive) {
					hashMap.put(unitType, listOfHatcheries);
				}else {
					hashMap.put(unitType, new LinkedList<Integer>());
				}
				//System.out.println(unitType + " is a Production Facility ");
			}
		}
		
		return hashMap; 
	}

	
	public boolean insideSite(TilePosition tilePosition) {
		int x = tilePosition.getX();
		int y = tilePosition.getY();
		
		// need to update
		int leftBoundary = 0; int rightBoundary = 0; 
		int topBoundary = 0; int bottomBoundary = 0;
		
		if (leftBoundary < x && x < rightBoundary) {
			if (topBoundary < y && y < bottomBoundary) {
				return true; 
			}
		}
		
		return false; 
	}
	
	public boolean isExplored() {
		return explored; 
	}
	
	public boolean isWalkable() {
		return walkable; 
	}
	
	public void maintainActivity(Game game, GameStatus gameStatus, BuildOrder buildOrder) {
		//maintainWorkerCount(buildOrder);
		
		//System.out.println("Number of Idle Workers: " + idleWorkersList.size());
		//System.out.println("Needed Gas Workers: " + (desiredNumberOfGasWorkers - numberOfGasWorkers));
		//System.out.println("Mineral Workers: " + numberOfMineralWorkers);
		//System.out.println("Needed Mineral Workers: " + (desiredNumberOfMineralWorkers - numberOfMineralWorkers));
		if (siteNumber == 0 && game.elapsedTime() > 400) {
			int ice = 0; 
		}
		maintainGas(game);
		
		for (int workerID : workersList) {
			//workerID = workersList.get(i); 
			if (game.getUnit(workerID).isIdle()) {
				if (refineries>0) {
					if (desiredNumberOfGasWorkers > numberOfGasWorkers()) {
						//gasIDToWorkerListsMap
						int assignedWorkers = 4; //Integer.MAX_VALUE;
						int resourceID = -1; 
						
						for (Map.Entry<Integer,Set<Integer>> set :	gasIDToWorkerListsMap.entrySet()) {							
							if (set.getValue().size() < assignedWorkers) {
								resourceID = set.getKey();
								assignedWorkers = set.getValue().size();
								
							}
						}						
						// assign worker
						if (resourceID>-1) {
							
							Unit resourceUnit = game.getUnit(resourceID); 
							Unit workerUnit = game.getUnit(workerID); 
							assignWorker(resourceUnit,workerUnit); 
							removeIdleWorker(workerID); 
							//numberOfGasWorkers = numberOfGasWorkers + 1; 
							continue; 
						}
					}
					
				}
				
				if(mineralPatches.size() > 0){
					if (desiredNumberOfMineralWorkers > numberOfMineralWorkers) {
						//mineralIDToWorkerListsMap
						int assignedWorkers = 4;//Integer.MAX_VALUE;
						int resourceID = -1; 
						for (Map.Entry<Integer,Set<Integer>> set :	mineralIDToWorkerListsMap.entrySet()) {
							
							if (set.getValue().size() < assignedWorkers) {
								resourceID = set.getKey();
								assignedWorkers = set.getValue().size();
								 
							}
						} 
						// assign worker
						if (resourceID>-1) {
							
							Unit resourceUnit = game.getUnit(resourceID); 
							Unit workerUnit = game.getUnit(workerID); 
							assignWorker(resourceUnit,workerUnit);
							numberOfMineralWorkers = numberOfMineralWorkers + 1; 
							removeIdleWorker(workerID); 
							continue; 
						}
						
					}
				}
									
			}//else {
			//	idleWorkersList = CodePattern.removeIntFromList(idleWorkersList, workerID);
				//idleWorkersList.add(workerID); 
			//}
			
			if (game.getUnit(workerID).isIdle()) {
				if (!idleWorkersList.contains(workerID)) {
					System.out.println("Site " + siteNumber + ": Added Idle Worker " + workerID);
					idleWorkersList.add(workerID);
				}
				 
			}
			
			
			
		}
		
		
	}
	
	private void maintainGas(Game game) {
		
		if (numberOfMineralWorkers > 10) {
			if (refineries>0) {
				int counter = 0; 
				while (desiredNumberOfGasWorkers > numberOfGasWorkers()) {
										
					int assignedWorkers = 4; //Integer.MAX_VALUE;
					int resourceID = -1; 
					Set<Integer> superSet = new HashSet<Integer>();  
					for (Map.Entry<Integer,Set<Integer>> map :	gasIDToWorkerListsMap.entrySet()) {							
						superSet.addAll(map.getValue());
						if (map.getValue().size() < assignedWorkers) {
							resourceID = map.getKey();
							assignedWorkers = map.getValue().size();
							
						}
					}						
					// assign worker
					if (resourceID>-1) {
						int workerID = findAvailableWorkerFromSet(superSet);
						Unit resourceUnit = game.getUnit(resourceID); 
						Unit workerUnit = game.getUnit(workerID); 
						assignWorker(resourceUnit,workerUnit); 
						removeIdleWorker(workerID); 
						//numberOfGasWorkers = numberOfGasWorkers + 1; 
					}
					counter = counter + 1; 
					if (counter > 5) {
						break; 
					}
				}
				
			}
		}
		
				
	}
	
	public boolean needWorkers() {
		
		if (desiredNumberOfWorkers > workersList.size()) {
			return true; 
		}else {
			return false; 
		}
	}
	
	public int numberOfEnemeyBuildings() {
		return listOfEnemyBuildings.size();
	}
	
	public int numberOfGasWorkers() {
		return workerIDToGasIDMap.size();  
	}
	
	public int numberOfOwnBuildings() {
		return listOfOwnBuildings.size(); 
	}
	
	private void removeAllyBuilding(int buildingID, UnitType buildingType) {
		
		if(listOfAllyBuildings.contains(buildingID)) {
			listOfAllyBuildings.remove(buildingID); 
		}	
		
		if (buildingType.canAttack()) {
			List<Integer> buildingList2 = allyDefenseStructureMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i); 
					allyDefenseStructureMap.replace(buildingType, buildingList2);
					break; 
				}
			}
			
		}else if (buildingType.canProduce()) {
			List<Integer> buildingList2 = allyProductionFacilityMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i);
					allyProductionFacilityMap.replace(buildingType, buildingList2);
					break; 
				}
			}			
			
		}
		
	}

	private void removeEnemyBuilding(int buildingID, UnitType buildingType) {
		
		if(listOfEnemyBuildings.contains(buildingID)) {
			listOfEnemyBuildings.remove(buildingID); 
		}
		//listOfEnemyBuildings = 
		//		CodePattern.removeAllIntFromList(listOfEnemyBuildings, buildingID);	
		
		if (buildingType.canAttack()) {
			List<Integer> buildingList2 = enemyDefenseStructureMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i); 
					enemyDefenseStructureMap.replace(buildingType, buildingList2);
					break; 
				}
			}
			
		}else if (buildingType.canProduce()) {
			List<Integer> buildingList2 = enemyProductionFacilityMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i);
					enemyProductionFacilityMap.replace(buildingType, buildingList2);
					break; 
				}
			}
		}
					
	}

	private void removeOwnBuilding(int buildingID, UnitType buildingType) {
		
		if(listOfOwnBuildings.contains(buildingID)) {
			listOfOwnBuildings.remove(buildingID); 
		}
		//listOfOwnBuildings = 
		//		CodePattern.removeIntFromList(listOfOwnBuildings,buildingID);
		//for (int i = 0; i < listOfOwnBuildings.size(); i++) {
		//	if (listOfOwnBuildings.get(i)==buildingID) {
		//		listOfOwnBuildings.remove(i); 
		//		break; 
		//	}
		//}
		
		
		if (buildingType.canAttack()) {
			List<Integer> buildingList2 = ownDefenseStructureMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i); 
					ownDefenseStructureMap.replace(buildingType, buildingList2);
					break; 
				}
			}
			
		}else if (buildingType.canProduce()) {
			List<Integer> buildingList2 = ownProductionFacilityMap.get(buildingType);
			for (int i = 0; i < buildingList2.size(); i++) {
				if (buildingList2.get(i)==buildingID) {
					buildingList2.remove(i);
					ownProductionFacilityMap.replace(buildingType, buildingList2);
					break; 
				}
			}			
			
		}else if (buildingType.isRefinery()) {			 
			removeRefinery(buildingID);		
		}
		
	}

	

	private void removeMineral(int resourceID) {
		CodePattern.removeListFromHashMapSet(mineralIDToWorkerListsMap, workerIDToMineralIDMap, resourceID);
		mineralPatches.remove(resourceID); 
	}
	
	private void removeRefinery(int resourceID) {
		if (gasIDToWorkerListsMap.get(resourceID) != null) {
			Set<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
			for (int i : workerList){
				// instead of replace ("null" the set to be cheaper)
				workerIDToGasIDMap.remove(i); 
			}
			// gasID's worker list is nulled. .  
			// too computationally intensive? 
			gasIDToWorkerListsMap.remove(resourceID);
			refineries = refineries - 1;
		}
	}
	
	private void removeWorker(int workerID) {
		int resourceID;
		if(workerIDToMineralIDMap.get(workerID)!=null) {
			resourceID = workerIDToMineralIDMap.get(workerID); 
			Set<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
			//workerList = CodePattern.removeIntFromList(workerList, workerID);
			workerList.remove(workerID);
			
			numberOfMineralWorkers = numberOfMineralWorkers - 1; 
			
			mineralIDToWorkerListsMap.replace(resourceID, workerList);
			workerIDToMineralIDMap.remove(workerID); 
		}else if (workerIDToGasIDMap.get(workerID)!=null){
				resourceID = workerIDToGasIDMap.get(workerID);
				Set<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
				workerList.remove(workerID); 
				//workerList = CodePattern.removeAllIntFromList(workerList, workerID);
				
				//numberOfGasWorkers = numberOfGasWorkers - 1; 
				
				gasIDToWorkerListsMap.replace(resourceID, workerList);
				workerIDToGasIDMap.remove(workerID); 
		}
	}
	
	private void removeIdleWorker(int workerID) {
		
	}
	
	private void removeWorkerOrResource(Unit unit) {
		UnitType unitType = unit.getType();
		if (unitType.isMineralField()) {
			int resourceID = unit.getID(); 
			removeMineral(resourceID); 		
		}
		
		
		else if(unitType.isWorker()) {
			int workerID = unit.getID(); 
			removeWorker(workerID); 
		}
		
		// untested
		else if (unitType.isRefinery()) {
			int resourceID = unit.getID();
			removeRefinery(resourceID); 
		}
		
	}

	public void setDesiredNumberOfGasWorkers(int desiredNumber) {
		desiredNumberOfGasWorkers = desiredNumber;
	}

	public void setDesiredNumberOfMineralWorkers(int desiredNumber) {
		desiredNumberOfMineralWorkers = desiredNumber;
	}
	
	public void setDesiredNumberOfWorkers(int desiredNumber) {
		desiredNumberOfWorkers = desiredNumber;
	}
	
	public void setLocation(TilePosition startLocation) {
		location = startLocation;
	}

	
	public void setOwner(int ownerID) {
		ownerPlayerID = ownerID; 
	}
	
	public void setRegion() {
		 
	}
	
	public void setSiteNumber(int siteID) {
		siteNumber = siteID; 
	}
	
	public void setWalkable(boolean truefalse) {
		walkable = truefalse; 
	}
	
	public void unassignWorkerFromSite(Unit unit) {
		
		if (unit.getType().isWorker()){
			int workerID = unit.getID();
			if(workersList.contains(workerID)) {
				workersList.remove(workerID); 
			}
			
			removeWorkerOrResource(unit);
			idleWorkersList.remove(workerID); 
			//idleWorkersList = CodePattern.removeIntFromList(idleWorkersList, workerID);
		}
	}
	
	
	public void update(Game game, Unit unit) {
		int unitID = unit.getID(); 
		UnitType unitType = unit.getType(); 
		
		if (unit.getPlayer()==game.self()) {
			if (unit.exists()) {
				if (unitType.isBuilding()) {
					addBuilding(game, unit, unitType); 				
				}else if (unitType.isWorker()) {
					assignWorkerToSite(unitID); 	
				}
			}else {	
				if (unitType.isBuilding()) {
					removeOwnBuilding(unitID, unitType); 				
				}else if (unitType.isWorker()) {
					removeWorkerOrResource(unit);
					
				}else if (unitType.isMineralField()) {
					removeWorkerOrResource(unit);
				}
				
			}
		}else if(unit.getPlayer().isEnemy(game.self())) {
			if (unitType.isBuilding()) {
				if (unit.exists()) {
					addEnemyBuilding(unitID, unitType);
				}else {
					removeEnemyBuilding(unitID, unitType);
				}
			}
		}else if (unit.getPlayer().isNeutral()) {
			if (unitType.isMineralField()) {
				if (unit.exists()) {
					if (!mineralPatches.contains(unitID)) {
						mineralPatches.add(unitID); 
						mineralIDToWorkerListsMap.put(unitID, new HashSet<Integer>());
					}
				}else {
					//CodePattern.removeIntFromList(mineralPatches, unitID);
					mineralPatches.remove(unitID); 
				}
			}else if (unitType==UnitType.Resource_Vespene_Geyser ){
				if (!gasGeysers.contains(unitID)) {
					gasGeysers.add(unitID);
				}
				
				//if (!gasIDToWorkerListsMap.containsKey(unitID)) {
				//	gasIDToWorkerListsMap.put(unitID,  new LinkedList<Integer>());
				//}
			}
		}else if (unit.getPlayer().isAlly(game.self())) {
			if (unit.exists()) {
				addAllyBuilding(unitID, unitType);
			}else {
				removeAllyBuilding(unitID, unitType);
			}
		}
		
		if (unit.getType().isBuilding()) {
			updatePlayerBuildingMap(unit);
			if(!unit.exists()) {
				updateSiteOwner(game);
			}else {
				if(unit.getPlayer().getID()!=ownerPlayerID) {
					updateSiteOwner(game);
				}
			}			
		}
	}
	
	public void updateExplored() {
		explored = true; 
	}
	
	private void updatePlayerBuildingMap(Unit unit) {
		Set<Integer> set; 
		int playerID = unit.getPlayer().getID(); 
		set = playerBuildingMap.get(playerID);
		
		if (unit.exists()) {
			if (!set.contains(unit.getID())) {
				set.add(unit.getID()); 
			}
		}else {
			set.remove(unit.getID()); 
			//list = CodePattern.removeAllIntFromList(list, unit.getID()); 
		}
		playerBuildingMap.replace(playerID, set);
	}
	
	public void updateResourceCount(Game game) {
		
		Unit resource; 
		int gasCount = 0; 
		for (int i : gasGeysers) {
			resource = game.getUnit(i);
			gasCount = gasCount + resource.getResources();
		}
		gasReserves = gasCount; 
		
		int mineralCount = 0; 
		for (int i : mineralPatches) {
			resource = game.getUnit(i);
			mineralCount = mineralCount + resource.getResources();
		}
		mineralReserves = mineralCount; 
		
	}
	
	private void updateSiteOwner(Game game) {
		int mostBuildings = 0;		
		int numOfBuildings; 
		int siteOwner = game.neutral().getID();
 
		for (int i : playerBuildingMap.keySet()) {
			numOfBuildings = playerBuildingMap.get(i).size();
			if (i!=game.neutral().getID()) {
				if (numOfBuildings > 0) {
					if (numOfBuildings > mostBuildings) {
						mostBuildings = numOfBuildings; 
						siteOwner = i; 
					}
				}
			}			
		}
		
		ownerPlayerID = siteOwner;
	}
	
	
	public void updateWorkerOnResourceStatus(int unitID) {
		removeWorker(unitID); 
	}
}
