/*
Author: Tony Arrington
Email: Tarrington1029@my.fit.edu
Course: CSE2010
Section: 2
Description of this file: Contains all fo the classes plus main code in order to 
order an emergincy room for doctors and nurces
*/

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.LinkedList;
import java.util.Scanner;

public class HW4 {
   // Creates a doctor class to keep up with their name, if their working, and the time that they are working
    public static class doctor {
        String name;
        boolean working;
        int time;

        /**
         * Creates a new doctor with the name specified
         *
         * @param name
         */
        public doctor(String name, int time) {
            this.name = name;
            this.time = time;
            working = false;
        }

        /**
         * Checks if a doctor is currently working
         *
         * @return
         */
        public boolean isWorking() {
            if (working) {
                return true;
            }
            return false;
        }
    }
       // Creates a nurse class to keep up with their name, if their working, and the time that they are working
    public static class nurse {
        String name;
        boolean working;
        int time;

        /**
         * Creates a new nurse with the name specified
         *
         * @param name
         */
        public nurse(String name, int time) {
            this.name = name;
            this.time = time;
            working = false;
        }

        /**
         * Checks if a nurse is currently working
         *
         * @return
         */
        public boolean isWorking() {
            if (working) {
                return true;
            }
            return false;
        }
    }
   // Creates a patient class to keep up with their name, the time the came in, and their treatment time
    static class patient {
        int esi;
        int treatTime;
        int time;
        String name;
        /**
         * Creates a patent and assines name time and esi to them, while also calcuating the nessassary time
         * treatment takes
         * @param name
         * @param time
         * @param esi
         */
        public patient(String name, int time, int esi) {
            this.name = name;
            this.time = time;
            this.esi = esi;
            this.treatTime = expo(7 - esi);
        }
        /**
         * returns the treatment time
         * @return 
         */
        public int getTreatTime() {
            return treatTime;
        }
        /**
         * a recursive function that helps find the treatment time by finding 2^(7-pow)
         * @param pow
         * @return
         */
        public static int expo(int pow) {
            // When the power is 0 return 1 and start multiplying
            if (pow < 1) {
                return 1;
            } else {
                // When the power is greater than 0 then multiply the next awnser by 2
                return 2 * expo(pow - 1);
            }
        }
    }

    /**
     * Returns a new value of time when adding 2 times together, keeping it in HHMM format
     * @param time
     * @param addedTime
     * @return
     */
    public static int convertTime(int time, int addedTime) {
        int hours = time / 100;
        int mins = time % 100;

        // Add the provided time
        hours += addedTime / 60;
        mins += addedTime % 60;

        // Check for overflow in minutes
        if (mins >= 60) {
            hours++;
            mins %= 60;
        }

        // Ensure hours stay within the 24-hour format
        hours %= 24;

        // Calculate the new time in HHMM format
        int newTime = (hours * 100) + mins;

        return newTime;
    }
    /**
     * Checks if the time added is in HHMM format
     * @param time
     */
    public static void checkTime(int time) {
        int hours = time / 100;
        int min = time % 100;
        if (min >= 60 || hours >= 24) {
            System.out.println("invalid time");
        }
    }

    /**
     * Checks through all the doctors in a heap of doctors to see if they are available for any patient in the heap of patients
     * @param time
     * @param doctors
     * @param events
     * @param patients
     */
    public static void checkDoctors(int time, HeapPriorityQueue<Integer, doctor> doctors, HeapPriorityQueue<Integer, String> events, HeapPriorityQueue<Integer, patient> patients) {

      // Keep track of available and working doctors
      LinkedList<doctor> availableDoctors = new LinkedList<>();
      LinkedList<doctor> workingDoctors = new LinkedList<>();
  
      // Iterate through the doctors in the order they appear in the heap.
      while (!doctors.isEmpty()) {
          doctor doc = doctors.removeMin().getValue();
          if (!doc.isWorking() && doc.time <= time) {
              doc.working = false;
              availableDoctors.add(doc);
          } else { 
              // If a doctor is not available yet or is already working, add them back to the heap.
              doc.working = true;
              workingDoctors.add(doc);
          }
      }

      // Handle each available doctor.
      for (doctor doc : availableDoctors) {
          if (!patients.isEmpty() && !doc.isWorking() && doc.time <= time) {
              // A patient is waiting and the doctor is available and not working, so start treatment.
              patient p = patients.removeMin().getValue();
              // Calculate the time it takes to treat the patient.
              int treatmentTime = p.getTreatTime();
              // Schedule when the doctor finishes treating the patient.
              int finishTime = convertTime(time, treatmentTime);
  
              // Set isWorking to true when a doctor starts treating a patient
              doc.working = true;
  
              doctors.insert(finishTime, doc);
              // Insert relevant events into the event queue.
              events.insert(time, "DoctorStartsTreatingPatient " + time + " " + doc.name + " " + p.name);
              events.insert(finishTime, "DoctorFinishesTreatmentAndPatientDeparts " + finishTime + " " + doc.name + " " + p.name);
              
          } else {
              // If there's no patient waiting or the doctor is already working, add the doctor back to the heap.
              doctors.insert(doc.time, doc);
          }
      }
      // Adds the doctors who could not help any patients back into the heap
      for (doctor doc : workingDoctors) {
        if (doc.time <= time){
          doc.working = false;
        }
        doctors.insert(doc.time, doc);
      }
  }
  
