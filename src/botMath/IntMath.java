package botMath;

public class IntMath {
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
