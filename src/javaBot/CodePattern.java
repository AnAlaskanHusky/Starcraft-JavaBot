package javaBot;

import java.util.*;

public class CodePattern {
	
	
	public static List<Integer> removeIntFromList(List<Integer> list, int val) {
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i)==val){
				list.remove(i); 
				break; 
			}			
		}
		return list; 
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
	
}
