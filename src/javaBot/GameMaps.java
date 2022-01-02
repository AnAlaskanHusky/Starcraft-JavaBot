package javaBot;

import bwapi.*;
import bwem.Base;

import java.util.*;

public class GameMaps {
    private bwem.BWEM newBWEM; 
    private bwem.BWMap newBWMap;
    
    private LinkedList<Double> siteDistances = new LinkedList<Double>();
    private LinkedList<Double> siteDistancesSorted = new LinkedList<Double>();
    private List<Integer> siteSorted = new LinkedList<Integer>();
    private List<TilePosition> siteSortedLocation = new LinkedList<TilePosition>();
    private LinkedList<Double> startLocationDistances = new LinkedList<Double>();
    private LinkedList<Double> startLocationDistancesSorted = new LinkedList<Double>();
    private List<TilePosition> startLocationSorted = new LinkedList<TilePosition>();

    private LinkedList<Site> siteList = new LinkedList<Site>();
    private int startingSite = -1; 
    private int mapHeight = 0; 
    private int mapWidth = 0; 
    private int neutralID; 
    private int selfID;
    
	// buildable Location Map uses Matrix Convention 
	private boolean[][] buildableLocations; 
	private int[][] reservedLocations;
	private int[][] groundInfluence;
	private int[][] airInfluence;
	
	private final Map<UnitType,boolean[][]> buildingSize = initializeBuildingSize();		
	private final Map<UnitType,boolean[][]> cancelledBuildingSize = initializeCancelledBuildingSize();		
	private Map<TilePosition,Integer> baseTileToSiteID = new HashMap<TilePosition,Integer>(); 
	
	private HashMap<Integer,Integer> unitIDToSiteMap = new HashMap<Integer,Integer>(); 

	
	private void addBuilding(Unit unit) {
		UnitType unitType = unit.getType();

		int x = unit.getTilePosition().getX();
		int	y = unit.getTilePosition().getY();
		
		int row = y;
		int col = x; 
		
		boolean[][] buildLayout = getBuildLayout(unitType);
		int height = buildLayout.length;
		int width = buildLayout[0].length; 
		
		//System.out.println("Row: " + row + " Col: " + col);
		if (row < mapHeight && col < mapWidth) {
			switchTiles(row, col, buildLayout);
		}else {
			System.out.println("UnitType: " + unit.getType()); 
			System.out.println("Row: " + row + " Col: " + col);
			System.out.println("Unit Tile X: " + unit.getTilePosition().getX() + " Unit Tile Y: " + unit.getTilePosition().getY());
			System.out.println("Unit X: " + unit.getPosition().getX() + " Unit Y: " + unit.getPosition().getY());
			System.out.println("Unit 32*X: " + (32*unit.getPosition().getX()));
			System.out.println(" Unit 32*Y: " + (32*unit.getPosition().getY()));
		}
		
	}	
	
	private void assignSite(Game game, Unit unit) {
		// very crude heuristic 
		int siteID = closestSite(unit);
		unitIDToSiteMap.put(unit.getID(),siteID);
		
	}
	
	private void calculateSiteDistance(Game game) {
		double distance = 0; 
		for(int i = 0; i< siteList.size();i++) {
			Site ownStartingSite = siteList.get(startingSite);
			
			distance = Reference.getTileDistance(siteList.get(i).getLocation(),ownStartingSite.getLocation()); 
			siteDistances.add(distance);
		}
		
		for(int i = 0; i<game.getStartLocations().size();i++) {			 
			distance = game.getStartLocations().get(i).getDistance(game.self().getStartLocation()); 
			startLocationDistances.add(distance);
		}
		 
	};  
	
	public void cancelOccupation(UnitType unitType, TilePosition tilePosition) {
		//if (unitType != null) {
			if (!unitType.isAddon()) {
				int x = tilePosition.getX();
				int y = tilePosition.getY();
				int row = y; 
				int col = x;
								 
				boolean[][] buildLayout = getBuildLayout(unitType);
				buildLayout = setTrueFalseArray(buildLayout, true);
				switchTiles(row, col, buildLayout);		
			}else {
				UnitType baseUnitType = Reference.getAddonBuilding(unitType);
				int x = tilePosition.getX() - 4;
				int y = tilePosition.getY() - 1;
				int row = y; 
				int col = x;
				
				boolean[][] buildLayout = getBuildLayout(baseUnitType);
				buildLayout = setTrueFalseArray(buildLayout, true);
				switchTiles(row, col, buildLayout);
			}
		//}
	}
	
