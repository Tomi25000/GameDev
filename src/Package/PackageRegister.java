package Package;


import java.io.File;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import AssetManager.JsonLoader;






public class PackageRegister {
	
	private static Map<Class<?>, Integer> classToID = new HashMap<>();
	private static Map<Integer, Class<?>> IDToClass = new HashMap<>();
	
	
	public static void addId(Class<?> c) {
		
	    int id = c.getName().hashCode();
	    
		classToID.putIfAbsent(c, id);
		
		IDToClass.putIfAbsent(classToID.get(c), c);
		
	}
	
	public PackageRegister() {
		

		
	}
	
	public static int getId(Class<?> s) {
		
		return classToID.get(s);
		
	}
	
	public static Class<?> getClass(int i) {
		
		return IDToClass.get(i);
		
	}
	
	public static void loadAllData() {
		
		Type type = new TypeToken<Map<Integer, String>>(){}.getType();
		
		Map<Integer, String> data = JsonLoader.loadMapWithTwoAtributes("Datas" + File.separator + "Package" + File.separator + "Ids.json", type);

		for(Map.Entry<Integer, String> entry : data.entrySet()) {
			
			
			Class<?> clazz;
			try {
				clazz = Class.forName(entry.getValue());
				
				System.out.println(clazz);
				addId(clazz);
			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			

		}
		
		
		
		
		
	}
}
