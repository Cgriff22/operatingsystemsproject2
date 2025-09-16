import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public class ReadFile {
    public List<HashMap<String, String>> readProcesses(){
        List<HashMap<String, String>> processes = new ArrayList<>();
        
        try(BufferedReader reader = new BufferedReader(new FileReader("processes.txt"))) {
            reader.readLine(); 
            
            String line;
            while ((line = reader.readLine()) != null){
                String[] parts = line.split("\\s+");
                HashMap<String, String> process = new HashMap<>();
                process.put("pid", parts[0]);
                process.put("arrivalTime", parts[1]);
                process.put("burstTime", parts[2]);
                process.put("priority", parts[3]);
                processes.add(process);
            }
        } catch (IOException e){
            e.printStackTrace();
        }
        return processes;
    }
    
    public void runProcesses() {
        List<HashMap<String, String>> processes = readProcesses();
        
        for (HashMap<String, String> process : processes) {
            int pid = Integer.parseInt(process.get("pid"));
            int burstTime = Integer.parseInt(process.get("burstTime"));
            
            ProcessThread thread = new ProcessThread(pid, burstTime);
            thread.start();
        }
        
    }
    
    public static void main(String[] args) {
        ReadFile scheduler = new ReadFile();
        scheduler.runProcesses();
        
    }
}