	public void cancelReservation(UnitType unitType, TilePosition tilePosition) {
		
		boolean[][] buildLayout = getBuildLayout(unitType);
		int row = tilePosition.getY(); 
		int col = tilePosition.getX(); 
		int height = buildLayout.length;
		int width = buildLayout[0].length; 
		for (int i = 0; i < height; i++) {			
			for (int j = 0; j < width; j++) {				
				reservedLocations[row + i][col + j] = -1;							
			}
		}
	}
	
	public int closestSite(Unit unit) {
		List<Base> baseList = getBWMap().getBases();
		double minDistance = Double.MAX_VALUE;
		double distance;
		Base nearestBase = null; 
		for (Base base : baseList) {
			distance = Reference.getTileDistance(base.getLocation(), unit.getTilePosition());
		
			if (distance < minDistance) {
				nearestBase = base; 
				minDistance = distance; 
			}
			
		}

		return getSiteID(nearestBase.getLocation()); 		
	}
	
	/*
	public int closestSecondSite(TilePosition tilePosition) {
		List<Base> baseList = getBWMap().getBases();
		double minDistance = Double.MAX_VALUE;
		double distance;
		Base nearestBase = null; 
		for (Base base : baseList) {
			distance = Reference.getTileDistance(base.getLocation(), tilePosition);
		
			if (distance < minDistance && distance > 0) {
				nearestBase = base; 
				minDistance = distance; 
			}
			
		}

		return getSiteID(nearestBase.getLocation()); 		
	}
	 */
	 
	private boolean[][] fillArray(boolean[][] booleanArray, boolean truefalse){
		for (int i = 0; i < booleanArray.length; i++) {
			for (int j = 0; j < booleanArray[i].length; j++) {
				booleanArray[i][j] = truefalse;
			}		
		}
		return booleanArray; 
	}
	
	
	public Site findNextNearestOwnedSite(Site referenceSite, int badID, Game game) {		
		Site site; 
		List<Site> ownedSiteList = new LinkedList();
		List<Double> distanceList = new LinkedList(); 
		List<Boolean> sortedEntry = new LinkedList(); 
		// find own sites 
		for (int i = 0; i < siteList.size(); i++) {
			if (siteList.get(i).getOwnerID()==game.self().getID()) {
				ownedSiteList.add(siteList.get(i));
				distanceList.add(
				Reference.getTileDistance(siteList.get(i).getLocation(),
						referenceSite.getLocation()));
				sortedEntry.add(false); 
			}
		}
				
		// sort by distance
		List<Site> sortedSites = new LinkedList();
		List<Double> sortedDistances = new LinkedList();
		Double minDistance;
		int shortestSite;
		for (int i = 0; i < ownedSiteList.size(); i++) {
			minDistance = Double.MAX_VALUE;
			shortestSite = -1;
			for (int j = 0; j < ownedSiteList.size(); j++) {
				if(sortedEntry.get(j)==false) {
					if(distanceList.get(j) < minDistance) {
						minDistance = distanceList.get(j);
						shortestSite = j; 
					}
				}
			}
			sortedEntry.set(shortestSite, true);
			sortedSites.add(ownedSiteList.get(shortestSite));
			sortedDistances.add(minDistance); 
		}
		
		for (int i = 0; i < sortedSites.size(); i++) {
			if(sortedSites.get(i).getSiteNumber()!=badID) {
				if (sortedDistances.get(i)>.5) {
					return sortedSites.get(i); 
				}
			}
		}
		return null; 
	}
	
	public boolean[][] getBuildLayout(UnitType unitType){
		boolean[][] buildLayout = buildingSize.get(unitType).clone();	
		//System.out.println("Height: " + buildLayout.length + 
		//" " + "Width: " + buildLayout[0].length + " " + unitType);
		return buildLayout.clone();
	}
	
	public bwem.BWMap getBWMap(){
		return newBWMap;
	}
	
