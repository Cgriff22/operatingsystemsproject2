import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.*;

public class ReadFile {
    // semaphores 
    private static Semaphore emptySlots = new Semaphore(5);    // Buffer capacity 
    private static Semaphore filledSlots = new Semaphore(0);   // Available items 
    private static Semaphore mutex = new Semaphore(1);         // Mutual exclusion for buffer access
    
    // Shared buffer 
    private static List<Integer> buffer = new ArrayList<>();
    
    // create list of processes. Represent processes using hashmap to store different variables
    public List<HashMap<String, String>> readProcesses(){
        List<HashMap<String, String>> processes = new ArrayList<>();

        // read the file
        try(BufferedReader reader = new BufferedReader(new FileReader("processes.txt"))) {
            reader.readLine();
            
            String line;
            while ((line = reader.readLine()) != null){

                // split the file into words
                String[] parts = line.split("\\s+");
                // create hash map
                HashMap<String, String> process = new HashMap<>();
                process.put("pid", parts[0]);
                process.put("arrivalTime", parts[1]);
                process.put("burstTime", parts[2]);
                process.put("state", parts[3]);
                processes.add(process);
            }
        } catch (IOException e){
            e.printStackTrace();
        }
        // sort by arrival time
        processes.sort(Comparator.comparing(process -> Integer.parseInt(process.get("arrivalTime"))));
        
        for (HashMap<String, String> process : processes) {
            System.out.println("PID: " + process.get("pid"));
            System.out.println("Arrival: " + process.get("arrivalTime"));
            System.out.println("Burst: " + process.get("burstTime"));
            System.out.println("State: " + process.get("state"));
            System.out.println("");
        }
        return processes;
    }

    // this function runs the threads    
    public void runProcesses() {
        List<HashMap<String, String>> processes = readProcesses();
        
        int lastArrivalTime = 0;

        for (HashMap<String, String> process : processes) {
            int pid = Integer.parseInt(process.get("pid"));
            int burstTime = Integer.parseInt(process.get("burstTime"));
            int arrivalTime = Integer.parseInt(process.get("arrivalTime"));
            int state = Integer.parseInt(process.get("state"));
            boolean isProducer = (state == 1); // 1 = producer, 0 = consumer

            // Sleep for the difference in arrival times
            int sleepTime = arrivalTime - lastArrivalTime;
            if (sleepTime > 0) {
                try{
                    Thread.sleep(sleepTime * 1000);
                } catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                }
            }
            
            // Create and start the process thread
            ProcessThread thread = new ProcessThread(pid, burstTime, isProducer, 
                                                   emptySlots, filledSlots, mutex, buffer);
            thread.start();
            
            System.out.println("Time " + arrivalTime + ": Process " + pid + " started (" + 
                             (isProducer ? "Producer" : "Consumer") + ")");
            
            lastArrivalTime = arrivalTime;
        }
    }
    
    public static void main(String[] args) {
        ReadFile scheduler = new ReadFile();
        scheduler.runProcesses();
    }
}

// ProcessThread using explicit semaphores
class ProcessThread extends Thread {
    private int pid, burstTime;
    private boolean isProducer;
    private Semaphore emptySlots, filledSlots, mutex;
    private List<Integer> buffer;
    
    public ProcessThread(int pid, int burstTime, boolean isProducer, 
                        Semaphore emptySlots, Semaphore filledSlots, 
                        Semaphore mutex, List<Integer> buffer) {
        this.pid = pid;
        this.burstTime = burstTime;
        this.isProducer = isProducer;
        this.emptySlots = emptySlots;
        this.filledSlots = filledSlots;
        this.mutex = mutex;
        this.buffer = buffer;
    }
    
    @Override
    public void run() {
        try {
            
            // Each thread performs its operation
            if (isProducer) {
                produce();
            } else {
                consume();
            }
            
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private void produce() throws InterruptedException {
        // generates random item to add to semaphore so I can track if correct items are entering/leaving
        int item = pid * 100 + (int)(Math.random() * 100);
        
        emptySlots.acquire();    // Wait for empty slot 
        mutex.acquire();         // Enter critical section 
        
        // add to buffer
        buffer.add(item);
        System.out.println("Process " + pid + " produced: " + item + " (Buffer size: " + buffer.size() + ")");
        
        mutex.release();         // Exit critical section 
        filledSlots.release();   // Signal item available 
    }
    
    private void consume() throws InterruptedException {
    
        filledSlots.acquire();   // Wait for item 
        mutex.acquire();         // Enter critical section 
        
        // remove from buffer
        if (!buffer.isEmpty()) {
            int item = buffer.remove(0);  // Remove first item 
            System.out.println("Process " + pid + " consumed: " + item + " (Buffer size: " + buffer.size() + ")");
        }
        
        mutex.release();         // Exit critical section 
        emptySlots.release();    // Signal slot available 
    }
}