    /**
    * Checks through all the nurses in a heap of nurses to see if they are available for any patient in the heap of patients
    *  only if the patients esi is 5
     * @param time
     * @param nurses
     * @param events
     * @param patients
     */
    public static void checkNurses(int time, HeapPriorityQueue<Integer, nurse> nurses, HeapPriorityQueue<Integer, String> events, HeapPriorityQueue<Integer, patient> patients) {
        LinkedList<nurse> availableNurses = new LinkedList<>();
        LinkedList<nurse> workingNurses = new LinkedList<>();

        // Check available nurses
        while (!nurses.isEmpty() && !nurses.min().getValue().isWorking()) {
            nurse n = nurses.removeMin().getValue();
            if (n.time <= time) {
                n.working = true;
                availableNurses.add(n);
            } else {
                n.working = false;
                nurses.insert(n.time, n);
            }
        }

        // Handle available nurses
        for (nurse n : availableNurses) {
            if (!patients.isEmpty() && n.time <= time) {
                patient p = patients.min().getValue();
                if (p.esi == 5) {
                    patients.removeMin();
                    int finishTime = convertTime(time, 10);  // Nurses treat ESI 5 patients in 10 minutes
                    events.insert(time, "NurseStartsTreatingPatient " + time + " " + n.name + " " + p.name);
                    events.insert(finishTime, "NurseFinishesTreatmentAndPatientDeparts " + finishTime + " " + n.name + " " + p.name);
                    
                    nurses.insert(finishTime, n);
                }
            } else {
                nurses.insert(n.time, n);
            }
        }

        // Add working nurses back to the heap
        for (nurse n : workingNurses) {
        if (n.time <= time){
          n.working = false;
        }
        nurses.insert(n.time, n);
      }
    }

    /**
     * Main method that takes in the file of when patients arrive into the emerincey room
     * Then determines when doctors and nurses should be working in order for the room to run smoothly
     * @param args
     * @throws FileNotFoundException
     */
    public static void main(String[] args) throws FileNotFoundException {
        /* description of variables */
        final File file = new File(args[0]);
        final Scanner scan = new Scanner(file);
        BufferedReader br = new BufferedReader(new FileReader(file));

        // Initialize data structures
        HeapPriorityQueue<Integer, String> events = new HeapPriorityQueue<>();

        HeapPriorityQueue<Integer, doctor> doctors = new HeapPriorityQueue<Integer, doctor>();
        doctors.insert(0, new doctor("Bob", 0));
        doctors.insert(0, new doctor("Alice", 0));

        HeapPriorityQueue<Integer, nurse> nurses = new HeapPriorityQueue<Integer, nurse>();
        nurses.insert(0, new nurse("Nancy", 0));
        nurses.insert(0, new nurse("Oliver", 0));

        HeapPriorityQueue<Integer, patient> Patients = new HeapPriorityQueue<Integer, patient>();

        // Scans through the file and initialises lines indivisually 
        while (scan.hasNextLine()) {
            String fullEvent = scan.nextLine();
            String[] event = fullEvent.split(" ");
            String patientName;
            int time = Integer.parseInt(event[1]);
            int esi = 0;
            // Checks for what commmand the start of the line is
            switch (event[0]) {
                case "PatientArrives":
                    patientName = event[2];
                    checkTime(time);
                    esi = Integer.parseInt(event[3]);
                    patient newPatient = new patient(patientName, time, esi);
                    Patients.insert(time, newPatient);
                    Patients.heapify();
                    events.insert(time, fullEvent);
                    events.heapify();
                    break;
                case "DoctorArrives":
                    String doctorName = event[2];
                    checkTime(time);
                    doctor newDoctor = new doctor(doctorName, time);
                    doctors.insert(time, newDoctor);
                    break;
                default:
                
            }
            // Checks if the patients need a doctor or a nurse
            if (esi == 5) {
            checkNurses(time, nurses, events, Patients);
            }
            checkDoctors(time, doctors, events, Patients);
        }
        
        // Orders the events and print the results
        while (!events.isEmpty()) {
            Entry<Integer, String> eventEntry = events.removeMin();
            System.out.println(eventEntry.getValue());
        }
    }
}

