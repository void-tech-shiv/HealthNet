import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVLoader {
    public static List<Patient> loadPatients(String filePath) {
        List<Patient> patientList = new ArrayList<>();
        String line = "";
        String cvsSplitBy = ",";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            // Skip the header
            br.readLine();

            while ((line = br.readLine()) != null) {
                // use comma as separator
                String[] data = line.split(cvsSplitBy);

                // Handle missing or extra columns safely
                if (data.length >= 18) {
                    try {
                        int patientId = Integer.parseInt(data[0].trim());
                        String name = data[1].trim();
                        int age = Integer.parseInt(data[2].trim());
                        String gender = data[3].trim();
                        String disease = data[4].trim();
                        String bloodGroup = data[5].trim();
                        String phone = data[6].trim();
                        String address = data[7].trim();
                        String city = data[8].trim();
                        String state = data[9].trim();
                        String doctor = data[10].trim();
                        int heightCm = Integer.parseInt(data[11].trim());
                        int weightKg = Integer.parseInt(data[12].trim());
                        String bloodPressure = data[13].trim();
                        int sugarLevelMgDl = Integer.parseInt(data[14].trim());
                        int heartRateBpm = Integer.parseInt(data[15].trim());
                        String admissionDate = data[16].trim();
                        String dischargeDate = data[17].trim();

                        Patient p = new Patient(patientId, name, age, gender, disease, bloodGroup, phone, address,
                                city, state, doctor, heightCm, weightKg, bloodPressure, sugarLevelMgDl, heartRateBpm,
                                admissionDate, dischargeDate);
                        patientList.add(p);
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping line due to parse error: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the dataset: " + e.getMessage());
        }

        return patientList;
    }

    public static void savePatients(String filePath, List<Patient> patients) {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(filePath))) {
            pw.println("PatientID,Name,Age,Gender,Disease,BloodGroup,Phone,Address,City,State,Doctor,Height_cm,Weight_kg,BloodPressure,SugarLevel_mg_dL,HeartRate_bpm,AdmissionDate,DischargeDate");
            for (Patient p : patients) {
                pw.printf("%d,%s,%d,%s,%s,%s,%s,%s,%s,%s,%s,%d,%d,%s,%d,%d,%s,%s%n",
                        p.patientId, p.name, p.age, p.gender, p.disease, p.bloodGroup, p.phone,
                        p.address, p.city, p.state, p.doctor, p.heightCm, p.weightKg, p.bloodPressure,
                        p.sugarLevelMgDl, p.heartRateBpm, p.admissionDate, p.dischargeDate);
            }
        } catch (IOException e) {
            System.err.println("Error writing the dataset: " + e.getMessage());
        }
    }
}
