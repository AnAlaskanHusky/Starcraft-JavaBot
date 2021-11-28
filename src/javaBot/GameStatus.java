package javaBot;
	import java.util.*;
	
	import bwapi.*;

public class GameStatus {
	
	// Recognized Units
	private List<UnitType> recognizedUnits = initializeRecognizedUnits();
	
	// workers
	private LinkedList<Integer> listOfWorkers = new LinkedList<Integer>();

	
	// list of military units
	private LinkedList<Integer> listOfBattlecruisers = new LinkedList<Integer>();	
	private LinkedList<Integer> listOfDropships = new LinkedList<Integer>();
	private LinkedList<Integer> listOfFirebats = new LinkedList<Integer>();
	private LinkedList<Integer> listOfGhosts = new LinkedList<Integer>();
	private LinkedList<Integer> listOfGoliaths = new LinkedList<Integer>();
	private LinkedList<Integer> listOfMarines = new LinkedList<Integer>();
	private LinkedList<Integer> listOfMedics = new LinkedList<Integer>();
	private LinkedList<Integer> listOfScienceVessels = new LinkedList<Integer>();
	private LinkedList<Integer> listOfTanks = new LinkedList<Integer>();	
	private LinkedList<Integer> listOfValkyries = new LinkedList<Integer>();
	private LinkedList<Integer> listOfVultures = new LinkedList<Integer>();
	private LinkedList<Integer> listOfWraiths = new LinkedList<Integer>();
	
	private LinkedList<Integer> listOfGasBuildings = new LinkedList<Integer>();
	
	LinkedList<Integer> listOfOldGasBuildings = new LinkedList<Integer>();
	
	private LinkedList<Integer> listOfBuildings = new LinkedList<Integer>(); 
	private LinkedList<TilePosition> listOfBuildingLocations = new LinkedList<TilePosition>();
	
	private LinkedList<Integer> listOfAcademies = new LinkedList<Integer>();
	private LinkedList<Integer> listOfArmories = new LinkedList<Integer>();
	private LinkedList<Integer> listOfBarracks = new LinkedList<Integer>();
	private LinkedList<Integer> listOfBunkers = new LinkedList<Integer>(); 
	private LinkedList<Integer> listOfCommandCenters = new LinkedList<Integer>();
	private LinkedList<Integer> listOfEngineeringBays = new LinkedList<Integer>();
	private LinkedList<Integer> listOfFactories = new LinkedList<Integer>();
	private LinkedList<Integer> listOfScienceFacilities = new LinkedList<Integer>();
	private LinkedList<Integer> listOfStarports = new LinkedList<Integer>();

	private LinkedList<Integer> listOfSupplyDepot = new LinkedList<Integer>();	
	private LinkedList<Integer> listOfTurrets = new LinkedList<Integer>();
		
	private LinkedList<Integer> listOfComSats = new LinkedList<Integer>();
	private LinkedList<Integer> listOfNuclearSilos = new LinkedList<Integer>();
	
	private LinkedList<Integer> listOfMachineShops = new LinkedList<Integer>();

	private LinkedList<Integer> listOfControlTowers = new LinkedList<Integer>();
	
	private LinkedList<Integer> listOfCovertOps = new LinkedList<Integer>();
	private LinkedList<Integer> listOfPhysicsLabs = new LinkedList<Integer>();


	
	
	// HashMaps
	private HashMap<Integer,List<Integer>> gasBuildingWorkerMap = initializeGasBuildingWorkerMap(); 
	private HashMap<UnitType,LinkedList<Integer>> unitBuildingMap = initializeUnitBuildingMap(); 
	private HashMap<UnitType,LinkedList<Integer>> unitTypeListMap = initializeUnitTypeListMap();
	
	
	public void addGasWorker(int gasBuildingID, int unitID) {
		List<Integer> unitList = gasBuildingWorkerMap.get(gasBuildingID);
		unitList.add(unitID);
	}
	
	public HashMap<Integer,List<Integer>> getGasBuildingWorkerMap() {
		return gasBuildingWorkerMap;		
	}
	
	public List<Integer> getGasBuildingWorkers(int gasBuildingID) {
		return gasBuildingWorkerMap.get(gasBuildingID);		
	}
	
