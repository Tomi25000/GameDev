package AssetManager;

import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.lang.reflect.Type;

public class JsonLoader {

    public static <K, V> Map<K, V> loadMapWithTwoAtributes(String filePath, Type type) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileReader reader = new FileReader(filePath)) {
        	
            Map<K, V> map = gson.fromJson(reader, type);
            
            return map;
            
        } catch (IOException e) {
        	
            e.printStackTrace();
            
            return null;
            
        }
    }
    
    public static <V, K ,T> Map<V, Map<K, T>> loadMapWithThreeAtributs(String filePath, Type type) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileReader reader = new FileReader(filePath)) {
        	
        	Map<V, Map<K, T>> map = gson.fromJson(reader, type);
            
            return map;
            
        } catch (IOException e) {
        	
            e.printStackTrace();
            
            return null;
            
        }
    }
    
    public static Map<Integer, String> toHash(String filePath, Type type) {
    	
    	Map<String, String> temp = loadMapWithTwoAtributes(filePath, type);
    	
    	Map<Integer, String> data = new HashMap<>();
    	
    	for(Map.Entry<String, String> entry: temp.entrySet()) {
    		
    		data.put(entry.getKey().hashCode(), entry.getValue());
    		
    	}
    	
    	return data;
    }
}
