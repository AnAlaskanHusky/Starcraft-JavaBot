package javaBot;

import bwapi.*;
import java.util.*;


public class Site {
	
	// metaData
	private int ownerPlayerID = -1; 
	private TilePosition location = null; 
	private Region region = null; 
	private int siteNumber = -1; 
	
	private boolean needWorkers = false; 
	// resources and workers
	private List<Integer> gasGeysers = new LinkedList<Integer>();

	private List<Integer> workers =  new LinkedList<Integer>();
	
	// infrastructure
	private List<Integer> buildingList = new LinkedList<Integer>();
	private List<Integer> commandBuilding = new LinkedList<Integer>(); 
	private List<Integer> supplyBuildings = new LinkedList<Integer>();
	
	
	// hashmaps
	private HashMap<UnitType,List<Integer>> productionFacilityMap = initializeProductionFacilityMap(); 
	private HashMap<UnitType,List<Integer>> defenseStructureMap = initializeDefenseStructureMap();
	
	// mineral -> worker, worker -> mineral
	private HashMap<Integer,List<Integer>> mineralIDToWorkerListsMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> workerIDToMineralIDMap = new HashMap<Integer,Integer>();
		
	// gas -> worker, worker -> gas
	private HashMap<Integer,List<Integer>> gasIDToWorkerListsMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> workerIDToGasIDMap = new HashMap<Integer,Integer>();

	
	public TilePosition getLocation() {
		return location; 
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
	
	
	public void assignWorker(Unit resourceUnit, Unit worker){
		int resourceID = resourceUnit.getID(); 
		int workerID = worker.getID();
		
		worker.gather(resourceUnit);
		if(resourceUnit.getType().isMineralField()) {
			if (!workerIDToMineralIDMap.containsKey(workerID)) {
				
					workerIDToMineralIDMap.put(workerID, resourceID);
				
			}else {
				workerIDToMineralIDMap.replace(workerID, resourceID);
			}
				
			List<Integer> workerIDList = mineralIDToWorkerListsMap.get(resourceID);
			workerIDList.add(workerID);
			mineralIDToWorkerListsMap.replace(resourceID, workerIDList);
		}else if (resourceUnit.getType().isRefinery()) {
			if (!workerIDToGasIDMap.containsKey(workerID)) {
				
				workerIDToGasIDMap.put(workerID, resourceID);
			
			}else {
				workerIDToGasIDMap.replace(workerID, resourceID);
			}
				
			List<Integer> workerIDList = gasIDToWorkerListsMap.get(resourceID);
			workerIDList.add(workerID);
			gasIDToWorkerListsMap.replace(resourceID, workerIDList);
		}
	}
	
	public void removeWorker(Unit unit) {

		if (unit.getType().isMineralField()) {
			int resourceID = unit.getID(); 
			List<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
			for (int i = 0; i<workerList.size(); i++){
				// instead of replace ("null" the set to be cheaper)
				workerIDToMineralIDMap.replace(workerList.get(i),null); 
			}
			// is it a good idea to remove the old mineral list? 
			// too computationally intensive? 
			mineralIDToWorkerListsMap.remove(resourceID);			
		}
		
		
		if(unit.getType().isWorker()) {
			int workerID = unit.getID(); 
			int resourceID;
			if(workerIDToMineralIDMap.get(workerID)!=null) {
				resourceID = workerIDToMineralIDMap.get(workerID); 
				List<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
				for (int i = 0; i<workerList.size(); i++){
					workerList.remove(workerID); 
				}
				
				mineralIDToWorkerListsMap.replace(resourceID, workerList);
			}else if (workerIDToGasIDMap.get(workerID)!=null){
					resourceID = workerIDToGasIDMap.get(workerID);
					List<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
					for (int i = 0; i<workerList.size(); i++){
						workerList.remove(workerID); 
					}
					gasIDToWorkerListsMap.replace(resourceID, workerList);				
			}
			
		}
		
		// untested
		if (unit.getType().isRefinery()) {
			int resourceID = unit.getID(); 
			List<Integer> workerList = gasIDToWorkerListsMap.get(resourceID);
			for (int i = 0; i<workerList.size(); i++){
				// instead of replace ("null" the set to be cheaper)
				workerIDToGasIDMap.replace(workerList.get(i),null); 
			}
			// gasID's worker list is nulled. .  
			// too computationally intensive? 
			gasIDToWorkerListsMap.replace(resourceID, null);	
		}
	}
	
	public void update(Unit unit) {
		if (unit.exists()) {
			
		}else {
			
		}
	}
	
}
