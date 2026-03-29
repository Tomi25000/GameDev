package AssetManager;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class OwnSerializer {

	 public <T, V> void  saveData(Map<T, V> players, String path) {
		 

		 Gson gson = new GsonBuilder().setPrettyPrinting().create();
	    	
	    	try {
				FileWriter file = new FileWriter(path);
				
				gson.toJson(players, file);
				
				file.close();
			} catch (IOException e) {
	
				e.printStackTrace();
			}
		 
	 }
	 
	 public <T, V> Map<T, V> loadData(Type type, String path) {
		 
	        Gson gson = new GsonBuilder().setPrettyPrinting().create();

	        try (FileReader reader = new FileReader("PlayerDatas.json")) {
	            
	           return gson.fromJson(reader, type);
	            
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	        
	        return null;
		 
	 }
	
	
}
