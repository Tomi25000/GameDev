package Controls;


import io.netty.buffer.ByteBuf;



import java.io.File;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;


import com.google.gson.reflect.TypeToken;

import AssetManager.JsonLoader;





public class Controls {

	private  static Map<Integer, String> keyBinding = new HashMap<>();
	private  Map<Integer, Boolean> isPressedKey = new HashMap<>();
	private  Map<Integer, Boolean> isReleasedKey = new HashMap<>();
	
	private int mouseX;
	private int mouseY;
	
	private boolean clickedLeftMouse = false;
	private boolean isLeftMouseDown = false;
	private boolean isLeftMouseUp = false;
	
	private boolean InventoryFlag = false;
	
	
	public static void Init() {
		
		Type type = new TypeToken<Map<String, String>>(){}.getType();
		
		keyBinding = JsonLoader.toHash("Datas" + File.separator + "Controls" + File.separator + "binds.json", type);
		

		
	}
    public Controls() {
    	
		for(Map.Entry<Integer, String> entry : keyBinding.entrySet()) {
			
			isPressedKey.put(entry.getKey(), false);
			isReleasedKey.put(entry.getKey(), false);
			
		}
		
    }
    
 
    public void update(ByteBuf data) {
 

    	for(Map.Entry<Integer, Boolean> entry : isPressedKey.entrySet()) {
    		
    		boolean d = data.readBoolean();
    		
    		isPressedKey.put(entry.getKey(), d);
    		
    	}
    	
    	for(Map.Entry<Integer, Boolean> entry : isReleasedKey.entrySet()) {
    		
    		boolean d = data.readBoolean();
    		
    		isReleasedKey.put(entry.getKey(), d);
    		
    	}
    	
    	mouseX = data.readInt();
    	mouseY = data.readInt();
    	clickedLeftMouse = data.readBoolean();
    	isLeftMouseDown = data.readBoolean();
    	isLeftMouseUp = data.readBoolean();
    	
    	if(isReleasedKey.get("Inventory".hashCode())) {
    		
    		this.InventoryFlag = false;
    	}
    	
    }




    
	public boolean isLeftMouseClicked() {
		
		return this.clickedLeftMouse;
		
	}
	
    public boolean isLeftMouseDown() {
    	
    	return this.isLeftMouseDown;
    }
    
    public boolean isLeftMouseUp() {
    	
    	return this.isLeftMouseUp;
    }
    
    
    public boolean moveUp() {
    	
        return isPressedKey.get("Up".hashCode());
        
    }

    public boolean moveDown() {
    	
        return isPressedKey.get("Down".hashCode());
        
    }

    public boolean moveLeft() {
    	
        return isPressedKey.get("Left".hashCode());
        
    }

    public boolean moveRight() {
    	
        return isPressedKey.get("Right".hashCode());
        
    }
    public boolean inventoryPressed() {
    	
    	if(this.InventoryFlag == false && isPressedKey.get("Inventory".hashCode())) {
    		
    		this.InventoryFlag = true;
    	    return true;
    	}

        return false;
    }
    
    public int getMousePosX() {
    	
        return this.mouseX;

    }
    
    
    public int getMousePosY() {
    	
        return this.mouseY;

    }
    
}
