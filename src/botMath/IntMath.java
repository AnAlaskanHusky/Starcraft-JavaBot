package botMath;

import bwapi.*;

public class IntMath {
	
	public static int distanceSquared(Position position1, Position position2) {
		int x1 = position1.getX();
		int y1 = position1.getY();
		
		int x2 = position2.getX();
		int y2 = position2.getY();
		return distanceSquared(x1, y1, x2, y2); 
	}
	
	public static int distanceSquared(TilePosition tilePosition1, TilePosition tilePosition2) {
		int x1 = tilePosition1.getX();
		int y1 = tilePosition1.getY();
		
		int x2 = tilePosition2.getX();
		int y2 = tilePosition2.getY();
		return distanceSquared(x1, y1, x2, y2); 
	}
	
	
	public static int distanceSquared(int x1, int y1, int x2, int y2) {
		
		return power((x1 - x2),2) + power((y1-y2),2);
	}
	
	public static int power(int numberBase, int exponent) {
		int number = 1; 
		for (int i = 0; i < exponent; i++) {
			number = number*numberBase; 
		}
		return number; 
	}
	
}
