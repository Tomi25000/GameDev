package WorldAssets;

import ChunkManager.ChunkManager;

public class Soil extends WorldAssets{
	

	public Soil(int state) {
		
		super(state);
		

		
		
		
	}
	
	public void plantWheatSeed(ChunkManager c) {
	
		if(c.getLayer2()[row][col] == null) {
		
			c.getLayer2()[row][col] = new GrowingWheat(0);
			
			c.setNeedToSend(true);
		}
		
	}
	

}