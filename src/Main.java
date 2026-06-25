import java.util.Scanner;
import java.util.List;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static String datasetPath = "../DataSet for Mediflow project.csv";
    private static List<Patient> patients = null;
    private static PatientBST bst = new PatientBST();
    
    private static DataRetrievalAnalytics analytics = new DataRetrievalAnalytics();
    private static InfectionTracker tracker = new InfectionTracker();
    private static CityLogisticsGraph logisticsGraph = new CityLogisticsGraph();

    public static void main(String[] args) {
        patients = CSVLoader.loadPatients(datasetPath);
        if (patients != null) {
            bst.buildTree(patients);
            analytics.initialize(patients);
            tracker.buildInfectionNetwork(patients);
            logisticsGraph.initialize(patients);
        }

        while (true) {
            System.out.println("\nHEALTHNET");
            System.out.println("INTELLIGENT HOSPITAL MANAGEMENT");
            System.out.println("===============================");
            System.out.println("1. Patient Management");
            System.out.println("2. Data Retrieval & Analytics");
            System.out.println("3. Contagious Disease Tracking");
            System.out.println("4. Logistics & Routing");
            System.out.println("5. Patient Sorting & Demographics");
            System.out.println("6. Resource Optimization (Greedy & DP)");
            System.out.println("7. Exit");
            System.out.print("\nChoice: ");

            int choice = getIntInput();

            switch (choice) {
                case 1: patientManagementMenu(); break;
                case 2: dataRetrievalAnalyticsMenu(); break;
                case 3: contagiousDiseaseTrackingMenu(); break;
                case 4: logisticsRoutingMenu(); break;
                case 5: patientSortingDemographicsMenu(); break;
                case 6: resourceOptimizationMenu(); break;
                case 7:
                    System.out.println("Exiting HealthNet... Goodbye!");
                    if (patients != null) CSVLoader.savePatients(datasetPath, patients);
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void patientManagementMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("PATIENT MANAGEMENT");
            System.out.println("==================");
            System.out.println("1. Add Patient");
            System.out.println("2. Display Patients");
            System.out.println("3. Minimum Patient ID");
            System.out.println("4. Maximum Patient ID");
            System.out.println("5. Discharge Patient");
            System.out.println("6. Sort Patients");
            System.out.println("7. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();

            switch (choice) {
                case 1:
                    System.out.print("Enter Patient ID: ");
                    int id = getIntInput();
                    System.out.print("Enter Patient Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Patient Age: ");
                    int age = getIntInput();
                    System.out.print("Enter Disease: ");
                    String disease = scanner.nextLine();

                    Patient newPatient = new Patient(id, name, age, "Unknown", disease, "Unknown", "Unknown", 
                                "Unknown", "Unknown", "Unknown", "Unknown", 0, 0, "Unknown", 0, 0, "Unknown", "Unknown");
                    if (patients != null) {
                        patients.add(newPatient);
                        bst.create(newPatient);
                        System.out.println("Patient added.");
                    }
                    break;
                case 2:
                    if (patients == null || patients.isEmpty()) {
                        System.out.println("No patients available.");
                    } else {
                        for (int i = 0; i < patients.size(); i++) {
                            System.out.println(patients.get(i).toString());
                        }
                    }
                    break;
                case 3:
                    Patient min = bst.getMinId();
                    if (min != null) System.out.println("Minimum Patient ID: " + min.patientId + " - " + min.name);
                    else System.out.println("No patients in tree.");
                    break;
                case 4:
                    Patient max = bst.getMaxId();
                    if (max != null) System.out.println("Maximum Patient ID: " + max.patientId + " - " + max.name);
                    else System.out.println("No patients in tree.");
                    break;
                case 5:
                    System.out.print("Enter Patient ID to discharge: ");
                    int idToDischarge = getIntInput();
                    if (patients != null) {
                        boolean removedFromTree = bst.delete(idToDischarge);
                        boolean removedFromList = patients.removeIf(p -> p.patientId == idToDischarge);
                        if (removedFromTree || removedFromList) {
                            try {
                                CSVLoader.savePatients(datasetPath, patients);
                                System.out.println("Patient discharged successfully.");
                            } catch (Exception e) {
                                System.out.println("Error writing to CSV: " + e.getMessage());
                            }
                        } else {
                            System.out.println("Patient ID not found.");
                        }
                    }
                    break;
                case 6:
                    if (patients != null) {
                        System.out.println("\nSort By:");
                        System.out.println("1. Alphabet");
                        System.out.println("2. Patient ID");
                        System.out.println("3. Age");
                        System.out.print("Choice: ");
                        int sortChoice = getIntInput();
                        if (sortChoice == 1) {
                            patients.sort(java.util.Comparator.comparing(p -> p.name.toLowerCase()));
                            System.out.println("Patients sorted by Alphabet.");
                        } else if (sortChoice == 2) {
                            patients.sort(java.util.Comparator.comparingInt(p -> p.patientId));
                            System.out.println("Patients sorted by Patient ID.");
                        } else if (sortChoice == 3) {
                            patients.sort(java.util.Comparator.comparingInt(p -> p.age));
                            System.out.println("Patients sorted by Age.");
                        } else {
                            System.out.println("Invalid choice.");
                        }
                    }
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void dataRetrievalAnalyticsMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("DATA RETRIEVAL & ANALYTICS");
            System.out.println("==========================");
            System.out.println("1. Retrieve EHR by Patient ID (BST Search)");
            System.out.println("2. Display Sample of Patients (BST Inorder)");
            System.out.println("3. Admission Date Analytics (Fenwick & Segment Tree)");
            System.out.println("4. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1:
                    System.out.print("Enter Patient ID to search: ");
                    Patient p = bst.search(getIntInput());
                    if (p != null) System.out.println("Found: " + p.toString());
                    else System.out.println("Not found.");
                    break;
                case 2:
                    bst.inorder();
                    break;
                case 3:
                    System.out.print("Enter Start Day Index: ");
                    int start = getIntInput();
                    System.out.print("Enter End Day Index: ");
                    int end = getIntInput();
                    analytics.displayTotalAdmissions(start, end);
                    analytics.displayPeakAdmissionDay(start, end);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void contagiousDiseaseTrackingMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("CONTAGIOUS DISEASE TRACKING");
            System.out.println("===========================");
            System.out.println("1. Trace Infection Spread (BFS)");
            System.out.println("2. Deep Trace Infection Spread (DFS)");
            System.out.println("3. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();
            if (choice == 3) return;

            if (choice == 1 || choice == 2) {
                System.out.print("Enter Start Patient ID: ");
                int id = getIntInput();
                if (choice == 1) tracker.traceInfectionSpreadBFS(id);
                else tracker.deepTraceInfectionSpreadDFS(id);
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void logisticsRoutingMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("LOGISTICS & ROUTING");
            System.out.println("===================");
            System.out.println("1. Find Shortest Ambulance Route (Dijkstra)");
            System.out.println("2. Find Shortest Ambulance Route (Bellman-Ford)");
            System.out.println("3. Design Logistics Supply Network (Kruskal)");
            System.out.println("4. Design Logistics Supply Network (Prim)");
            System.out.println("5. All-Pairs Shortest Distances (Floyd-Warshall)");
            System.out.println("6. Display Available Cities");
            System.out.println("7. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1:
                    System.out.print("Enter Start City Name or Index: ");
                    logisticsGraph.dijkstra(scanner.nextLine().trim());
                    break;
                case 2:
                    System.out.print("Enter Start City Name or Index: ");
                    logisticsGraph.bellmanFord(scanner.nextLine().trim());
                    break;
                case 3: logisticsGraph.kruskalMST(); break;
                case 4: logisticsGraph.primMST(); break;
                case 5: logisticsGraph.floydWarshall(); break;
                case 6: logisticsGraph.printCities(); break;
                case 7: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void patientSortingDemographicsMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("PATIENT SORTING & DEMOGRAPHICS");
            System.out.println("==============================");
            System.out.println("1. Sort Patients by Heart Rate (QuickSort)");
            System.out.println("2. Sort Patients by Sugar Level (HeapSort Max)");
            System.out.println("3. Sort Patients by Weight (HeapSort Min)");
            System.out.println("4. Sort Patients by Name (MergeSort)");
            System.out.println("5. Sort Patients by Age (CountSort)");
            System.out.println("6. Sort Patients by Phone (RadixSort)");
            System.out.println("7. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();
            if (choice == 7) return;

            if (patients != null) {
                switch (choice) {
                    case 1: AdvancedSorter.sortPatientsByHeartRate(patients); break;
                    case 2: AdvancedSorter.sortPatientsBySugarLevel(patients); break;
                    case 3: AdvancedSorter.sortPatientsByWeight(patients); break;
                    case 4: AdvancedSorter.sortPatientsByName(patients); break;
                    case 5: AdvancedSorter.sortPatientsByAge(patients); break;
                    case 6: AdvancedSorter.sortPatientsByPhone(patients); break;
                    default: System.out.println("Invalid choice."); break;
                }
            } else {
                System.out.println("No patients available.");
            }
        }
    }

    private static void resourceOptimizationMenu() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("RESOURCE OPTIMIZATION");
            System.out.println("=====================");
            System.out.println("1. Schedule ICU Beds (Activity Selection)");
            System.out.println("2. Emergency Airlift Triage (Knapsack 0/1)");
            System.out.println("3. Pharmacy Dosage Calculator (Coin Change)");
            System.out.println("4. Back");
            System.out.print("\nChoice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1:
                    ResourceOptimizer.scheduleICUBeds(patients);
                    break;
                case 2:
                    System.out.print("Enter Helicopter Max Weight Capacity (kg): ");
                    ResourceOptimizer.emergencyAirliftTriage(patients, getIntInput());
                    break;
                case 3:
                    System.out.print("Enter Target Prescription Dosage (mg): ");
                    ResourceOptimizer.calculatePharmacyDosage(getIntInput());
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
