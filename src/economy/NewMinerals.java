package economy;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import bwapi.Game;
import bwapi.Unit;



public class NewMinerals {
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
