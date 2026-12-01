public class Process {
    String id;
    int arrival, burst, priority;
    int completion, turnaround, waiting, response;
    int remaining, firstStart = -1;

    public Process(String id, int arrival, int burst, int priority) {
        this.id = id;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
        remaining = burst;
    }

    Process copy() {
        return new Process(id, arrival, burst, priority);
    }

    void calculate(int time) {
        completion = time;
        turnaround = completion - arrival;
        waiting = turnaround - burst;
        response = firstStart - arrival;
    }
}