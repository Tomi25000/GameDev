package Items;

import ChunkManager.ChunkManager;
import Entities.Entity;

public class PearlSapling extends Item{
	
	
	public PearlSapling() {
		

		
	}
	public PearlSapling(int x, int y) {
		
		this.posX = x;
		this.posY = y;

	}
	
	public void use(Entity e, ChunkManager c) {
		
		c.getLayer1()[c.getPlayerPosRow()][c.getPlayerPosCol()].plantPearlSapling(c);
		c.setNeedToSend(true);
	}
	

	
	

}