	public List<Integer> getListOfBuildings(){
		return listOfBuildings; 
	}
	

	
	public List<Integer> getUnitTrainingBuildings(UnitType unitType){
		List<Integer> list = unitBuildingMap.get(unitType); 
		
		return list;
	}
	
	public int getWorkers(int index) {
		return listOfWorkers.get(index);		
	}
	
	public int getWorkerNumbers() {
		return listOfWorkers.size();
	}
	

	

	
	public List<Integer> getUnitTypeList(UnitType unitType){
		return unitTypeListMap.get(unitType);
	}

	private HashMap<Integer,List<Integer>> initializeGasBuildingWorkerMap(){
		HashMap<Integer,List<Integer>> hashMap = new HashMap<Integer,List<Integer>>();
		return hashMap;
	}
	
	private List<UnitType> initializeRecognizedUnits(){
		List<UnitType> mappedUnits = new LinkedList<UnitType>();

		//Add Ons
		// Command Center
		mappedUnits.add(UnitType.Terran_Comsat_Station);
		mappedUnits.add(UnitType.Terran_Nuclear_Silo);
		// Factory
		mappedUnits.add(UnitType.Terran_Machine_Shop);		
		// Starport
		mappedUnits.add(UnitType.Terran_Control_Tower);		
		// Science Facility
		mappedUnits.add(UnitType.Terran_Covert_Ops);
		mappedUnits.add(UnitType.Terran_Physics_Lab);
	
	
		// Buildings
		mappedUnits.add(UnitType.Terran_Academy);
		mappedUnits.add(UnitType.Terran_Armory);
		mappedUnits.add(UnitType.Terran_Barracks);
		mappedUnits.add(UnitType.Terran_Bunker);
		mappedUnits.add(UnitType.Terran_Command_Center);
		mappedUnits.add(UnitType.Terran_Engineering_Bay);
		mappedUnits.add(UnitType.Terran_Factory);
		mappedUnits.add(UnitType.Terran_Missile_Turret);
		mappedUnits.add(UnitType.Terran_Refinery);
		mappedUnits.add(UnitType.Terran_Science_Facility);
		mappedUnits.add(UnitType.Terran_Starport);
		mappedUnits.add(UnitType.Terran_Supply_Depot);
		
		// Units
		mappedUnits.add(UnitType.Terran_Battlecruiser);
		mappedUnits.add(UnitType.Terran_Dropship);
		mappedUnits.add(UnitType.Terran_Firebat);
		mappedUnits.add(UnitType.Terran_Ghost);
		mappedUnits.add(UnitType.Terran_Goliath);
		mappedUnits.add(UnitType.Terran_Marine);
		mappedUnits.add(UnitType.Terran_Medic);
		mappedUnits.add(UnitType.Terran_Science_Vessel);
		mappedUnits.add(UnitType.Terran_SCV);
		mappedUnits.add(UnitType.Terran_Siege_Tank_Tank_Mode);
		mappedUnits.add(UnitType.Terran_Valkyrie);
		mappedUnits.add(UnitType.Terran_Vulture);		
		mappedUnits.add(UnitType.Terran_Wraith);
		
		return mappedUnits;
	}
	
