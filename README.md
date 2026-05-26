# Hospital Priority Queue Scheduler

A Java simulation of an emergency room scheduling system that uses a min-heap priority queue to assign patients to available doctors and nurses in order of availability.

## How It Works

Patients, doctors, and nurses are read from an input file. Doctors and nurses are dispatched to patients using a `HeapPriorityQueue` ordered by the time each staff member becomes available again. This ensures the earliest-available staff member is always assigned next.

## Project Structure

| File | Description |
|------|-------------|
| `HW4.java` | Main class with doctor, nurse, and patient inner classes and scheduling logic |
| `HeapPriorityQueue.java` | Array-based binary min-heap implementation |
| `AbstractPriorityQueue.java` | Abstract base class for the priority queue |
| `PriorityQueue.java` | Priority queue interface |
| `Entry.java` | Key-value entry interface |
| `DefaultComparator.java` | Natural-order comparator |
| `hw4in1.txt` / `hw4in2.txt` | Sample input files |

## Requirements

- Java 8 or higher

## Compile & Run

```bash
javac Entry.java DefaultComparator.java AbstractPriorityQueue.java PriorityQueue.java HeapPriorityQueue.java HW4.java
java HW4 hw4in1.txt
java HW4 hw4in2.txt
```

## Input File Format

```
<NumDoctors> <NumNurses>
Doctor <Name> <ServiceTime>
Nurse <Name> <ServiceTime>
Patient <Name> <ArrivalTime>
```

## Author

Tony Arrington — 2023