	private boolean[][] getCancelledBuildLayout(UnitType unitType){
		boolean[][] buildLayout = cancelledBuildingSize.get(unitType);	
		
		if (buildLayout != null) {
			return buildLayout; 
		}else {
			int height = 0;
			int width = 0;
			height = unitType.tileHeight();
			width = unitType.tileWidth();
			buildLayout = new boolean[height][width];
			for (int i = 0; i < height; i++) {
				for (int j = 0; j < width; j++) {
					buildLayout[i][j] = true; 
				}
			}
			return buildLayout; 
		}				
	}
	
	
	

	
	
	public LinkedList<Double> getListOfBaseDistances(){
		return siteDistances; 
	}

	public int getSortedSite(int indexLocation){
		return siteSorted.get(indexLocation); 
	}
	
	public List<Integer> getSortedSites(){
		return siteSorted; 
	}
	
	public LinkedList<Double> getListOfStartLocationDistances(){
		return startLocationDistances; 
	}
	
	public List<TilePosition> getListOfStartLocationSorted(){
		return startLocationSorted; 
	}
	
	public int getNumberOfSites() {
		return siteList.size(); 
	}
	
	public Site getSite(int siteNumber) {
		return siteList.get(siteNumber);
	}
	
	public int getSiteID(TilePosition tilePosition) {
		return baseTileToSiteID.get(tilePosition); 
	}
	
	public int getStartingSite() {
		return startingSite; 
	}
	
	public int getUnitSiteID(Unit unit) {
		return unitIDToSiteMap.get(unit.getID()); 
	}
	
	public void initialize(Game game) {
		mapHeight = game.mapHeight(); 
		mapWidth = game.mapWidth(); 
		buildableLocations = new boolean[game.mapHeight()][game.mapWidth()];
		reservedLocations = new int[game.mapHeight()][game.mapWidth()];
		groundInfluence = new int[game.mapHeight()][game.mapWidth()];
		airInfluence = new int[game.mapHeight()][game.mapWidth()];
		
		selfID = game.self().getID(); 
		neutralID = game.neutral().getID();
		
		int x = 0; 
		int y = 0; 
		
		for (int i = 0; i < game.mapHeight(); i++) {
			y = i; 
			for (int j = 0; j < game.mapWidth(); j++ ) {
				x = j;
				reservedLocations[i][j] = -1; 
				groundInfluence[i][j] = 0;
				airInfluence[i][j] = 0; 				
				// assume all areas are buildable. 
				// if they aren't, then other build checks will lock it out.
				buildableLocations[i][j] = true;

				 
			}
		}
		newBWEM = new bwem.BWEM(game);
		newBWEM.initialize(); 
		newBWMap = newBWEM.getMap();

		
		
		List<bwem.Base> baseList = newBWMap.getBases();
		
		TilePosition location;
		Site site;
		int counter = 0;
		for (bwem.Base base : baseList) {
			
			
			location =  base.getLocation();
			baseTileToSiteID.put(location,counter);
			site = new Site();
			site.initialize(game);
			site.setLocation(location);
			site.setSiteNumber(counter);
			if (location.getX()==game.self().getStartLocation().getX()) {
				if (location.getY()==game.self().getStartLocation().getY()) {
					site.setOwner(game.self().getID());
					startingSite = counter; 
				}
			}
			
			siteList.add(site);
			counter = counter + 1;  
		}
		
		calculateSiteDistance(game);
		sortSiteDistance(game); 
	}
	
	
	
	private HashMap<UnitType,boolean[][]> initializeBuildingSize(){
		HashMap<UnitType,boolean[][]> hashMap = new HashMap<UnitType,boolean[][]>();
		
		
		boolean[][] buildingDimmensions;
		for (UnitType unitType : UnitType.values()) {
			if(unitType.isBuilding()) {
				buildingDimmensions =
						new boolean[unitType.tileHeight()][unitType.tileWidth()];
				buildingDimmensions = fillArray(buildingDimmensions,false); 
				hashMap.put(unitType,buildingDimmensions);				
			}
		}
		
		// use row by column convention
		boolean[][] commandCenter = new boolean[4][6];
		commandCenter = fillArray(commandCenter, false);
		commandCenter[0][4] = true;
		commandCenter[0][5] = true;
		
		// Factory
		boolean[][] factory = new boolean[5][8];
		factory = fillArray(factory, false);

		// Starport and Science Facility
		boolean[][] starScience = new boolean[3][6];
		starScience = fillArray(starScience, false);
		starScience[0][4] = true;
		starScience[0][5] = true;

		hashMap.replace(UnitType.Terran_Command_Center, commandCenter);
		hashMap.replace(UnitType.Terran_Factory, factory);
		hashMap.replace(UnitType.Terran_Starport, starScience);
		hashMap.replace(UnitType.Terran_Science_Facility, starScience);

		return hashMap;  
	}
	
