package WorldAssets;

import ChunkManager.ChunkManager;

public class PearlTree extends WorldAssets {
	
	public PearlTree(int state) {
		
		super(state);
		
	}
	
	
	public void useAxe(ChunkManager c) {
		
		ChoppedTree temp = new ChoppedTree(0);
		temp.setRowCol(this.row, this.col);
		
		c.getLayer2()[row][col] = temp;
		c.setNeedToSend(true);
	}
}
