package Inventory;


import java.util.concurrent.ConcurrentLinkedQueue;

import ChunkManager.ChunkManager;
import Controls.Controls;
import Entities.Entity;
import Entities.Slime;
import WorldAssets.WorldAssets;

public class PlayerInv extends OpenAble {
	
	
	public PlayerInv() {
		

		
	}
	
	public boolean update(Controls controls, Entity e, ChunkManager chunk) {
	
		super.update(controls);
		
		if(this.opened == false) {
			
			for(int i = 0; i < this.width; i++) {
				
				if(i == 1) {
					
					this.paddingX = 5 + this.invSlotdefSize;  
				}

				if(controls.getMousePosX() >= i * paddingX && controls.getMousePosX() <=  i * paddingX + this.invSlotdefSize
							&& controls.getMousePosY() >= 0 * paddingY && controls.getMousePosY() <= 0 * paddingY + this.invSlotdefSize && controls.isLeftMouseClicked()) {
						
						
					this.selectedCol = i;
		
							
				}
			
			}
		}
		
		if(controls.isLeftMouseClicked()) {
		
			if(this.inventory[this.selectedRow][this.selectedCol] != null) {
				
				
				super.useItem(controls, chunk ,e);
				
				return true;
				
			}

			
		}
		
		return false;
		
	}

	
}
