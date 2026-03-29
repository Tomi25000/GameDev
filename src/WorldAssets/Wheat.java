package WorldAssets;


import ChunkManager.ChunkManager;
import Items.WheatSeed;

public class Wheat extends WorldAssets{

	public Wheat(int state) {
		
		super(state);
		
	}
	
	public void useHoe(ChunkManager c) {
		
		c.getItems().add(new WheatSeed(col * defTileSize, row * defTileSize));
		
		c.getLayer2()[row][col] = null;
		
		this.updated = true;
		
		c.setNeedToSend(true);
		
		
	}

}
