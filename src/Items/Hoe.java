package Items;

import ChunkManager.ChunkManager;
import Entities.Entity;

public class Hoe extends Item{
	
	
	public Hoe() {
		

		
	}
	
	public void use(Entity e, ChunkManager c) {
		
		e.setInteractionTexture(textureId.get(this.getClass().getName()));
		if(c.getLayer1()[c.getPlayerPosRow()][c.getPlayerPosCol()]!= null) {
			c.getLayer1()[c.getPlayerPosRow()][c.getPlayerPosCol()].useHoe(c);
		}
		if(c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()] != null) {
			c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()].useHoe(c);
		}
	
		
	}
	

	
	

}