	private HashMap<UnitType,boolean[][]> initializeCancelledBuildingSize(){
		HashMap<UnitType,boolean[][]> hashMap = new HashMap<UnitType,boolean[][]>();
		
		// use row by column convention
		boolean[][] commandCenter = new boolean[4][6];
		commandCenter = fillArray(commandCenter, true);
		
		// Factory
		boolean[][] factory = new boolean[5][8];
		factory = fillArray(factory, true);

		// Starport and Science Facility
		boolean[][] starScience = new boolean[3][6];
		starScience = fillArray(starScience, true);

		hashMap.put(UnitType.Terran_Command_Center, commandCenter);
		hashMap.put(UnitType.Terran_Factory, factory);
		hashMap.put(UnitType.Terran_Starport, starScience);
		hashMap.put(UnitType.Terran_Science_Facility, starScience);

		return hashMap; 
	}
	
	
	public boolean isClear(TilePosition tilePosition, UnitType buildingType) {		
		if (tilePosition !=null) {
			return isClear(tilePosition.getX(),tilePosition.getY(),buildingType);
		}
		return false; 
	}
	
	public boolean isClear(int xTilePosition, int yTilePosition, UnitType buildingType) {
		boolean clearStatus = false; 
		int row = yTilePosition;		
		int col = xTilePosition; 
		if (!buildingType.isAddon()) {

			boolean[][] buildLayout = getBuildLayout(buildingType);

			int height = buildLayout.length;
			int width = buildLayout[0].length;
			
			for (int i = 0; i < height; i++) {
				for (int j = 0; j < width; j++) {
					//check if this is accurate
					if ((row + i < row+height)  && (col+ j < col+width)) {
						if(!buildableLocations[row + i][col + j]) {
							return clearStatus;
						}
					}
				}
			}
			clearStatus = true; 	
		}
		return clearStatus;
	}
	
	// is clear checks for buildings
	public boolean isClear(int xTilePosition, int yTilePosition, UnitType buildingType, Unit builder) {
		
		
		int row = yTilePosition;		
		int col = xTilePosition; 

		if (!buildingType.isAddon()) {

			boolean[][] buildLayout = getBuildLayout(buildingType);

			int height = buildLayout.length;
			int width = buildLayout[0].length;
			
			for (int i = 0; i < height; i++) {
				for (int j = 0; j < width; j++) {
					//check if this is accurate
					if ((row + i < row+height)  && (col+ j < col+width)) {
						if(row + i < buildableLocations.length && 
								col + j < buildableLocations[0].length){ 
							
							if(!buildableLocations[row + i][col + j]) {
								return false;
							}
						}else {
							return false; 
						}
						
					}
				}
			}
			return true;
		}else {
			int diffX = builder.getTilePosition().getX() + 4 - xTilePosition;
			int diffY = builder.getTilePosition().getY() + 1 - yTilePosition;			
			// do not check buildingZones for Adjacent Addons 
			// other safeguards will have to check 
			if (diffX == 0 && diffY == 0) {
				return true; 
			}else {
				return noConflict(row, col, buildingType, builder); 
			}
			
			 
		}
	}

	private boolean isInsideBox(int rowStart, int colStart, int rowEnd, int colEnd, int row, int col) {
		
		if (rowStart <= row && row <= rowEnd) {
			if (colStart <= col && col <= colEnd) {
				return true; 
			}
		}
		
		return false; 
	}
	
	private boolean isInsideGameMap(int row, int col) {
		if (row < 0 || (row > buildableLocations.length - 1)) {
			return false; 
		}
		
		if(col < 0 || (col > buildableLocations[0].length - 1) ) {
			return false; 
		}
		return true; 
	}
	
