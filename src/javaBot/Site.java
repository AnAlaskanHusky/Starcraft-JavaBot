package javaBot;

import bwapi.*;
import java.util.*;


public class Site {
	
	// metaData
	private int ownerPlayerID = -1; 
	private TilePosition location = null; 
	private Region region = null; 
	private int siteNumber = -1; 
	private boolean walkable = true; 
	
	// resources and workers
	private List<Integer> gasGeysers = new LinkedList<Integer>();
	private int refineries = 0; 
	private int gasReserves = 0; 
	private List<Integer> mineralPatches = new LinkedList<Integer>();
	private int mineralReserves = 0;
	
	private List<Integer> workersList =  new LinkedList<Integer>();
	private List<Integer> idleWorkersList =  new LinkedList<Integer>();
	private int numberOfGasWorkers = 0;
	private int numberOfMineralWorkers = 0;
	
	private int desiredNumberOfWorkers = 0; 
	private int desiredNumberOfGasWorkers = 0;
	private int desiredNumberOfMineralWorkers = 0;
	
	
	// infrastructure
	private List<Integer> listOfOwnBuildings = new LinkedList<Integer>();
	private List<Integer> listOfAllyBuildings = new LinkedList<Integer>();
	private List<Integer> listOfEnemyBuildings = new LinkedList<Integer>();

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
	private HashMap<Integer,List<Integer>> mineralIDToWorkerListsMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> workerIDToMineralIDMap = new HashMap<Integer,Integer>();
		
	// gas -> worker, worker -> gas
	private HashMap<Integer,List<Integer>> gasIDToWorkerListsMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> workerIDToGasIDMap = new HashMap<Integer,Integer>();
	
	private Map<Integer,List<Integer>> playerBuildingMap = new HashMap<Integer,List<Integer>>();
	
	private void addAllyBuilding(int buildingID, UnitType buildingType) {
		listOfAllyBuildings.add(buildingID);
		if (buildingType.canAttack()) {
			allyDefenseStructureMap.get(buildingType).add(buildingID); 
		}else if (buildingType.canProduce()) {
			allyProductionFacilityMap.get(buildingType).add(buildingID); 
		}
	}
	
	private void addBuilding(Unit building, UnitType buildingType) {
		int buildingID = building.getID(); 
		listOfOwnBuildings.add(buildingID);
		if (buildingType.canAttack()) {
			ownDefenseStructureMap.get(buildingType).add(buildingID); 
		}else if (buildingType.canProduce()) {
			ownProductionFacilityMap.get(buildingType).add(buildingID); 
		}else if (buildingType.isRefinery()) {
			System.out.println("Refinery ID:" + buildingID); 
			refineries = refineries + 1; 
			// do refineries change building ID?
			
			List<Unit> unitList = building.getUnitsInRadius(150);
			Unit unit; 
			int distance = Integer.MAX_VALUE; 
			int minDistance = Integer.MAX_VALUE;
			Unit builder = null; 
			for (int i = 0; i < unitList.size(); i++) {
				unit = unitList.get(i); 
				if (unit.getType().isWorker()) {
					distance = unit.getDistance(building);
					if (distance < minDistance) {
						minDistance = distance; 
						builder = unit; 
					}
				} 
			}
			
			if (!gasIDToWorkerListsMap.containsKey(buildingID)) {
				List<Integer> list = new LinkedList<Integer>();
				list.add(builder.getID()); 
				gasIDToWorkerListsMap.put(buildingID,  list);
			}
			
			if (workerIDToGasIDMap.containsKey(builder.getID())) {
				workerIDToGasIDMap.replace(builder.getID(), buildingID); 
			}else {
				workerIDToGasIDMap.put(builder.getID(),buildingID);
			}
			
			
		}
	}
	
