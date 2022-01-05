package economy;

import bwapi.*;
import java.io.File;  // Import the File class
import java.io.IOException;  // Import the IOException class to handle errors
import java.io.FileNotFoundException;  // Import this class to handle errors
import java.util.HashMap;
import java.util.Scanner; // Import the Scanner class to read text files
import javaBot.GameStatus;


public class BuildOrder {
	private int arraySize = 100; 
	private int researchSize = 12;
	
	private UnitType[] buildingQueue = new UnitType[arraySize];
	private int[] buildingSupply = new int[arraySize];
	private int[] workerAssigned = new int[arraySize];
	private TilePosition[] assignedTile = new TilePosition[arraySize];
	private int[] buildingSiteLocation = new int[arraySize];
	private boolean[] buildingUnderConstruction = new boolean[arraySize];

	
	private UnitType[] unitQueue = new UnitType[arraySize];
	private int[] unitSupply = new int[arraySize];
	private int[] unitSiteLocation = new int[arraySize];
	private int[] unitFacility = new int[arraySize]; 
	private boolean[] unitUnderConstruction = new boolean[arraySize];

	private UpgradeType[] upgradeQueue = new UpgradeType[researchSize];
	private int[] upgradeSupply = new int[researchSize];
	private boolean[] upgradeUnderResearch = new boolean[researchSize];
	private int[] upgradeFacility = new int[researchSize];
	
	private TechType[] abilityQueue = new TechType[researchSize];
	private int[] abilitySupply = new int[researchSize];
	private boolean[] abilityUnderResearch = new boolean[researchSize];
	private int[] abilityFacility = new int[researchSize];
	
	public void addToAbilityQueue(TechType techType, int supplyCount) {
		for (int i = 0; i < abilityQueue.length; i++) {			
			if (abilityQueue[i] == null ) {				
				abilityQueue[i] = techType; 
				abilitySupply[i] = supplyCount; 
				break;
			}
		}
	}

	public void addToAbilityFacility(int place, int facilityID) {
		abilityFacility[place] = facilityID; 
	}
	
	public void addToBuildingQueue(UnitType unitType, int supplyCount) {
		for (int i = 0; i < buildingQueue.length; i++) {
			if (buildingQueue[i]==null) {
				buildingQueue[i] = unitType; 
				buildingSupply[i] = supplyCount; 
				break;
			}
		}
	}
	
	private void addToBuildingQueue(UnitType unitType, int supplyCount, int siteNumber) {
		for (int i = 0; i < buildingQueue.length; i++) {
			if (buildingQueue[i]==null) {
				buildingQueue[i] = unitType; 
				buildingSupply[i] = supplyCount; 
				buildingSiteLocation[i] = siteNumber; 
				break;
			}
		}
	}
	
	public void addToQueue(UnitType unitType, int supplyCount, int siteNumber) {
		if (unitType.isBuilding()){
			addToBuildingQueue(unitType,supplyCount,siteNumber); 
		}else{
			addToUnitQueue(unitType,supplyCount,siteNumber); 
		}
	}
	
	public void addToUnitFacility(int place, int facilityID) {
		unitFacility[place] = facilityID; 
	}
	
	public void addToUnitQueue(UnitType unitType, int supplyCount) {
		for (int i = 0; i < unitQueue.length; i++) {
			
			if (unitQueue[i] == null ) {
				
				unitQueue[i] = unitType; 
				unitSupply[i] = supplyCount; 
				break;
			}
		}
	}
	
	private void addToUnitQueue(UnitType unitType, int supplyCount, int siteNumber) {
		for (int i = 0; i < unitQueue.length; i++) {
			
			if (unitQueue[i] == null ) {
				
				unitQueue[i] = unitType; 
				unitSupply[i] = supplyCount; 
				break;
			}
		}
	}
	
	public void addToUpgradeFacility(int place, int facilityID) {
		upgradeFacility[place] = facilityID; 
	}
	
	public void addToUpgradeQueue(UpgradeType upgradeType, int supplyCount) {
		for (int i = 0; i < upgradeQueue.length; i++) {			
			if (upgradeQueue[i] == null ) {				
				upgradeQueue[i] = upgradeType; 
				upgradeSupply[i] = supplyCount; 
				break;
			}
		}
	}

	public void assignSite(int indexLocation, int siteNumber) {
		buildingSiteLocation[indexLocation] = siteNumber; 
	}
	
	public void assignTile(int indexLocation, TilePosition tilePosition) {
		assignedTile[indexLocation] = tilePosition; 
	}
	
	public void assignWorker(int indexLocation, int workerID) {
		workerAssigned[indexLocation] = workerID; 
	}
	
	private void bubble() {
		// moves the entries in the arrays forward, reducing need to search entire array
		for (int i = 0 ; i < arraySize; i++) {
			
		}
	}