	private boolean noConflict(int row, int col, UnitType buildingType, Unit builder) {
		int width = buildingType.tileWidth();
		int height = buildingType.tileHeight();
		
		int builderColStart = builder.getTilePosition().getX();
		int builderRowStart = builder.getTilePosition().getY();

		boolean[][] buildLayout = getBuildLayout(builder.getType());
		int builderWidth = buildLayout[0].length;
		int builderHeight = buildLayout.length;
		
		int builderColEnd = builderColStart + builderWidth - 1; 
		int builderRowEnd = builderRowStart + builderHeight - 1; 
		
		if (buildingType.isAddon()) {
			row = row - 1; 
			col = col - 4; 
			height = builderHeight;
			width = builderWidth;
		}
		
		// disregard a building's own zone. 
		for (int i = row; i < row + height; i++) {
			for (int j = col; j < col + width; j++) {
				if (isInsideGameMap(i,j)) {
					if (!isInsideBox(builderRowStart,builderColStart,builderRowEnd,builderColEnd,i,j)) {
							if (buildableLocations[i][j]==false) {
								return false;
							}
					}
				}
				
			}
		}
		
		return true;
	}
	
	public int numberOfExploredNeutralSites(Game game) {
		int counter = 0;
		
		for (int i = 0; i < siteList.size(); i++) {
			if (siteList.get(i).getOwnerID()==neutralID) {
				if (game.isExplored(siteList.get(i).getLocation())) {
					counter = counter + 1; 
				}
			}
		}				
		return counter; 
	}
	
	public void occupySpace(Unit unit) {
		occupySpace(unit.getType(),unit.getTilePosition()); 
	}
	
	public void occupySpace(UnitType unitType, TilePosition tilePosition) {
		if (!unitType.isAddon()) {	
			int x = tilePosition.getX();
			int y = tilePosition.getY();
			int row = y; 
			int col = x;
					
			boolean[][] buildLayout = getBuildLayout(unitType);
			switchTiles(row, col, buildLayout);
		}else {
			UnitType baseUnitType = Reference.getAddonBuilding(unitType);
			int x = tilePosition.getX() - 4;
			int y = tilePosition.getY() - 1;
			int row = y; 
			int col = x;
			
			boolean[][] buildLayout = getBuildLayout(baseUnitType);
			switchTiles(row, col, buildLayout);
		}
	}
	
	
	private void removeBuilding(Unit unit) {
		UnitType unitType = unit.getType();
		int x = unit.getTilePosition().getX();
		int y = unit.getTilePosition().getY();
		int row = y;
		int col = x; 

		boolean[][] buildLayout = getBuildLayout(unitType);

		switchTiles(row, col, buildLayout);
		
		/*
		boolean[][] buildLayout = buildingSize.get(unitType);
		int height = 0;
		int width = 0; 
		if (buildLayout == null){
			height = unitType.tileHeight();
			width = unitType.tileWidth();	
		}else {
			height = buildLayout.length;
			width = buildLayout[0].length;
		}
		switchTiles(row, col, width, height, true);
		*/
		//for (int i = row; i < row + height; i++) {
		//	for (int j = col; j < col + width; j++ ) {					
		//		buildableLocations[i][j] = true; 
		//	}
		//}
		
	}

	public void removeLine(TilePosition tilePosition1, TilePosition tilePosition2) {
		int x1 = tilePosition1.getX();
		int y1 = tilePosition1.getY(); 
		
		int x2 = tilePosition2.getX();
		int y2 = tilePosition2.getY();
		
		if (tilePosition1.getX()>tilePosition2.getX()) {		
			x2 = tilePosition1.getX();
			y2 = tilePosition1.getY(); 
			
			x1 = tilePosition2.getX();
			y1 = tilePosition2.getY();
		}
		
			
		float y_float;		 
		int row;
		int col;
		if (x1!=x2) {
			for (int x = x1; x < x2 ; x++) {
				 y_float = (float) ((y2-y1)/(x2-x1))*(x-x1) + y1;
				 row = (int) y_float;  
				 col = x; 
				 buildableLocations[row][col] = true; 
			}
		}else {
			int x = x1; 
			if (y1>y2) {
				for (int y = y2; y < y1; y++) {					
					row = y;
					col = x;
					buildableLocations[row][col] = true; 
				}
				
			}else {
				for (int y = y1; y < y2; y++) {
					row = y;
					col = x;
					buildableLocations[row][col] = true; 					
				}
			}
			
		}	
		//
	}
	
		
	private void removeReservation(int row, int col, boolean[][] truefalse) {
		int height = truefalse.length;
		int width = truefalse[0].length; 
		for (int i = 0; i < height; i++) {			
			for (int j = 0; j < width; j++) {
				reservedLocations[row + i][col + j] = -1;
			}
		}
	}
	
