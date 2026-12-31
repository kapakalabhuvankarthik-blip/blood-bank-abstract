import java.time.LocalDate;
import java.util.*;

public class BloodBankCore {

    static class Donor {
        String id, name, group;
        Donor(String id, String name, String group) {
            this.id = id;
            this.name = name;
            this.group = group;
        }
        public String toString() {
            return "[" + id + "] " + name + " (" + group + ")";
        }
    }

    static class BloodUnit {
        String group;
        LocalDate expiry;
        BloodUnit(String group, LocalDate expiry) {
            this.group = group;
            this.expiry = expiry;
        }
        public String toString() {
            return group + " (Exp: " + expiry + ")";
        }
    }

    static class EmergencyRequest {
        String hospital, group;
        EmergencyRequest(String hospital, String group) {
            this.hospital = hospital;
            this.group = group;
        }
    }

    static List<Donor> donors = new ArrayList<>();
    static List<BloodUnit> units = new ArrayList<>();
    static Map<String, Integer> stock = new HashMap<>();
    static Queue<EmergencyRequest> requests = new LinkedList<>();

    static void addDonor(String id, String name, String group) {
        donors.add(new Donor(id, name, group));
    }

    static void addBloodUnit(String group, LocalDate expiry) {
        units.add(new BloodUnit(group, expiry));
        stock.put(group, stock.getOrDefault(group, 0) + 1);
    }

    // Sorting: First Expiry, First Out (FEFO) - O(n log n)
    static void sortUnitsByExpiry() {
        units.sort(Comparator.comparing(u -> u.expiry));
    }

    // Linear Search: Find matching donors - O(n)
    static List<Donor> searchDonorsByGroup(String targetGroup) {
        List<Donor> found = new ArrayList<>();
        for (Donor d : donors) {
            if (d.group.equalsIgnoreCase(targetGroup)) {
                found.add(d);
            }
        }
        return found;
    }

    // Queue (FIFO) + Dictionary update - O(1)
    static String serveNextRequest() {
        if (requests.isEmpty()) return "No pending requests";
        EmergencyRequest req = requests.poll();
        int available = stock.getOrDefault(req.group, 0);
        if (available == 0) {
            return "Out of stock for " + req.group + " (" + req.hospital + ")";
        }
        stock.put(req.group, available - 1);
        return "Issued 1 unit of " + req.group + " to " + req.hospital;
    }

    static void checkLowStockAlerts() {
        System.out.println("Low-Stock Alerts (< 3 units):");
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            if (entry.getValue() < 3) {
                System.out.println("ALERT: " + entry.getKey() + " -> " + entry.getValue() + " units");
            }
        }
    }

    public static void main(String[] args) {
        addDonor("D101", "Ravi", "O+");
        addDonor("D202", "Asha", "A+");
        addDonor("D303", "John", "O+");

        addBloodUnit("O+", LocalDate.of(2026, 12, 20));
        addBloodUnit("O+", LocalDate.of(2026, 12, 12));
        addBloodUnit("A-", LocalDate.of(2026, 12, 15));

        sortUnitsByExpiry();
        System.out.println("Units (FEFO): " + units);
        System.out.println("O+ Donors: " + searchDonorsByGroup("O+"));

        requests.add(new EmergencyRequest("City Hospital", "O+"));
        requests.add(new EmergencyRequest("Apollo Care", "B+"));
        System.out.println(serveNextRequest());
        System.out.println(serveNextRequest());

        checkLowStockAlerts();
    }
}