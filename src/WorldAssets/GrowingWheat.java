package WorldAssets;

import ChunkManager.ChunkManager;

public class GrowingWheat extends WorldAssets{

	public GrowingWheat(int state) {
		
		super(state);
		
		this.maxState = 4;
		
	}
	
	public void update(float deltaTime, ChunkManager c) {
		
		this.deltaTimeSum += deltaTime;
	
		if(this.deltaTimeSum >= 10) {
			
			this.deltaTimeSum = 0;
			 
			this.state++;
			
			this.updated = true;
			
			if(this.state == this.maxState) {
				
				Wheat temp = new Wheat(0);
				temp.setRowCol(this.row, this.col);
				c.getLayer2()[row][col] = temp;
				c.setNeedToSend(true);
			}

			
		}
		
		
	}
}