	public void removeReservationByUnit(Unit unit) {
		
		if (unit.canBuild() || unit.canBuildAddon()) {
			int unitID = unit.getID(); 
			int rows = reservedLocations.length;
			int cols = reservedLocations[0].length; 
			for (int i = 0; i < rows; i++) {
				for (int j = 0; j < cols; j++) {
					if(reservedLocations[rows+i][cols+j]==unitID) {
						reservedLocations[rows+i][cols+j] = -1;
					}
				}
			}
		}
	}	
	
	public void reserveLine(TilePosition tilePosition1, TilePosition tilePosition2) {
		int x1 = tilePosition1.getX();
		int y1 = tilePosition1.getY(); 
		
		int x2 = tilePosition2.getX();
		int y2 = tilePosition2.getY();
		
		if (tilePosition1.getX()>tilePosition2.getX()) {		
			x2 = tilePosition1.getX();
			y2 = tilePosition1.getY(); 
			
			x1 = tilePosition2.getX();
			y1 = tilePosition2.getY();
		}
		
			
		float y_float;		 
		int row;
		int col;
		if (x1!=x2) {
			for (int x = x1; x < x2 ; x++) {
				 y_float = (float) ((y2-y1)/(x2-x1))*(x-x1) + y1;
				 row = (int) y_float;  
				 col = x; 
				 buildableLocations[row][col] = false; 
			}
		}else {
			int x = x1; 
			if (y1>y2) {
				for (int y = y2; y < y1; y++) {					
					row = y;
					col = x;
					buildableLocations[row][col] = false; 
				}
				
			}else {
				for (int y = y1; y < y2; y++) {
					row = y;
					col = x;
					buildableLocations[row][col] = false; 					
				}
			}
			
		}
	}

	private void removeUsedReservation(Unit unit){
		if (unit.getType().isBuilding()) {
			boolean[][] buildLayout = getBuildLayout(unit.getType());
			int col = unit.getTilePosition().getX();
			int row = unit.getTilePosition().getY();
			removeReservation(row, col, buildLayout); 
		}
	}

	
	public boolean reserved(TilePosition tilePosition, UnitType buildingType) {
		if (tilePosition !=null) {
			return reserved(tilePosition.getX(),tilePosition.getY(),buildingType);
		}
		return true; 
	}
	
	public boolean reserved(int xTilePosition, int yTilePosition, UnitType buildingType) {
		int row = yTilePosition;		
		int col = xTilePosition; 
		
		boolean[][] buildLayout = getBuildLayout(buildingType);
		int height = buildLayout.length;
		int width = buildLayout[0].length; 
		
		for (int i = 0; i < height; i++) {			
			if (row+i < mapHeight) {
				for (int j = 0; j < width; j++) {
					if(col+j < mapWidth) {
						if(reservedLocations[row+i][col+j]>-1) {
							return true; 
						}
					}
				}
			}
		}
		
		return false; 
		
	}
	
	public boolean reserved(int xTilePosition, int yTilePosition, UnitType buildingType, Unit builder) {
		int row = yTilePosition;		
		int col = xTilePosition; 
		if (buildingType.isAddon()) {
			int diffX = builder.getTilePosition().getX() + 4 - xTilePosition;
			int diffY = builder.getTilePosition().getY() + 1 - yTilePosition;			

			if (diffX == 0 && diffY == 0) {
				return false; 
			}else {
				return reserved(xTilePosition, yTilePosition, buildingType.whatBuilds().getKey()); 
			}
		}		
		return reserved(xTilePosition, yTilePosition, buildingType); 
	}
	
	public int reservedBy(int xTilePosition, int yTilePosition) {
		int row = yTilePosition;		
		int col = xTilePosition; 
		
		return reservedLocations[row][col];
	}

