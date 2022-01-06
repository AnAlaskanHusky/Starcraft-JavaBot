package javaBot;

import bwapi.*;
import java.util.*;

public class SiteMicro {
	
	public static void addWorkerToResourceMap(HashMap<Integer,List<Integer>> resourceIDToWorkerListMap,
			HashMap<Integer,Integer> workerIDToResourceMap, int workerID, int resourceID){
		if (!workerIDToResourceMap.containsKey(workerID)) {			
			workerIDToResourceMap.put(workerID, resourceID);		
		}else {
			workerIDToResourceMap.replace(workerID, resourceID);
		}
		
		if(resourceIDToWorkerListMap.containsKey(resourceID)) {
			List<Integer> workerIDList = resourceIDToWorkerListMap.get(resourceID);
			if (!workerIDList.contains(workerID)) {
				workerIDList.add(workerID);
				resourceIDToWorkerListMap.replace(resourceID, workerIDList);
			}
		}else {
			List<Integer> workerIDList = new LinkedList<Integer>();
			workerIDList.add(workerID); 
			resourceIDToWorkerListMap.put(resourceID, workerIDList); 			
		}
		
	}
	
	public static void addWorkerToResourceMapSet(HashMap<Integer,Set<Integer>> resourceIDToWorkerListMap,
			HashMap<Integer,Integer> workerIDToResourceMap, int workerID, int resourceID){
		
		if (!workerIDToResourceMap.containsKey(workerID)) {			
			workerIDToResourceMap.put(workerID, resourceID);		
		}else {
			workerIDToResourceMap.replace(workerID, resourceID);
		}
		
		if(resourceIDToWorkerListMap.containsKey(resourceID)) {
			Set<Integer> workerIDList = resourceIDToWorkerListMap.get(resourceID);
			if (!workerIDList.contains(workerID)) {
				workerIDList.add(workerID);
				resourceIDToWorkerListMap.replace(resourceID, workerIDList);
			}
		}else {
			Set<Integer> workerIDList = new HashSet<Integer>();
			workerIDList.add(workerID); 
			resourceIDToWorkerListMap.put(resourceID, workerIDList); 			
		}
		
	}
	
	public static void removeWorkerFromResourceMap(HashMap<Integer,List<Integer>> resourceIDToWorkerListMap,
			HashMap<Integer,Integer> workerIDToResourceMap, int workerID) {
		
		if (workerIDToResourceMap.containsKey(workerID)) {
			if (workerIDToResourceMap.get(workerID) != null) {
				int resourceID = workerIDToResourceMap.get(workerID);
				
				if(resourceIDToWorkerListMap.containsKey(resourceID)) {
					List<Integer> workerIDList = resourceIDToWorkerListMap.get(resourceID);
					CodePattern.removeAllIntFromList(workerIDList, workerID); 
				}			
				workerIDToResourceMap.replace(workerID, null);
			}
		}		
	}
	
	public static void removeWorkerFromResourceMapSet(HashMap<Integer,Set<Integer>> resourceIDToWorkerListMap,
			HashMap<Integer,Integer> workerIDToResourceMap, int workerID) {
		
		if (workerIDToResourceMap.containsKey(workerID)) {
			if (workerIDToResourceMap.get(workerID) != null) {
				int resourceID = workerIDToResourceMap.get(workerID);
				
				if(resourceIDToWorkerListMap.containsKey(resourceID)) {
					Set<Integer> workerIDList = resourceIDToWorkerListMap.get(resourceID);
					if(workerIDList.contains(workerID)) {
						workerIDList.remove(workerID); 
					}
				}
				
				workerIDToResourceMap.replace(workerID, null);
			}
		}		
	}
	
}
