package WorldAssets;

import ChunkManager.ChunkManager;

public class Grass extends WorldAssets{
	

	public Grass(int state) {
		
		super(state);
		

		
		
		
	}
	
	
	public void update() {
		
		
		
	}
	
	public void useHoe(ChunkManager c) {
		
		System.out.println(row + " " + col);
		c.getLayer1()[row][col] = new Soil(c.getLayer1()[row][col].state);
		c.setNeedToSend(true);
		
	}
	
	public void plantPearlSapling(ChunkManager c) {
		
		if(c.getLayer2()[row][col] == null) {
			Sapling temp = new Sapling(0);
			temp.setRowCol(this.row, this.col);
			c.getLayer2()[row][col] = temp;
			c.setNeedToSend(true);
		}
	
		
		
	}

}