	private void addEnemyBuilding(int buildingID, UnitType buildingType) {
		listOfEnemyBuildings.add(buildingID);
		if (buildingType.canAttack()) {
			enemyDefenseStructureMap.get(buildingType).add(buildingID); 
		}else if (buildingType.canProduce()) {
			enemyProductionFacilityMap.get(buildingType).add(buildingID); 
		}
	}
	
	
	private void assignWorker(Unit resourceUnit, Unit worker){
		int resourceID = resourceUnit.getID(); 
		int workerID = worker.getID();
		
		if (!worker.isConstructing()) {
			worker.gather(resourceUnit);
		}else {
			worker.gather(resourceUnit, true);
		}
		
		if(resourceUnit.getType().isMineralField()) {
			SiteMicro.addWorkerToResourceMap(mineralIDToWorkerListsMap, workerIDToMineralIDMap, workerID, resourceID);
			/*
			if (!workerIDToMineralIDMap.containsKey(workerID)) {
				
					workerIDToMineralIDMap.put(workerID, resourceID);
				
			}else {
				workerIDToMineralIDMap.replace(workerID, resourceID);
			}
				
			List<Integer> workerIDList = mineralIDToWorkerListsMap.get(resourceID);
			workerIDList.add(workerID);
			mineralIDToWorkerListsMap.replace(resourceID, workerIDList);
			*/
		}else if (resourceUnit.getType().isRefinery()) {
			SiteMicro.addWorkerToResourceMap(gasIDToWorkerListsMap,workerIDToGasIDMap, workerID, resourceID);
			/*if (!workerIDToGasIDMap.containsKey(workerID)) {
				
				workerIDToGasIDMap.put(workerID, resourceID);
			
			}else {
				workerIDToGasIDMap.replace(workerID, resourceID);
			}
				
			List<Integer> workerIDList = gasIDToWorkerListsMap.get(resourceID);
			workerIDList.add(workerID);
			gasIDToWorkerListsMap.replace(resourceID, workerIDList);
			*/
		}
	}
	
