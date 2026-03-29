package AssetManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.lang.reflect.Constructor;

import java.util.ArrayList;
import java.util.List;



import WorldAssets.WorldAssets;

public class MapDataManager {

		private List<WorldAssets> asset;
		public MapDataManager() {
			
			this.asset = new ArrayList<>();
			
			
		}
		
		
		
		public void loadMap(String path) {
			
			
		    try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
		        String line;
		        
		        int row = 0;
		        int col = 0;
		        while ((line = reader.readLine()) != null) {
		            line = line.trim();
		            if (line.isEmpty()) continue; 

		            String[] lineElements = line.split("\\s+"); 

		            for (String element : lineElements) {
		                if (element.isEmpty()) continue;

		                String[] data = element.split("::");
		                if (data.length != 2) {
		                    System.err.println("Hibás formátum: " + element);
		                    continue;
		                }

		                try {
		                	if(data[0].equals("0")) {
		                		
		                		 this.asset.add(null);
		                		 continue;
		                		 
		                	} 
		                    Class<?> clazz = Class.forName(data[0]);
		               
		                    Constructor<?> constructor = clazz.getDeclaredConstructor(int.class);
		                    
		                    WorldAssets asset = (WorldAssets) constructor.newInstance(Integer.parseInt(data[1]));
		 
		                    col++;
		                    if(col == 15) {
		                    	row++;
		                    	col = 0;
		                    }
		                
		                    this.asset.add(asset);

		                } catch (Exception e) {
		                    System.err.println("Nem sikerült feldolgozni: " + element);
		                    System.exit(0);
		                    e.printStackTrace();
		                }
		            }
		        }

		    } catch (IOException e) {
		        e.printStackTrace();
		        
		    	
		    }
		}
		
		public void saveMap(String path, WorldAssets[][] data) {
			
     	
     		
		    try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {

		        for (int row = 0; row < data.length; row++) {

		            for (int col = 0; col < data[row].length; col++) {
		                WorldAssets wa = data[row][col];

		                if (wa == null) {
		                    writer.write("0::0");
		                } else {
		                    writer.write(wa.getClass().getName() + "::" + wa.getState());
		                }

		                if (col < data[row].length - 1) {
		                    writer.write(" "); 
		                }
		            }

		            writer.newLine(); 
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}
		
	    
		
	    public List<WorldAssets> getData() {
	    	
	        return new ArrayList<>(this.asset);
	        
	    }


}