	public int getAbilityFacility(int indexLocation) {
		return abilityFacility[indexLocation];
	}
	
	public TechType getAbilityQueue(int indexLocation) {
		return abilityQueue[indexLocation];
	}
	
	public int getAbilityQueueLength() {
		return abilityQueue.length;
	}
	
	public int getAbilitySupply(int indexLocation) {
		return abilitySupply[indexLocation];
	}

	
	public int getAssignedWorker(int indexLocation) {
		return workerAssigned[indexLocation];
	}
	
	public UnitType getBuildingQueue(int indexLocation) {
		return buildingQueue[indexLocation];
	}
	
	public int getBuildingQueueLength() {
		return buildingQueue.length;
	}
	
	public int getBuildingSupply(int indexLocation) {
		return buildingSupply[indexLocation];
	}
	
	public TilePosition getAssignedTile(int indexLocation) {
		return assignedTile[indexLocation];
	}
	
	public int getBuildingSiteNumber(int indexLocation) {
		return buildingSiteLocation[indexLocation];
	}
	
	public UnitType getUnitQueue(int indexLocation) {
		return unitQueue[indexLocation];
	}
	
	public int getUnitQueueLength() {
		return unitQueue.length;
	}
	
	public int getUnitSiteNumber(int indexLocation) {
		return unitSiteLocation[indexLocation];
	}
	
	public int getUnitSupply(int indexLocation) {
		return unitSupply[indexLocation];
	}
	
	public int getUpgradeFacility(int indexLocation) {
		return upgradeFacility[indexLocation];
	}
	
	public UpgradeType getUpgradeQueue(int place) {
		return upgradeQueue[place];
	}
	
	public int getUpgradeQueueLength() {
		return upgradeQueue.length;
	}
	
	public int getUpgradeSupply(int indexLocation) {
		return upgradeSupply[indexLocation];
	}

	public boolean isAbilityUnderResearch(int place) {
		return abilityUnderResearch[place]; 
	}
	
	public boolean isBuildingUnderConstruction(int place) {
		return buildingUnderConstruction[place];
	}

	public boolean isUnitUnderConstruction(int place) {
		return unitUnderConstruction[place];
	}
	
	public boolean isUpgradeUnderResearch(int place) {
		return upgradeUnderResearch[place]; 
	}
	
	public boolean inBuildingQueue(UnitType unitType) {
		for (int i = 0; i < buildingQueue.length; i++) {
			if (buildingQueue[i]==unitType){
				return true; 
			}
		}
		
		return false; 
	}
	
	public void initialize(String filePath, int siteNumber){
		//String filePath = "src/buildOrderList/1_test.txt";
		//String filePath = "src/buildOrderList/2_addOnTest.txt";
		
		for (int i = 0; i < workerAssigned.length; i++) {
			workerAssigned[i] = -1;
		}
		
		try {
	        File myObj = new File(filePath);
	        Scanner myReader = new  Scanner(myObj);
	        int spaceLocation = 0; 
	        int counterBuilding = 0;
	        int counterUnit = 0;
	        
	        while (myReader.hasNextLine()) {
	          String data = myReader.nextLine();
	          if (data.length()>0){
		          spaceLocation = data.indexOf(" ");
		          if (UnitType.valueOf(data.substring(spaceLocation + 1)).isBuilding()) {
		          	buildingSupply[counterBuilding] = Integer.parseInt(data.substring(0, spaceLocation));
		          	buildingQueue[counterBuilding] = UnitType.valueOf(data.substring(spaceLocation + 1));
		          	buildingSiteLocation[counterBuilding] = siteNumber; 
		          	counterBuilding = counterBuilding + 1;
		          }else {
		        	  unitSupply[counterUnit] = Integer.parseInt(data.substring(0, spaceLocation));
		        	  unitQueue[counterUnit] = UnitType.valueOf(data.substring(spaceLocation + 1));
		        	  unitSiteLocation[counterUnit] = siteNumber;
		        	  counterUnit = counterUnit + 1;  
		          }
		          
	          }
	        }
	        myReader.close();
	      } catch (FileNotFoundException e) {
	        System.out.println("An error occurred.");
	        e.printStackTrace();
	      }
		for (int i = 0; i < buildingUnderConstruction.length; i++) {
			buildingUnderConstruction[i] = false; 
			unitUnderConstruction[i] = false; 
		}		
	    
		for (int i = 0; i < upgradeUnderResearch.length; i++) {
			upgradeFacility[i] = -1; 
			upgradeUnderResearch[i] = false;
			abilityFacility[i] = -1; 
			abilityUnderResearch[i] = false; 
		}
		
	}
	
