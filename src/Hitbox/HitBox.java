package Hitbox;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HitBox implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private Map<String, List<Integer>> hitboxes;
	
	public HitBox(int x, int y, int width, int height) {
		
		this.hitboxes = new HashMap<>();
		
		List<Integer> topleft = new ArrayList<>();
		
		topleft.add(x);
		topleft.add(y);
		
		this.hitboxes.put("TopLeft", topleft);
		
		List<Integer> topright = new ArrayList<>();
		
		topright.add(x + width);
		topright.add(y);
		
		this.hitboxes.put("TopRight", topright);
		
		List<Integer> bottomleft = new ArrayList<>();
		
		bottomleft.add(x);
		bottomleft.add(y + height);
		
		this.hitboxes.put("BottomLeft", bottomleft);
		
		List<Integer> bottomright = new ArrayList<>();
		
		bottomright.add(x + width);
		bottomright.add(y + height);
		
		this.hitboxes.put("BottomRight", bottomright);
		
	}
	
	public List<Integer> getTopLeft() {
		
		return this.hitboxes.get("TopLeft");
		
	}
	
	public List<Integer> getTopRight() {
		
		return this.hitboxes.get("TopRight");
		
	}
	
	public List<Integer> getBottomLeft() {
		
		return this.hitboxes.get("BottomLeft");
		
	}
	
	public List<Integer> getBottomRight() {
		
		return this.hitboxes.get("BottomRight");
		
	}
	
}
