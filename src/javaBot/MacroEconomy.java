package javaBot;

import bwapi.*;
import java.util.*;

public class MacroEconomy {
	
	private MineralsOld minerals = new MineralsOld();
	private MicroEconomy microEconomy = new MicroEconomy(); 
	
	// Worker Situation 
	private boolean allowDistanceMining = false; 	
	private int desiredMaxNumberOfWorkers = 100;
	private int desiredNumberOfWorkers = 0; 	
	private int numberOfGasGatherers = 0; 
	private int numberOfMineralGatherers = 0;
	private int numberOfIdleWorkers = 0;
	
	// Hash Maps
	// base -> resource, resource -> base
	private HashMap<Integer,List<Integer>> baseIDToResourceListMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> resourceIDToBaseIDMap = new HashMap<Integer,Integer>();
	
	private HashMap<Integer,List<Integer>> siteIDToWorkerListMap = new HashMap<Integer,List<Integer>>();
	private HashMap<Integer,Integer> workerIDToSiteIDMap = new HashMap<Integer,Integer>();
	private Map<Integer,Site> siteIDToSiteMap = new HashMap<Integer,Site>();
	
	//private List<Integer> baseCenterList = new LinkedList<Integer>(); 
	
	private void addToBaseMaps(Game game, Unit unitBase) {
		
		if(unitBase.getType()==UnitType.Terran_Command_Center
				&& unitBase.getPlayer()==game.self()) {
			
			addBaseResourceMaps(game, unitBase);		
			addBaseWorkerMaps(game,unitBase);
		}
	}
	
	private void addBaseResourceMaps(Game game, Unit unitBase) {
		int baseID = unitBase.getID(); 
		
		List<Unit> resourceList = MicroEconomy.checkSurroundingResource(game, unitBase); 
		List<Integer> resourceIDList = new LinkedList<>(); 
		int resourceID = -1; 
		for (int i = 0; i<resourceList.size(); i++) {
			resourceID = resourceList.get(i).getID(); 
			// make sure resource isn't already assigned
			if (resourceIDToBaseIDMap.get(resourceID)==null){
				resourceIDList.add(resourceID); 
				resourceIDToBaseIDMap.put(resourceID,baseID);
			}
		}
		
		if (resourceList.size()>0) {
			baseIDToResourceListMap.put(baseID, resourceIDList);
		}
		
	}
	
	private void addBaseWorkerMaps(Game game, Unit unitBase) {
		int baseID = unitBase.getID(); 
		
		// Only Bases with Resources have workers 
		if(baseIDToResourceListMap.get(baseID).size()>0) {
			List<Integer> workerIDList = new LinkedList<Integer>(); 
			List<Unit> workerList = MicroEconomy.checkSiteWorkers(game, unitBase); 
					 
			int workerID = -1; 
			for (int i = 0; i<workerList.size(); i++) {
				workerID = workerList.get(i).getID();
				// make sure worker isn't already assigned
				if(workerIDToSiteIDMap.get(workerID)==null) {
					workerIDList.add(workerID);
					workerIDToSiteIDMap.put(workerID,baseID);
				}
			}
			
			
			if (workerIDList.size()>0) {
				siteIDToWorkerListMap.put(baseID, workerIDList);
			}
		}
	}
	
	public static void assignWorkers() {
		
	}
	
	private void assignSite(Game game, GameStatus gameStatus, Unit worker) {
		int minDistance = Integer.MAX_VALUE;
		int newDistance; 
		int minID = -1;
		int unitID;
		 
		Unit unitBase = null; 
		List<Integer> baseCenterList = gameStatus.getUnitTypeList(UnitType.Terran_Command_Center);
		for (int i = 0; i < baseCenterList.size(); i++) {
			unitID = baseCenterList.get(i); 
			unitBase = game.getUnit(unitID);
			 
			if (MicroEconomy.isSiteSpaceAvailable(game, unitBase)) {
				newDistance = worker.getDistance(unitBase);
				if (newDistance<minDistance) {
					minDistance = newDistance; 
					minID = unitID; 
				}
			}
		}
		
		if (minID>-1) {
			unitBase = game.getUnit(minID); 
		}
		
		MicroEconomy.assignWorker(game, unitBase, worker, minerals); 
		
	}
	