	public void reserveSpace(UnitType unitType, TilePosition tilePosition, int builderID) {
		if (!unitType.isAddon()) {	
			int x = tilePosition.getX();
			int y = tilePosition.getY();
			int row = y; 
			int col = x;
					
			boolean[][] buildLayout = getBuildLayout(unitType);
			reserveTiles(row, col, buildLayout, builderID);
		}else {
			UnitType baseUnitType = Reference.getAddonBuilding(unitType);
			int x = tilePosition.getX() - 4;
			int y = tilePosition.getY() - 1;
			int row = y; 
			int col = x;
			
			boolean[][] buildLayout = getBuildLayout(baseUnitType);
			reserveTiles(row, col, buildLayout, builderID);
		}
	}
	
	private void reserveTiles(int row, int col, boolean[][] truefalse, int builderID) {
		int height = truefalse.length;
		int width = truefalse[0].length; 
		for (int i = 0; i < height; i++) {			
			for (int j = 0; j < width; j++) {
				if (truefalse[i][j]==false) {
					reservedLocations[row + i][col + j] = builderID;
				}			
			}
		}
		
	}
	
	public void setSiteOwner(int siteID, int ownerID) {
		Site site = siteList.get(siteID);
		site.setOwner(ownerID);
	}
	
	private boolean[][] setTrueFalseArray(boolean[][] trueFalseArray, boolean truefalse ) {
		int height = trueFalseArray.length;
		int width = trueFalseArray[0].length;
		
		boolean[][] newArray = new boolean[height][width];
		
		for (int i = 0; i < height; i++) {
			for (int j = 0; j < width; j++) {
				newArray[i][j] = truefalse;
			}
		}
		return newArray; 
	}

	
	private void sortSiteDistance(Game game) {
		
		double minVal = -1;
		int minValLoc = -1; 
		//LinkedList<Integer> sortHold = (LinkedList<Integer>) baseDistances.clone(); 
		LinkedList<Boolean> sortStatus = new LinkedList<Boolean>();  
		for (int i = 0; i  < siteDistances.size();i++) {
			sortStatus.add(false); 
		}
		
		while (siteDistances.size()>siteDistancesSorted.size()) {
			minVal = Double.MAX_VALUE;
			for (int i = 0; i<siteDistances.size();i++) {
				if (!sortStatus.get(i)) {
					if (siteDistances.get(i)<minVal) {						
						minVal = siteDistances.get(i); 
						minValLoc = i; 							 
					}
				}
			}
			siteDistancesSorted.add(minVal);
			siteSorted.add(minValLoc);
			
			sortStatus.set(minValLoc, true);
		}
		
		minVal = -1;
		minValLoc = -1;
		sortStatus.clear();   
		for (int i = 0; i<startLocationDistances.size();i++) {
			sortStatus.add(false); 
		}
		
		while (startLocationDistances.size()>startLocationDistancesSorted.size()) {
			minVal = Double.MAX_VALUE;
			for (int i = 0; i<startLocationDistances.size();i++) {
				if(!sortStatus.get(i)) {
					if(startLocationDistances.get(i)<minVal) {
						minVal = startLocationDistances.get(i);
						minValLoc = i; 
					}
				}
			}
			startLocationDistancesSorted.add(minVal);
			startLocationSorted.add(game.getStartLocations().get(minValLoc));
			sortStatus.set(minValLoc, true); 
			
		}
		//System.out.println("check"); 
		
	}

	private void switchTiles(int row, int col, boolean[][] truefalse ) {
		int height = truefalse.length;
		int width = truefalse[0].length; 
		for (int i = 0; i < height; i++) {
			
			for (int j = 0; j < width; j++) {
				buildableLocations[row + i][col + j] = truefalse[i][j];
			}
		}
		
	}
	
