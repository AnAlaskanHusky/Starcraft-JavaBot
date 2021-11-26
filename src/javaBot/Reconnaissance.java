package javaBot;

import bwapi.*;
import java.util.*;

public class Reconnaissance {
	
	private List<Integer> listOfScouts = new LinkedList<Integer>();
	private boolean initialScoutStatus = false; 
	
	public void addScouts(int unitID){
		listOfScouts.add(unitID); 
	}
	
	public List<Integer> getScouts(){
		return listOfScouts; 
	}
	
	public boolean getInitialScoutStatus() {
		return initialScoutStatus; 
	}
	
	public void initialScout(Game game, GameStatus gameStatus, GameMaps gameMaps) {
		Unit scout = null; 
		for (int i = 0; i < gameStatus.getNumberOfWorkers(); i++) {
			if(game.getUnit(gameStatus.getWorkers(i)).isIdle()) {
				scout = game.getUnit(gameStatus.getWorkers(i));
				break; 
			}else{
				if(game.getUnit(gameStatus.getWorkers(i)).isGatheringMinerals()) {
					scout = game.getUnit(gameStatus.getWorkers(i)); 	
				}
			}			
		}

		
		int counter = 0;
		
		Position scoutPosition; 
		List<TilePosition> sortedStarted = gameMaps.getListOfStartLocationSorted(); 
		for (int i = 0; i<sortedStarted.size(); i++){
			if (sortedStarted.get(i)!=game.self().getStartLocation()) {
				//xPos = game.getStartLocations().get(i).getX();
				//yPos = game.getStartLocations().get(i).getY();
				//scoutPosition = new Position(xPos,yPos); 
				
				// effective ? (is this the optimal scout order? ) 
				scoutPosition = new Position(game.getStartLocations().get(i));
				
				if (counter==0) {
					scout.move(scoutPosition);
				}else {
					scout.move(scoutPosition , true);
				}				 
			}
			counter = counter + 1; 
		}
		
		// have Scout Return to Base
		int xPos = game.self().getStartLocation().getX(); 
		int yPos = game.self().getStartLocation().getY();		
		scout.move(new Position(xPos,yPos),true);
		
		setInitialScoutStatus(true);
		addScouts(scout.getID());
	}
	
	public void removeScouts(int unitID){
		for (int i = 0; i<listOfScouts.size(); i++) {
			if (listOfScouts.get(i)==unitID) {
				listOfScouts.remove(i);
				break;
			}
		}		 
	}
	
	private void setInitialScoutStatus(boolean status) {
		initialScoutStatus = status; 
		 
	}
	
}