	public boolean isWorkerAssigned(int unitID){
		for (int i = 0; i < workerAssigned.length; i++) {
			if (workerAssigned[i]==unitID) {
				return true;
			}
		}
		
		return false; 
	}

	
	public int numberOfUnitQueued(UnitType unitType) {
		int unitQueued = 0; 
		if (unitType.isBuilding()) {
			for (int i = 0; i < getBuildingQueueLength(); i++) {
				if(getBuildingQueue(i)==unitType) {
					unitQueued = unitQueued + 1; 
				}			
			}
		}else {
			for (int i = 0; i < getUnitQueueLength(); i++) {
				if(getUnitQueue(i)==unitType) {
					unitQueued = unitQueued + 1; 
				}			
			}
		}
		
		return unitQueued;
	}
	
	public void removeFromAbilityFacility(int place) {
		abilityFacility[place] = -1; 
	}
	
	public void removeFromAbilityQueue(TechType techType) {
		for (int i = 0; i < abilityQueue.length; i++) {
			if (abilityQueue[i]==techType) {
				abilityQueue[i] = null;
				abilitySupply[i] = 0; 
				abilityUnderResearch[i] = false; 
				abilityFacility[i] = -1; 
				break; 
			}
		}
	}
	
	public void removeFromQueue(UnitType unitType) {
		if (unitType.isBuilding()) {
			for (int i = 0; i < buildingQueue.length; i++) {
				if(buildingQueue[i]==unitType) {
					buildingQueue[i] = null;
					buildingSupply[i] = 0;
					workerAssigned[i] = -1;
					assignedTile[i] = null;
					buildingSiteLocation[i] = -1; 
					buildingUnderConstruction[i] = false; 
					break;
				}
			}
		}else {
			
		}
	}
	
	public void removeFromQueue(Player self, Unit unit, GameStatus gameStatus) {
		UnitType unitType = unit.getType(); 
		if (unitType.isBuilding()){
			for (int i = 0; i < buildingQueue.length; i++) {
				if (buildingQueue[i]==unitType) {
					if (self.supplyUsed()>=buildingSupply[i]) {
						
						// for refinery builders
						if (unitType == UnitType.Terran_Refinery) {
							// add actual worker
							gameStatus.addGasWorker(unit.getID(), workerAssigned[i]);
						}
						
						// free queue
						buildingQueue[i] = null;
						buildingSupply[i] = 0;
						workerAssigned[i] = -1;
						assignedTile[i] = null;
						buildingSiteLocation[i] = -1; 
						buildingUnderConstruction[i] = false; 
						break;
					}
				}
			}
		}else {
			for (int i = 0; i < unitQueue.length; i++) {
				if (unitQueue[i]==unitType) {
					if (self.supplyUsed()>=unitSupply[i]) {
						unitQueue[i] = null;
						unitSupply[i] = 0;
						unitSiteLocation[i] = -1; 
						unitUnderConstruction[i] = false;
						unitFacility[i] = -1; 
						break;
					}
				}
			}
		}
	}
	
	public void removeFromUpgradeFacility(int place) {
		upgradeFacility[place] = -1; 
	}
	
	public void removeFromUpgradeQueue(UpgradeType upgradeType) {
		for (int i = 0; i < upgradeQueue.length; i++) {
			if (upgradeQueue[i]==upgradeType) {
				upgradeQueue[i] = null;
				upgradeSupply[i] = 0; 
				upgradeUnderResearch[i] = false; 
				upgradeFacility[i] = -1; 
				break; 
			}
		}
	}
	
	public void setBuildingUnderConstruction(int place, boolean truefalse ) {
		if (place > -1 && place < arraySize) {
			buildingUnderConstruction[place] = truefalse; 
		}
	}
	

	
	public void underConstructionUpdate(Game game, Unit unit) {
		UnitType unitType = unit.getType(); 
		//workerAssigned[0];
		//buildingSupply[0];
		if(unitType.isBuilding()) { 
			for (int i = 0; i < buildingQueue.length; i++) {
				if (buildingQueue[i]==unitType) {
					
					// is it 2x ? 
					if (2*buildingSupply[i]<=game.self().supplyUsed()) {
						if (workerAssigned[i]>-1) {
							if (game.getUnit(workerAssigned[i]).isConstructing()) {
								buildingUnderConstruction[i] = true; 
								break; 
							}
						}
					}
				}
			}
		}else {
			for (int i = 0; i < unitQueue.length; i++) {
				if (unitQueue[i]==unitType) {
					
					// is it 2x ? 
					if (2*unitSupply[i]<=game.self().supplyUsed()) {
						if (unitFacility[i]>-1) {
							if (game.getUnit(unitFacility[i]).isTraining()) {							
								buildingUnderConstruction[i] = true; 
								break; 
							}
						}
					}
				}
			}

		}
		
	}
	
}
