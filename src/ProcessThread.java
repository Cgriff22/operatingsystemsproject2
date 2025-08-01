class ProcessThread extends Thread {
    
    int pid, burstTime, arrivalTime, priority, turnaroundTime;
    public ProcessThread(int pid, int burstTime, int arrivalTime, int priority) {
        
        this.pid = pid;
        this.burstTime = burstTime;
        this.arrivalTime = arrivalTime;
        this.priority = priority;
        this.turnaroundTime = burstTime + arrivalTime;
    }
    public void run() {
        
        System.out.println("Process " + pid + " started at time " + arrivalTime);
        try {
            Thread.sleep(burstTime * 1000);

        } catch (InterruptedException e) {}
            System.out.println("Process " + pid + " finished at time " + turnaroundTime);
    }
}

