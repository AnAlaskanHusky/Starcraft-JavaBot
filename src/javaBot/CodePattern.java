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

}
