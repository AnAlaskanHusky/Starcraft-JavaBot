package economy;
	import java.util.*;
	import bwapi.*;
	

public class MineralsOld {
	private int[][] mineralGathererArrayOld = new int[1000][4];
	private int[][] mineralGathererArray = new int[1000][4];
	
	// mineralGatherer Array: 
	// <mineral ID>, <base ID>, <worker 1 ID>, <worker 2 ID>, <worker 3 ID>
	private HashMap<Integer,List<Integer>> mineralIDToWorkerListsMap = new HashMap<Integer,List<Integer>>();	
	private HashMap<Integer,Integer> workerIDToMineralIDMap = new HashMap<Integer,Integer>();
	//LinkedList<Integer,LinkedList<Integer>> mineralGathererArray = new LinkedList<Integer,LinkedList<Integer>>(); 

	public void initialize(Game game) {		
		for (Unit mineralPatch : game.getMinerals()) {
			int mineralID = mineralPatch.getID(); 
			mineralIDToWorkerListsMap.put(mineralID, new LinkedList<Integer>());			
		} 
	}
	
	public void initializeOld(Game game) {
		int counter = 0; 
		for (int i = 0; i < mineralGathererArrayOld.length; i++) {
			for (int j = 0; j < 4; j++) {
				mineralGathererArrayOld[i][j] = -1;
				mineralGathererArray[i][j] = -1; 
			}
		}
		
		for (Unit mineralPatch : game.getMinerals()) {
			mineralGathererArrayOld[counter][0] = mineralPatch.getID();
			mineralGathererArray[counter][0] = mineralPatch.getID();
			counter = counter + 1; 
		}
	}

	public void assignWorker(Unit resourceUnit, Unit worker){
		int resourceID = resourceUnit.getID(); 
		int workerID = worker.getID();
		
		worker.gather(resourceUnit);
		if (workerIDToMineralIDMap.get(workerID)==null) {
			workerIDToMineralIDMap.put(workerID, resourceID);
		}else {
			workerIDToMineralIDMap.replace(workerID, resourceID);
		}
			
		List<Integer> workerIDList = mineralIDToWorkerListsMap.get(resourceID);
		workerIDList.add(workerID);
		mineralIDToWorkerListsMap.replace(resourceID, workerIDList);
	}
	
	
	public void assignWorkers(Unit resourceUnit, Unit worker){
		int resourceID = resourceUnit.getID(); 
		int workerID = worker.getID();
		worker.gather(resourceUnit);
		
		for (int i = 0; i < mineralGathererArray.length; i++) {
			if (mineralGathererArray[i][0]==resourceID) {
				for (int j = 1; j < mineralGathererArray[i].length; j++) {
					if (mineralGathererArray[i][j]!=workerID) {
						if (mineralGathererArray[i][j]==-1) {
							mineralGathererArray[i][j] = workerID;
							break;
						}
					}else {
						break; 
					}
				}
			}
		}
	}
	
	
	
	public int slotsAvailable(Unit resourceUnit){
		int slots = 0; 
		int resourceID = resourceUnit.getID(); 
		
		for (int i = 0; i < mineralGathererArray.length; i++) {
			if (mineralGathererArray[i][0]==resourceID) {
				for (int j = 1; j < mineralGathererArray[i].length; j++) {
					if (mineralGathererArray[i][j]==-1) {
						slots = slots + 1; 
					}
				}
			}
		}
		return slots; 
	}
	
	//old ways below
	public void oldAssignWorker(Game game, int workerID) {
			LinkedList<Integer> distances = new LinkedList<Integer>();
			LinkedList<Integer> arrayPosition = new LinkedList<Integer>(); 
			//int[] distances = new int[1000]; 
			
			// determine distances		
			for(int i = 0; i < mineralGathererArrayOld.length; i++) {									
				if (mineralGathererArrayOld[i][0]!=-1) {
					distances.add(game.getUnit(mineralGathererArrayOld[i][0]).getDistance(game.getUnit(workerID)));
					//unitID.add(game.getUnit(mineralGathererArrayOld[i][0])); 
					arrayPosition.add(i);
				}
			}
			
			// determine availability of mineral patch 
			int row = 0;  
			int emptySlots = 0;
			int mostSlots = 0;
			int shortestDistance = Integer.MAX_VALUE;
			int bestRow = 0; 
			boolean checkRow = false; 
			
			for (int i = arrayPosition.size() - 1; i >= 0; i--) {
				emptySlots = 0; 
				checkRow = false; 
				for (int j = 1; j < 4; j++) {
					if(mineralGathererArrayOld[i][j]==-1) {
						emptySlots = emptySlots + 1; 
					}
				}
				
				if (emptySlots > 0) {
					if (emptySlots>1) {
						checkRow = true; 
					}else {
						if (emptySlots >= mostSlots) {
							mostSlots = emptySlots; 
							checkRow = true; 
						}
					}
				}
				
				if (checkRow) {
					if (distances.get(i) < shortestDistance) {
						shortestDistance = distances.get(i);
						bestRow = i; 
					}
				}
				
				
			}
			
			
			// assign mineral; 
			for (int j = 1; j < 4 ; j++) {
				if (mineralGathererArrayOld[bestRow][j]== -1 ) {
					mineralGathererArrayOld[bestRow][j]= workerID; 
					break; 
				}
			}
			
			game.getUnit(workerID).gather(game.getUnit(mineralGathererArrayOld[bestRow][0])); 

		}
	
	public void oldRemoveWorker(Unit worker) {
		int workerID = worker.getID();
		for (int i = 0; i < mineralGathererArray.length; i++) {			
			for (int j = 1; j < mineralGathererArray[i].length; j++) {
				if (mineralGathererArray[i][j]==workerID) {
					mineralGathererArray[i][j] = -1;
					break;
				}
			}			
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
			int resourceID = workerIDToMineralIDMap.get(workerID);
			List<Integer> workerList = mineralIDToWorkerListsMap.get(resourceID);
			for (int i = 0; i<workerList.size(); i++){
				workerList.remove(workerID); 
			}
			
			mineralIDToWorkerListsMap.replace(resourceID, workerList); 			
		}
	}
	
	public void update(Game game, Unit unit) {
		
	}
	
	public void updateListOfMineralPatches(Game game) {
		 
		for (Unit mineralPatch : game.getMinerals()) {
			//listOfMinerals.add(mineralPatch.getID());
			
		}
	
	}
	
	
	
}