	public void assignWorkerToRefinery(Game game, Unit worker, TilePosition tilePosition) {
		List<Unit> unitList = game.getUnitsOnTile(tilePosition);
		int workerID = worker.getID();
		int resourceID; 
		for (int i = 0; i < unitList.size(); i++) {
			 
			if (unitList.get(i).getType().isRefinery() || 
					unitList.get(i).getType() == UnitType.Resource_Vespene_Geyser) {
				resourceID = unitList.get(i).getID();
				SiteMicro.addWorkerToResourceMap(gasIDToWorkerListsMap,workerIDToGasIDMap, workerID, resourceID);
				break; 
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
				workerID = CodePattern.findDifferentIntFromList(idleWorkersList, badID); 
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
				workerID = CodePattern.findDifferentIntFromList(workersList, badID);
				if (!buildOrder.isWorkerAssigned(workerID)) { 
					if (!gameStatus.isScout(workerID)) {
						return workerID;
					}
				}
			}
			
		}
		return workerID; 
		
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
			for (int i = 0; i < gasGeysers.size(); i++) {
				geyserUnit = game.getUnit(gasGeysers.get(i)); 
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

	public int getNumberOfGasWorkers() {
		return workerIDToGasIDMap.size();  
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
	
	public List<Integer> idleWorkersList(){
		return idleWorkersList; 
	}
	
	public void initialize(Game game) {
		List<Player> playerList = game.getPlayers();
		
		int playerID = -1; 
		for (int i = 0; i < playerList.size(); i++) {
			List<Integer> list = new LinkedList<Integer>();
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
	
	public boolean isWalkable() {
		return walkable; 
	}
	
	public void maintainActivity(Game game, BuildOrder buildOrder) {
		//maintainWorkerCount(buildOrder);
		
		//System.out.println("Number of Idle Workers: " + idleWorkersList.size());
		//System.out.println("Needed Gas Workers: " + (desiredNumberOfGasWorkers - numberOfGasWorkers));
		//System.out.println("Mineral Workers: " + numberOfMineralWorkers);
		//System.out.println("Needed Mineral Workers: " + (desiredNumberOfMineralWorkers - numberOfMineralWorkers));
		int workerID;
		for (int i = 0; i < workersList.size(); i++) {
			workerID = workersList.get(i); 
			if (game.getUnit(workerID).isIdle()) {
				if (refineries>0) {
					if (desiredNumberOfGasWorkers > numberOfGasWorkers) {
						//gasIDToWorkerListsMap
						int assignedWorkers = 3; //Integer.MAX_VALUE;
						int resourceID = -1; 
						
						for (Map.Entry<Integer,List<Integer>> set :	gasIDToWorkerListsMap.entrySet()) {							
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
							numberOfGasWorkers = numberOfGasWorkers + 1; 
							continue; 
						}
					}
					
				}else if(mineralPatches.size() > 0){
					if (desiredNumberOfMineralWorkers > numberOfMineralWorkers) {
						//mineralIDToWorkerListsMap
						int assignedWorkers = Integer.MAX_VALUE;
						int resourceID = -1; 
						for (Map.Entry<Integer,List<Integer>> set :	mineralIDToWorkerListsMap.entrySet()) {
							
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
				}else {
					System.out.println("Site " + siteNumber + ": Added Idle Worker");
					idleWorkersList.add(workerID); 
				}
			}//else {
			//	idleWorkersList = CodePattern.removeIntFromList(idleWorkersList, workerID);
				//idleWorkersList.add(workerID); 
			//}
			
			if (game.getUnit(workerID).isIdle()) {
				if (!idleWorkersList.contains(workerID)) {
					idleWorkersList.add(workerID);
				}
				 
			}
			
			
			
		}
		
		
	}
	
	/*
	private void maintainWorkerCount(BuildOrder buildOrder) {
		if (desiredNumberOfWorkers > workersList.size()){
			buildOrder.addToQueue(UnitType.Terran_SCV, 0, siteNumber);
			
		}
	}
	 */
	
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
	
	public int numberOfOwnBuildings() {
		return listOfOwnBuildings.size(); 
	}
	
	private void removeAllyBuilding(int buildingID, UnitType buildingType) {
		
		
		listOfAllyBuildings = CodePattern.removeIntFromList(listOfAllyBuildings, buildingID);
		//for (int i = 0; i < listOfAllyBuildings.size(); i++) {
		//	if (listOfAllyBuildings.get(i)==buildingID) {
		//		listOfAllyBuildings.remove(i); 
		//		break; 
		//	}
		//}
		
		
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
		
		listOfEnemyBuildings = 
				CodePattern.removeIntFromList(listOfEnemyBuildings, buildingID);
		//for (int i = 0; i < listOfEnemyBuildings.size(); i++) {
		//	if (listOfEnemyBuildings.get(i)==buildingID) {
		//		listOfEnemyBuildings.remove(i); 
		//		break; 
		//	}
		//}
		
		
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
		
		listOfOwnBuildings = 
				CodePattern.removeIntFromList(listOfOwnBuildings,buildingID);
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
		CodePattern.removeListFromHashMaps(mineralIDToWorkerListsMap, workerIDToMineralIDMap, resourceID);
		/*
		List<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
		for (int i = 0; i<workerList.size(); i++){
			// instead of replace ("null" the set to be cheaper)
			workerIDToMineralIDMap.replace(workerList.get(i),null); 
		}
		// is it a good idea to remove the old mineral list? 
		// too computationally intensive? 
		mineralIDToWorkerListsMap.remove(resourceID);
		*/	
	}
	
	private void removeRefinery(int resourceID) {
		 
		List<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
		for (int i = 0; i<workerList.size(); i++){
			// instead of replace ("null" the set to be cheaper)
			workerIDToGasIDMap.replace(workerList.get(i),null); 
		}
		// gasID's worker list is nulled. .  
		// too computationally intensive? 
		gasIDToWorkerListsMap.remove(resourceID);
		refineries = refineries - 1;
	}
	
	private void removeWorker(int workerID) {
		int resourceID;
		if(workerIDToMineralIDMap.get(workerID)!=null) {
			resourceID = workerIDToMineralIDMap.get(workerID); 
			List<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
			CodePattern.removeIntFromList(workerList, workerID);
			//for (int i = 0; i<workerList.size(); i++){
			//	workerList.remove(workerID); 
			//}
			
			mineralIDToWorkerListsMap.replace(resourceID, workerList);
		}else if (workerIDToGasIDMap.get(workerID)!=null){
				resourceID = workerIDToGasIDMap.get(workerID);
				List<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
				CodePattern.removeIntFromList(workerList, workerID);
				//for (int i = 0; i<workerList.size(); i++){
				//	workerList.remove(workerID); 
				//}
				gasIDToWorkerListsMap.replace(resourceID, workerList);				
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
			for (int i = 0; i < workersList.size(); i++) {
				if (workersList.get(i)==workerID) {
					workersList.remove(i);
					break; 
				}
			}
			removeWorkerOrResource(unit);
			idleWorkersList = CodePattern.removeIntFromList(idleWorkersList, unit.getID());
		}
	}
	
	
	public void update(Game game, Unit unit) {
		int unitID = unit.getID(); 
		UnitType unitType = unit.getType(); 
		
		if (unit.getPlayer()==game.self()) {
			if (unit.exists()) {
				if (unitType.isBuilding()) {
					addBuilding(unit, unitType); 				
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
				mineralPatches.add(unitID); 
				mineralIDToWorkerListsMap.put(unitID, new LinkedList<Integer>()); 
			}else if (unitType==UnitType.Resource_Vespene_Geyser ){
				gasGeysers.add(unitID);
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
			updatePlayerBuildingMap(game, unit);
			updateSiteOwner(game);
		}
	}
	
	private void updatePlayerBuildingMap(Game game, Unit unit) {
		List<Integer> list; 
		int playerID = unit.getPlayer().getID(); 
		list = playerBuildingMap.get(playerID);
		
		if (unit.exists()) {
			list.add(unit.getID()); 
		}else {
			list = CodePattern.removeIntFromList(list, unit.getID()); 
			
		}
		playerBuildingMap.replace(playerID, list);
	}
	
	public void updateResourceCount(Game game) {
		
		
		Unit resource; 
		int gasCount = 0; 
		for (int i = 0; i < gasGeysers.size(); i++) {
			resource = game.getUnit(gasGeysers.get(i));
			gasCount = gasCount + resource.getResources();
		}
		gasReserves = gasCount; 
		
		int mineralCount = 0; 
		for (int i = 0; i < mineralPatches.size(); i++) {
			resource = game.getUnit(mineralPatches.get(i));
			mineralCount = mineralCount + resource.getResources();
		}
		mineralReserves = mineralCount; 
		
	}
	
	private void updateSiteOwner(Game game) {
		int mostBuildings = 0;
		int numOfPlayers = game.getPlayers().size(); 
		int playerID = -1; 
		
		int numOfBuildings; 
		int siteOwner = game.neutral().getID(); 

 
		for (int i : playerBuildingMap.keySet()) {
			numOfBuildings = playerBuildingMap.get(i).size();
			if (i!=game.neutral().getID()) {
				if (numOfBuildings > mostBuildings) {
					mostBuildings = numOfBuildings; 
					siteOwner = i; 
				}
			}			
		}
		
		ownerPlayerID = siteOwner;
	}
	
	
	public void updateWorkerOnResourceStatus(int unitID) {
		if(workerIDToGasIDMap.containsKey(unitID)) {
			if (workerIDToGasIDMap.get(unitID)!=null) {
				CodePattern.removeIntFromHashMaps(workerIDToGasIDMap, gasIDToWorkerListsMap, unitID);
			}
		}else if(workerIDToMineralIDMap.containsKey(unitID)) {
			if (workerIDToMineralIDMap.get(unitID)!=null) {
				CodePattern.removeIntFromHashMaps(workerIDToMineralIDMap, mineralIDToWorkerListsMap, unitID);
			}
		}
	}
}
