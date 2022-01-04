package economy;

import bwapi.Game;

import economy.BuildOrder;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Site;

public class Worker {
	public static int findWorker(GameStatus gameStatus, BuildOrder buildOrder, Site site){
		int counter = 0;
		int workerID = -1; 
		if (site != null) {
			while(true) {			
				
				workerID = site.findAvailableWorker(gameStatus, buildOrder, workerID);							
				
				if (!buildOrder.isWorkerAssigned(workerID)) {
					if (!gameStatus.isScout(workerID)) {
						break;
					}
				}
				
				counter = counter + 1;
				if (counter>40) {
					break; 
				}
			}
		}
		return workerID; 
	}
	
	
	public static Site findWorkerSite(Game game, GameMaps gameMaps, Site site){
		int counter = 0;
		int badID = -1;
		Site ownedSite; 
		while(true) {			
			ownedSite = gameMaps.findNextNearestOwnedSite(site, badID, game);
										
			
			if (ownedSite.getNumberOfWorkers()>0) {
				return ownedSite;
				
			}else {
				badID = ownedSite.getSiteNumber();
			}
		
			counter = counter + 1;
			if (counter>15) {
				break; 
			}
		}
		return null; 
	}
}