	private HashMap<UnitType,LinkedList<Integer>> initializeUnitTypeListMap(){
		HashMap<UnitType,LinkedList<Integer>> hashMap = new HashMap<UnitType,LinkedList<Integer>>();
		
		//Add Ons
			// Command Center
		hashMap.put(UnitType.Terran_Comsat_Station,listOfComSats);
		hashMap.put(UnitType.Terran_Nuclear_Silo,listOfNuclearSilos);
			// Factory
		hashMap.put(UnitType.Terran_Machine_Shop,listOfMachineShops);		
			// Starport
		hashMap.put(UnitType.Terran_Control_Tower,listOfControlTowers);		
			// Science Facility
		hashMap.put(UnitType.Terran_Covert_Ops,listOfCovertOps);
		hashMap.put(UnitType.Terran_Physics_Lab,listOfPhysicsLabs);
		
		
		// Buildings
		hashMap.put(UnitType.Terran_Academy,listOfAcademies);
		hashMap.put(UnitType.Terran_Armory,listOfArmories);
		hashMap.put(UnitType.Terran_Barracks,listOfBarracks);
		hashMap.put(UnitType.Terran_Bunker,listOfBunkers);
		hashMap.put(UnitType.Terran_Command_Center,listOfCommandCenters);
		hashMap.put(UnitType.Terran_Engineering_Bay,listOfEngineeringBays);
		hashMap.put(UnitType.Terran_Factory,listOfFactories);
		hashMap.put(UnitType.Terran_Missile_Turret,listOfTurrets);
		hashMap.put(UnitType.Terran_Refinery,listOfGasBuildings );
		hashMap.put(UnitType.Terran_Science_Facility,listOfScienceFacilities );
		hashMap.put(UnitType.Terran_Starport,listOfStarports);
		hashMap.put(UnitType.Terran_Supply_Depot,listOfSupplyDepot);
		
		// Units
		hashMap.put(UnitType.Terran_Battlecruiser,listOfBattlecruisers);
		hashMap.put(UnitType.Terran_Dropship,listOfDropships);
		hashMap.put(UnitType.Terran_Firebat,listOfFirebats);
		hashMap.put(UnitType.Terran_Ghost,listOfGhosts);
		hashMap.put(UnitType.Terran_Goliath,listOfGoliaths);
		hashMap.put(UnitType.Terran_Marine,listOfMarines);
		hashMap.put(UnitType.Terran_Medic,listOfMedics);
		hashMap.put(UnitType.Terran_Science_Vessel,listOfScienceVessels);
		hashMap.put(UnitType.Terran_SCV,listOfWorkers);
		hashMap.put(UnitType.Terran_Siege_Tank_Tank_Mode,listOfTanks);
		hashMap.put(UnitType.Terran_Valkyrie,listOfValkyries);
		hashMap.put(UnitType.Terran_Vulture,listOfVultures);		
		hashMap.put(UnitType.Terran_Wraith,listOfWraiths);
		
		return hashMap; 
	}
	
	private HashMap<UnitType,LinkedList<Integer>> initializeUnitBuildingMap() {
		
		HashMap<UnitType,LinkedList<Integer>> hashMap = new HashMap<UnitType,LinkedList<Integer>>();

		// Command Center
		hashMap.put(UnitType.Terran_SCV,listOfCommandCenters);
		hashMap.put(UnitType.Terran_Comsat_Station,listOfCommandCenters);
		hashMap.put(UnitType.Terran_Nuclear_Silo,listOfCommandCenters);
		
		// Barracks
		hashMap.put(UnitType.Terran_Marine,listOfBarracks);
		hashMap.put(UnitType.Terran_Firebat,listOfBarracks);
		hashMap.put(UnitType.Terran_Medic,listOfBarracks);
		hashMap.put(UnitType.Terran_Ghost,listOfBarracks);
		
		// Factory
		hashMap.put(UnitType.Terran_Vulture,listOfFactories);
		hashMap.put(UnitType.Terran_Siege_Tank_Tank_Mode,listOfFactories);
		hashMap.put(UnitType.Terran_Goliath,listOfFactories);
		hashMap.put(UnitType.Terran_Machine_Shop,listOfFactories);		
		
		// Starports
		hashMap.put(UnitType.Terran_Wraith,listOfStarports);
		hashMap.put(UnitType.Terran_Dropship,listOfStarports);
		hashMap.put(UnitType.Terran_Science_Vessel,listOfStarports);
		hashMap.put(UnitType.Terran_Battlecruiser,listOfStarports);
		hashMap.put(UnitType.Terran_Valkyrie,listOfStarports);
		hashMap.put(UnitType.Terran_Control_Tower,listOfStarports);		
	
		// Silos
		hashMap.put(UnitType.Terran_Nuclear_Missile,listOfNuclearSilos);

		return hashMap;  
	}

	private boolean isExpectedUnit(UnitType unitType) {
		if (recognizedUnits.contains(unitType)==true) {
			return true;
		}else {
			return false; 
		}
		
	}
	