	private int calculateRequiredGasWorkers(Game game, int numberOfRefineries) {
		return numberOfRefineries*3;
	}
	
	private int calculateRequiredMineralWorkers(Game game, List<Integer> unitList) {
		List<Unit> mineralList = null; 
		int numOfMinerals = 0; 
		Unit gameUnit = null; 
		for (int i = 0; i < unitList.size() ; i++) {
			gameUnit = game.getUnit(unitList.get(i));
			mineralList = MicroEconomy.checkSurroundingMinerals(game, gameUnit);
			numOfMinerals = numOfMinerals + mineralList.size(); 
		}
		
		// visualization
		if (mineralList != null) {
			for (int j = 0; j < mineralList.size(); j++) {
				game.drawCircle(CoordinateType.Map,mineralList.get(j).getX(),
						mineralList.get(j).getY(),10,Color.Orange);	
			}
		}
		float requiredNumberOfWorkers = ((float) numOfMinerals * (float) 2.5);
		return (int) requiredNumberOfWorkers; 
	}
	
	public void executeBuildOrder(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, GameMaps gameMaps, Strategy strategy) {
		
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
	
	public void initialize(Game game, GameMaps gameMaps, GameStatus gameStatus) {	
		
		minerals.initializeOld(game);
		minerals.initialize(game);
		/*
		List<bwem.Base> baseList = gameMaps.getBWMap().getBases();
		TilePosition location;
		Site site;
		int counter = 0;
		for (bwem.Base base : baseList) {
			counter = counter + 1; 
			location =  base.getLocation();
			site = new Site();
			site.setLocation(location);
			site.setSiteNumber(counter);
			if (location.getX()==game.self().getStartLocation().getX()) {
				if (location.getY()==game.self().getStartLocation().getY()) {
					site.setOwner(game.self().getID());
				}
			}
			
			
			siteIDToSiteMap.put(counter, site);
			 
		}
		*/
	}
	
	public boolean isDistanceMiningAllowed() {
		return allowDistanceMining;
	}
	

	
 	public void maintainEconomy(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, Strategy strategy) {
		
		maintainWorkerCount(game, self, gameStatus, buildOrder);
		maintainWorkerActivity(game, gameStatus, minerals);
		if (strategy.getExpandStatus()==true){
			maintainGas(game,gameStatus, buildOrder);
		}
		maintainGasActivity(game,gameStatus,strategy);
		maintainSupply(game, buildOrder);
		//trackActivity(game, gameStatus); 
		//baseCenterList = gameStatus.getUnitTypeList(UnitType.Terran_Command_Center);
		
		// Loop through each site... 
		//updateResources(game); 
	}
	
	private void maintainGas(Game game, GameStatus gameStatus, BuildOrder buildOrder) {
		List<Integer> unitList = gameStatus.getUnitTypeList(UnitType.Terran_Command_Center);
		Unit unit;
		List<Unit> gasUnits;
		int numOfRefinery = 0; 
		int numOfGeysers = 0; 
		for (int i = 0; i<buildOrder.getBuildingQueueLength();i++) {
			if (buildOrder.getBuildingQueue(i)==UnitType.Terran_Refinery) {
				numOfRefinery = numOfRefinery + 1; 
			}
		}
		
		for (int i = 0; i < unitList.size(); i++) {
			unit = game.getUnit(unitList.get(i));
			gasUnits = MicroEconomy.checkSurroundingGas(game, unit);
			
			for (int j = 0; j < gasUnits.size(); j++) {
				if (gasUnits.get(j).getType()==UnitType.Resource_Vespene_Geyser) {
					numOfGeysers = numOfGeysers + 1;  										
				}
			}
			
			for (int j = 0; j < gasUnits.size(); j++) {
				if (gasUnits.get(j).getType()==UnitType.Resource_Vespene_Geyser) {
					
					if (numOfRefinery < numOfGeysers) {
						buildOrder.addToBuildingQueue(UnitType.Terran_Refinery, 0);
					}
					
				}
			}
			
			
		}
		
		
	}
	
	private void maintainGasActivity(Game game, GameStatus gameStatus, Strategy strategy) {
		Map<Integer,List<Integer>> gasWorkerMap = gameStatus.getGasBuildingWorkerMap();
		
		int numOfScouts = strategy.getReconnaissance().getScoutNumbers();
		
		int numOfWorkers = 0; 
		int workerID = -1; 
		Unit worker; 
		for (Map.Entry<Integer,List<Integer>> map : gasWorkerMap.entrySet()) {
			List<Integer> workerList = map.getValue();			
			numOfWorkers = workerList.size();
			if (numOfWorkers < 3) {
				for(int j = 0; j < (3 - numOfWorkers) ; j++) {
					
					for (int k = 0; k < gameStatus.getWorkerNumbers(); k++ ) {
						workerID = gameStatus.getWorkers(k);
						
						// use alternative to loop
						
							
						if(!strategy.getReconnaissance().isScout(workerID)){
							if (!workerList.contains(workerID)) {
								worker = game.getUnit(workerID);
								if (worker.isIdle() || worker.isGatheringMinerals()) {
									worker.gather(game.getUnit(map.getKey()));
									gameStatus.addGasWorker(map.getKey(), workerID);
									 
									break;
								}
							}
						}
						
					}					
				}
			}
		}
	}
	
	private void maintainSupply(Game game, BuildOrder buildOrder) {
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
				buildOrder.addToBuildingQueue(UnitType.Terran_Supply_Depot, 0);
			}	
		}
		
	}
	
	private void maintainWorkerActivity(Game game, GameStatus gameStatus, MineralsOld minerals) {
		int workerID = 0;
		Unit worker = null; 
		for (int i = 0; i < gameStatus.getWorkerNumbers(); i++) {
			workerID = gameStatus.getWorkers(i);
			worker = game.getUnit(workerID);
			if (worker.isIdle()) {
				minerals.oldAssignWorker(game, workerID);
				if (!worker.isGatheringMinerals()) {
					//worker.move(game.getStartLocations().get(2).toPosition());

				}
			}
		}
	}
	
	public void maintainWorkerCount(Game game, Player self, GameStatus gameStatus, BuildOrder buildOrder){
		
		int desiredSCVs = getDesiredNumberOfWorkers();
		int maxWorkers = getWorkerNumbersMax();
		int neededWorkers = 0; 
		neededWorkers = calculateRequiredMineralWorkers(game, gameStatus.getUnitTypeList(UnitType.Terran_Command_Center));
		neededWorkers = neededWorkers + calculateRequiredGasWorkers(game, gameStatus.getUnitTypeList(UnitType.Terran_Refinery).size());
		if (neededWorkers > desiredSCVs) {
			if (neededWorkers < maxWorkers) {
				setDesiredNumberOfWorkers(neededWorkers);
			}else {
				setDesiredNumberOfWorkers(maxWorkers);
			}
			
		}
		
		desiredSCVs = getDesiredNumberOfWorkers();
		
		int numWorkers = gameStatus.getWorkerNumbers();
		if (numWorkers < desiredSCVs ) {
			
			for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
				if (buildOrder.getUnitQueue(i)==UnitType.Terran_SCV) {
					numWorkers = numWorkers + 1; 
				}
			}
		}
		
		if (numWorkers < desiredSCVs) {
			buildOrder.addToUnitQueue(UnitType.Terran_SCV, 0);			
		}
	}
	
	private void relocateWorkers(Game game, GameStatus gameStatus, int quantity) {
		
		for (int i = 0; i < quantity; i++) {
			
		}
	}
	
	public void setDesiredNumberOfWorkers(int numOfWorkers) {
		desiredNumberOfWorkers = numOfWorkers; 
	}
	
	public void setDistanceMiningPermission(boolean truefalse) {
		allowDistanceMining = truefalse;
	}
	
	public void setWorkerNumbersMax(int num) {
		desiredMaxNumberOfWorkers = num;
	}
	
	public void setWorkerNumbersGas(int workerNum) {
		numberOfGasGatherers = workerNum; 
	}
	
	public void setWorkerNumbersMinerals(int workerNum) {
		numberOfMineralGatherers = workerNum;
	}
	
	private void siteWorkerSpace() {
		
	}
	
	private void trackActivity(Game game, GameStatus gameStatus) {
		numberOfMineralGatherers = 0; 
		numberOfGasGatherers = 0; 
		Unit unit = null; 
		for (int i = 0 ; i < gameStatus.getWorkerNumbers(); i++) {
			unit = game.getUnit(gameStatus.getWorkers(i));
			if (unit.isGatheringGas()) {
				numberOfGasGatherers = numberOfGasGatherers + 1; 
			}
			
			if (unit.isGatheringGas()) {
				numberOfMineralGatherers = numberOfMineralGatherers + 1; 	
			}
			
			if (unit.isIdle()) {
				numberOfIdleWorkers = numberOfIdleWorkers + 1; 
			}
			 
		}
	}
	
		
	public void update(Game game, GameStatus gameStatus, Unit unit) {
		if (unit.getType().isWorker() && (unit.getPlayer()==game.self())) {
			if (unit.exists()) {
				assignSite(game, gameStatus, unit); 
			}else {
				updateRemove(game,unit); 
			}
		}
		updateBaseMaps(game,unit);
		 
	}

	
	private void removeBaseMaps(Game game, Unit unitBase) {
		
		if(unitBase.getType()==UnitType.Terran_Command_Center
				&& unitBase.getPlayer()==game.self()) {
			removeBaseResourceMaps(game,unitBase);
			removeBaseWorkerMaps(game,unitBase);
		}
	}
	
	private void removeBaseResourceMaps(Game game, Unit unit) {
		
		if(unit.getType()==UnitType.Terran_Command_Center
				&& unit.getPlayer()==game.self()) {
			int baseID = unit.getID();
			 
			List<Integer> resourceIDList = baseIDToResourceListMap.get(baseID); 
			for (int i = 0; i<resourceIDList.size(); i++) {				
				resourceIDToBaseIDMap.remove(resourceIDList.get(i));  
			}
						
			baseIDToResourceListMap.remove(baseID); 
		}
		
		if (unit.getType().isMineralField() || 
				(unit.getType().isRefinery() && unit.getPlayer()==game.self())) {
			// remove mineral from set
			int resourceID = unit.getID();
			int baseID = resourceIDToBaseIDMap.get(resourceID);
			
			List<Integer> resourceIDList = baseIDToResourceListMap.get(baseID); 
			for (int i = 0; i<resourceIDList.size(); i++) {
				if (resourceIDList.get(i)==resourceID) {
					resourceIDList.remove(i); 
					break;
				}
			}
			baseIDToResourceListMap.replace(baseID, resourceIDList);
			
			resourceIDToBaseIDMap.remove(resourceID); 
		}
	}
	
	private void removeBaseWorkerMaps(Game game, Unit unit) {
		if (unit.getPlayer()==game.self()) {
			if (unit.getType()==UnitType.Terran_Command_Center) {
				int baseID = unit.getID();
				 
				List<Integer> workerIDList = siteIDToWorkerListMap.get(baseID); 
				for (int i = 0; i<workerIDList.size(); i++) {				
					workerIDToSiteIDMap.remove(workerIDList.get(i));  
				}
							
				siteIDToWorkerListMap.remove(baseID);
			}
			
		
			if (unit.getType().isWorker()) {
				int workerID = unit.getID();
				int baseID = workerIDToSiteIDMap.get(workerID);
				
				List<Integer> workerIDList = siteIDToWorkerListMap.get(baseID); 
				for (int i = 0; i<workerIDList.size(); i++) {
					if (workerIDList.get(i)==workerID) {
						workerIDList.remove(i); 
						break;
					}
				}
				siteIDToWorkerListMap.replace(baseID, workerIDList);
				
				workerIDToSiteIDMap.remove(workerID); 
			}
		}
		
	}
	
	private void updateBaseMaps(Game game, Unit unit) {
		
		if (unit.exists()) {
			if (!unit.isLifted()) {
				addToBaseMaps(game,unit);
			}else {
				removeBaseMaps(game,unit);
			}
		}else {
			removeBaseMaps(game,unit);
		}		
	}
	
	private void updateRemove(Game game, Unit unit) {
		if (unit.getType().isWorker()) {
			if (!unit.exists()) {
				minerals.oldRemoveWorker(unit);
			}			
		}
	}
	
	
}
