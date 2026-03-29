package WorldAssets;

import ChunkManager.ChunkManager;

public class Sapling extends WorldAssets {
	
	
	public Sapling(int state) {
		
		super(state);

		
	}
	
	public void update(float deltaTime, ChunkManager c) {
		
		this.deltaTimeSum += deltaTime;
		
		if(deltaTimeSum >= 10) {
			
			c.getLayer2()[row][col] = new PearlTree(0);
			c.setNeedToSend(true);
		}
		
	}
	
	public void useAxe(ChunkManager c) {
		
		c.getLayer2()[row][col] = null;
		c.setNeedToSend(true);
		
	}
}