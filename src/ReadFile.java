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
        for (HashMap<String, String> process : processes) {
            System.out.println("PID: " + process.get("pid"));
            System.out.println("Arrival: " + process.get("arrivalTime"));
            System.out.println("Burst: " + process.get("burstTime"));
            System.out.println("Priority: " + process.get("priority"));
            System.out.println("---");
            }
        return processes;
    }
    public void runProcesses() {
        List<HashMap<String, String>> processes = readProcesses();
        
        for (HashMap<String, String> process : processes) {
            int pid = Integer.parseInt(process.get("pid"));
            int burstTime = Integer.parseInt(process.get("burstTime"));
            int arrivalTime = Integer.parseInt(process.get("arrivalTime"));
            int priority = Integer.parseInt(process.get("priority"));


            try{
                Thread.sleep(arrivalTime * 1000);
            } catch (InterruptedException e){}
            ProcessThread thread = new ProcessThread(pid, burstTime, arrivalTime, priority);
            thread.start();
        }
    }
    
    public static void main(String[] args) {
        ReadFile scheduler = new ReadFile();
        scheduler.runProcesses();
    }
}
