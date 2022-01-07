package javaBot;

import java.util.*;

public class CodePattern {
	
	public static int findNonNullKey(HashMap<Integer,Integer> hashMap) {
		Random random = new Random();
		int startingPoint = random.nextInt(hashMap.size());
		int counter = 0; 
		for (int key : hashMap.keySet()) {
			if (counter >= startingPoint) {
				if (hashMap.get(key)!=null) {
					return key;
				}
			}
			counter = counter + 1; 
		}
		
		counter = 0; 
		for (int key : hashMap.keySet()) {
			if (counter < startingPoint) {
				if (hashMap.get(key)!=null) {
					return key;
				}
			}
			counter = counter + 1; 
		}
		
		return -1; 
	}
	
	public static int findDifferentIntFromList(List<Integer> list, int val) {
		Random random = new Random();
		int startingPoint = random.nextInt(list.size());		
		
		for (int i = startingPoint; i < list.size(); i++) {
			if (list.get(i)!=val) {
				return list.get(i);
			}
		}
				
		for (int i = 0; i < startingPoint; i++) {
			if (list.get(i)!=val) {
				return list.get(i);
			}
		}
		
		return -1; 
	}
	
	public static int findDifferentIntFromSet(Set<Integer> set, int val) {
		
		for (int i : set) {
			if (i !=val) {
				return i;
			}
		}
		
		return -1; 
	}
	
	public static Site findDifferentSiteFromList(List<Site> list, int siteID) {
		Random random = new Random();
		int startingPoint = random.nextInt(list.size());
		for (int i = startingPoint; i < list.size(); i++) {
			if (list.get(i).getSiteNumber()!=siteID) {
				return list.get(i);
			}
		}
		
		for (int i = 0; i < startingPoint; i++) {
			if (list.get(i).getSiteNumber()!=siteID) {
				return list.get(i);
			}
		}
		return null; 
	}
	
	public static List<Integer> removeIntFromList(List<Integer> list, int val) {
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i)==val){
				list.remove(i); 
				break; 
			}			
		}
		return list; 
	}
	
	public static List<Integer> removeAllIntFromList(List<Integer> list, int val) {
		List<Integer> newList = new LinkedList<Integer>(); 
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i)!=val){
				newList.add(list.get(i));  
			}			
		}
		return newList; 
	}
	
	public static void removeIntFromHashMaps(HashMap<Integer,Integer> hashMap1, 
			HashMap<Integer,List<Integer>> hashMap2, int hashMap1Value) {
		int map2Key = hashMap1.get(hashMap1Value); 
		List<Integer> list = hashMap2.get(map2Key);
		
		list = removeIntFromList(list,hashMap1Value);
		hashMap2.replace(map2Key, list); 
		hashMap1.remove(hashMap1Value); 
		
	}

	
	public static void removeListFromHashMaps(HashMap<Integer,List<Integer>> hashMap1, 
			HashMap<Integer,Integer> hashMap2, int hashMap1Value) {
		List<Integer> list = hashMap1.get(hashMap1Value); 
		
		int map2Key; 
		for (int i = 0; i < list.size(); i++) {
			map2Key = list.get(i); 
			hashMap2.replace(map2Key,null);
		}		
		 
		hashMap1.replace(hashMap1Value, null); 
		
	}
	
	public static void removeListFromHashMapSet(HashMap<Integer,Set<Integer>> hashMap1, 
			HashMap<Integer,Integer> hashMap2, int hashMap1Value) {
		
		Set<Integer> set = hashMap1.get(hashMap1Value); 
		
		for (int map2Key : set) { 
			hashMap2.replace(map2Key,null);
		}		
		 
		hashMap1.replace(hashMap1Value, null); 
		
	}
}
