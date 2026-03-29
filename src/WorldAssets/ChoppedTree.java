package WorldAssets;

import ChunkManager.ChunkManager;
import Items.Axe;

public class ChoppedTree extends WorldAssets {
	
	public ChoppedTree(int state) {
		
		super(state);
		
	}
	
	public void update(float deltaTime, ChunkManager c) {
		
		this.deltaTimeSum += deltaTime;
	
		if(this.deltaTimeSum >= 2) {
			
		
			c.getItems().add(new Axe(col * defTileSize, row * defTileSize));
			
			c.getLayer2()[row][col] = null;
			
			c.setNeedToSend(true);
			
			this.updated = true;

			
		}
		
		
	}
}