	public void updateListsOfUnits(Unit unit) {
		UnitType unitType = unit.getType(); 
		//LinkedList<Integer> unitList = unitTypeListMap.get(unitType);
		
		if (isExpectedUnit(unitType)) {
			if (unit.exists()) {
				
				unitTypeListMap.get(unitType).add(unit.getID());
				
				if (unitType.isBuilding()) {
					listOfBuildings.add(unit.getID());
					listOfBuildingLocations.add(unit.getTilePosition());
					if (unitType.canBuildAddon()) {
						//unit.getTilePosition().add
					}
					
					if (unitType==UnitType.Terran_Refinery) {
						// update gas building map
						List<Integer> linkedList = new LinkedList<Integer>(); 
						gasBuildingWorkerMap.put(unit.getID(),linkedList);
					}			
				}
				
			}else {
				
				// circulate through list -- see what stuff was destroyed...
				
				//int listPosition = unitTypeListMap.get(unitType).indexOf(unit.getID()); 
				//unitTypeListMap.get(unitType).remove(listPosition);
					for (int i = 0; i<unitTypeListMap.get(unitType).size(); i++) {
						if (unitTypeListMap.get(unitType).get(i)==unit.getID()) {
							unitTypeListMap.get(unitType).remove(i); 
						}
					}
					
					
					if (unitType.isWorker()) {
						// check if worker was mining gas
						removeGasWorker(unit.getID());
					}else {
						if (unitType.isBuilding()) {
							int unitIndex = listOfBuildings.indexOf(unit.getID());
							listOfBuildings.remove(unitIndex);					
							
							if (unitType==UnitType.Terran_Refinery) {
								// update gas building map
								gasBuildingWorkerMap.remove(unit.getID());
							}
						}	
					}
				
			}
		}
		//unitTypeListMap.put(unit.getType(), unitList);
		
	}
	
/*
	public void updateListsOfUnits(Player self) {
		listOfWorkers.clear();
		listOfGasBuildings.clear();
		
		listOfBuildings.clear();
		listOfCommandCenters.clear();
		listOfBarracks.clear();
		listOfFactories.clear();
		
		mineralGatherers = 0; 
		gasGatherers = 0; 
		
		for (Unit myUnit : self.getUnits()) {
			if(myUnit.getType().isWorker()){
				listOfWorkers.add(myUnit.getID());
				if(myUnit.isGatheringMinerals()) {
					mineralGatherers = mineralGatherers + 1; 
				}
				
				if(myUnit.isGatheringGas()) {
					gasGatherers = gasGatherers + 1; 
				}
			}
			
			if(myUnit.getType().isBuilding()){
				listOfBuildings.add(myUnit.getID());
			}
			
			if(myUnit.getType()==UnitType.Terran_Refinery) {
				listOfGasBuildings.add(myUnit.getID());
			}
			
			if(myUnit.getType()==UnitType.Terran_Command_Center) {
				listOfCommandCenters.add(myUnit.getID());
			}			

			if(myUnit.getType()==UnitType.Terran_Supply_Depot) {
				listOfSupplyDepot.add(myUnit.getID());
			}			

			if(myUnit.getType()==UnitType.Terran_Barracks) {
				listOfBarracks.add(myUnit.getID());
			}			
			
			if(myUnit.getType()==UnitType.Terran_Factory) {
				listOfFactories.add(myUnit.getID());
			}
			
			if(myUnit.getType()==UnitType.Terran_Starport) {
					listOfStarports.add(myUnit.getID());
			}
		}
	}
*/	
	//public void updateListOfOldGasBuildings() {
	//	listOfOldGasBuildings.clear();
	//	for (int i = 0; i < listOfGasBuildings.size(); i++) {
	//		listOfOldGasBuildings.add(listOfGasBuildings.get(i));
	//	}
	//}
	
	public void pruneListOfOldGasBuildings() {
		for (int i = 0; i < listOfOldGasBuildings.size(); i++) {
			if (listOfGasBuildings.contains(listOfOldGasBuildings.get(i))) {
				listOfOldGasBuildings.remove(i);
			}
		}
	}
	

	
	public void removeGasWorker(int unitID) {
		//LinkedList<Integer> unitList = new LinkedList<Integer>();
		boolean unitFound = false; 
		for (Map.Entry<Integer,List<Integer>> map : gasBuildingWorkerMap.entrySet()) {
			//unitList = map.getValue(); 
			for (int i = 0; i < map.getValue().size(); i++) {
				if (map.getValue().get(i)==unitID) {
					// remove for linkedlist (id issue, change to remove i instead of unitID) 
					map.getValue().remove(i);
					gasBuildingWorkerMap.put(map.getKey(), map.getValue());
					
					unitFound = true;
					break;
				}
			}
			
			if (unitFound) {
				break;
			}
		}
	}
	
	

	
}
