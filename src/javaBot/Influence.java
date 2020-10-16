package javaBot;

import bwapi.*;

// Added into Maps

public class Influence {
	private int[][] groundMap;
	private int[][] airMap;
	
	public void initialize(Game game) {
		groundMap = new int[game.mapHeight()][game.mapWidth()];
		airMap = new int[game.mapHeight()][game.mapWidth()];
		
		for (int i = 0; i < game.mapHeight(); i++) {
			for (int j = 0; j < game.mapWidth(); j++ ) {
				groundMap[i][j] = 0;
				airMap[i][j] = 0; 
			}
		}
	}
	
	
}