	public void update(Game game, Unit unit) {
		//Unit unit = game.getUnit(unitID);
		//removeReservationByUnit;
		if (unit.exists()) {
			if(unit.getType().isBuilding()) {
				
				if (unit.getPlayer()==game.self()) {
					removeUsedReservation(unit); 
				}
				if (unit.getType()!=UnitType.Resource_Vespene_Geyser) {
					if (!unit.isLifted()) {
						addBuilding(unit);
					}else {
						removeBuilding(unit);
					}
				}
			}
		}else {
			if (unit.getPlayer()==game.self()) {
				removeReservationByUnit(unit);
			}
			
			if(unit.getType().isBuilding()) {
				removeBuilding(unit);
			}
		}
		
		if (unit.exists()) {
			if (MacroEconomyNew.hasMacroEconomicValue(unit)) {				
				
					assignSite(game, unit);
					int siteID = unitIDToSiteMap.get(unit.getID()); 
					Site site = getSite(siteID);
					site.update(game, unit);
				
			}			
		}else {
			if (MacroEconomyNew.hasMacroEconomicValue(unit)) {
				int siteID = unitIDToSiteMap.get(unit.getID()); 
				Site site = getSite(siteID);
				site.update(game, unit);
			}
		}
	}
	
	
	public void visualize(Game game, GameStatus gameStatus, Strategy strategy) {
		List<Integer> buildingList = gameStatus.getListOfBuildings();
		UnitType unitType; 
		MacroEconomyNew macroEconomyNew = strategy.getMacroEconomy();
		//Unit unit; 
		int row0 = 0; 
		int rows = 0;
		int col0 = 0; 
		int cols = 0; 
		
		for (int i = 0; i<buildableLocations.length; i++) {
			row0 = 32*i; 
			for (int j = 0; j<buildableLocations[0].length; j++) {
				col0 = 32*j;
				if (buildableLocations[i][j] == false) {
					
					game.drawBoxMap(col0,row0,col0+32,row0+32,Color.White);
				}
				
				if (reservedLocations[i][j]!=-1) {
					game.drawCircleMap(col0, row0, 10, Color.Cyan);
				}
			}
		}
		
		Unit worker; 
        int workerID; 
        for (int i = 0; i < game.self().getUnits().size(); i++) {
        	worker = game.self().getUnits().get(i);
        	if (worker.getType().isWorker()) {
        		workerID = worker.getID(); 
	        	if (game.getUnit(workerID).isGatheringGas()) {
					Unit gasWorker = game.getUnit(workerID);
					
					game.drawCircleMap(gasWorker.getPosition(), 10, Color.Red);
					
				}
        	}
        }
	    int selfID = game.self().getID();
	    int neutralID = game.neutral().getID(); 
	    String owner; 
        Site site; 
        for (int i = 0; i < siteList.size(); i++) {
        	site = siteList.get(i); 
        	if (site.getOwnerID()==selfID) {
        		owner = "self"; 
        	}else if (site.getOwnerID()==neutralID) {
        		owner = "neutral";
        	}else {
        		owner = "unknown";
        	}
            game.drawTextScreen(500, (40+ 10*(i+1)), "Site " + site.getSiteNumber() + ": " + owner);
            String activity; 
            if (site.getSiteNumber()==startingSite) {
            	for(int j = 0; j < site.getNumberOfWorkers(); j++) {
            		if(game.getUnit(site.getWorker(j)).isGatheringGas()) {
            			activity = "gas";
            		}else if(game.getUnit(site.getWorker(j)).isGatheringMinerals()) {
            			activity = "minerals";
            		}else if(game.getUnit(site.getWorker(j)).isConstructing()) {
            			activity = "building"; 
            		}else if (game.getUnit(site.getWorker(j)).isIdle()){
            			activity = "idle"; 
            		}else{
            			activity = "unknown";              					
            		}           		
            		
            		game.drawTextScreen(350, (10+ 10*(j+1)), "Worker " + site.getWorker(j) + ": " + activity);
            		game.drawCircleMap(game.getUnit(site.getWorker(j)).getPosition(), 12, Color.Cyan);
            	}
            	
            }
            //game.drawTextScreen(120, 50, );
            //game.drawTextScreen(120, 60, );
            //game.drawTextScreen(120, 70, );
            //game.drawTextScreen(120, 80, );
        }
        
        
        game.drawTextScreen(20, 40, "Desired Number of Workers: " + macroEconomyNew.getDesiredNumberOfWorkers());
        game.drawTextScreen(20, 50, "Total Workers: " + gameStatus.getWorkerNumbers());
        game.drawTextScreen(20, 60, "Idle Workers: " + macroEconomyNew.numberOfIdleWorkers());
        game.drawTextScreen(20, 70, "Map Width: " + game.mapWidth());
        game.drawTextScreen(20, 80, "Map Height: " + game.mapHeight());
	        
        
        game.drawTextScreen(20,10, "Clock: " + game.elapsedTime());
    	game.drawTextScreen(20, 20, game.self().getName() + " has " + game.self().minerals() + " minerals");
        game.drawTextScreen(20, 30, "APM: " + game.getAPM());
	}
	
	
}
