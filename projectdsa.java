import java.time.LocalDate;
import java.util.*;

public class BloodBankSystem {

    // ---------------------------------------------------------
    // DATA MODELS
    // ---------------------------------------------------------
    static class Donor {
        String id;
        String name;
        String group;

        Donor(String id, String name, String group) {
            this.id = id;
            this.name = name;
            this.group = group;
        }

        @Override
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

        @Override
        public String toString() {
            return group + " (Expires: " + expiry + ")";
        }
    }

    static class EmergencyRequest {
        String hospital;
        String group;

        EmergencyRequest(String hospital, String group) {
            this.hospital = hospital;
            this.group = group;
        }
    }

    // ---------------------------------------------------------
    // CORE DATA STRUCTURES (From Blood Bank Slides + CO1/CO3)
    // ---------------------------------------------------------
    static List<Donor> donors = new ArrayList<>();               // Dynamic Array [CO3]
    static List<BloodUnit> units = new ArrayList<>();            // Dynamic Array [CO3]
    static Map<String, Integer> stock = new HashMap<>();         // Dictionary / HashMap [CO1]
    static Queue<EmergencyRequest> requests = new LinkedList<>(); // FIFO Queue

    // ---------------------------------------------------------
    // 1. CORE BLOOD BANK OPERATIONS
    // ---------------------------------------------------------
    static void addDonor(String id, String name, String group) {
        donors.add(new Donor(id, name, group));                  // Amortised O(1) [CO3]
    }

    static void addBloodUnit(String group, LocalDate expiry) {
        units.add(new BloodUnit(group, expiry));
        stock.put(group, stock.getOrDefault(group, 0) + 1);      // O(1) update [CO1]
    }

    // First Expiry, First Out (FEFO): Sort units by nearest expiry - O(n log n)
    static void sortUnitsByExpiry() {
        units.sort(Comparator.comparing(u -> u.expiry));
    }

    // Linear search for donors with matching blood group - O(n) [CO1, CO3, CO4]
    static List<Donor> searchDonorsByGroup(String targetGroup) {
        List<Donor> found = new ArrayList<>();
        for (Donor d : donors) {
            if (d.group.equalsIgnoreCase(targetGroup)) {
                found.add(d);
            }
        }
        return found;
    }

    // Serve oldest emergency request (FIFO Queue) + update Dictionary [CO1]
    static String serveNextRequest() {
        if (requests.isEmpty()) return "No pending requests";
        EmergencyRequest req = requests.poll();                  // O(1) dequeue
        int available = stock.getOrDefault(req.group, 0);        // O(1) lookup [CO1]
        if (available == 0) {
            return "Out of stock for " + req.group + " (" + req.hospital + ")";
        }
        stock.put(req.group, available - 1);                     // O(1) update [CO1]
        return "Issued 1 unit of " + req.group + " to " + req.hospital;
    }

    // Check critical stock levels (< 3 units)
    static void checkLowStockAlerts() {
        System.out.println("\n--- Low-Stock Alerts (< 3 units) ---");
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            if (entry.getValue() < 3) {
                System.out.println("ALERT: " + entry.getKey() + " is critical (" + entry.getValue() + " units)");
            }
        }
    }

    // ---------------------------------------------------------
    // 2. CO1: COMPLEXITY & TIME-SPACE TRADE-OFF
    // ---------------------------------------------------------
    // Brute Force duplicate donor ID check: O(n^2) time, O(1) space
    static boolean hasDuplicateDonorBrute() {
        for (int i = 0; i < donors.size(); i++) {
            for (int j = i + 1; j < donors.size(); j++) {
                if (donors.get(i).id.equals(donors.get(j).id)) return true;
            }
        }
        return false;
    }

    // Optimised duplicate donor ID check using HashSet: O(n) time, O(n) space
    static boolean hasDuplicateDonorFast() {
        Set<String> seen = new HashSet<>();
        for (Donor d : donors) {
            if (!seen.add(d.id)) return true;                    // O(1) lookup/insert
        }
        return false;
    }

    // ---------------------------------------------------------
    // 3. CO2: RECURSION & RECURSIVE THINKING
    // ---------------------------------------------------------
    // Recursively count how many units of a blood group are in storage
    static int countUnitsRecursive(int index, String targetGroup) {
        if (index == units.size()) return 0;                     // Base case
        int match = units.get(index).group.equals(targetGroup) ? 1 : 0;
        return match + countUnitsRecursive(index + 1, targetGroup); // Recursive case
    }

    // Recursively check if a Donor ID is a palindrome (both-ends pattern)
    static boolean isPalindromeIdRecursive(String id, int left, int right) {
        if (left >= right) return true;                          // Base case
        if (id.charAt(left) != id.charAt(right)) return false;
        return isPalindromeIdRecursive(id, left + 1, right - 1); // Recursive case
    }

    // ---------------------------------------------------------
    // 4. CO3: ARRAYS, STRINGS & CORE PATTERNS
    // ---------------------------------------------------------
    // Two Pointers (Opposite Ends): Find if two sorted daily donation counts sum to target
    static boolean hasDonationPair(int[] sortedDonations, int target) {
        int l = 0, r = sortedDonations.length - 1;
        while (l < r) {
            int sum = sortedDonations[l] + sortedDonations[r];
            if (sum == target) return true;
            if (sum < target) l++;
            else r--;
        }
        return false;
    }

    // Fixed Sliding Window: Max units donated in any k consecutive days - O(n)
    static int maxDonationsInWindow(int[] dailyDonations, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) sum += dailyDonations[i];
        int best = sum;
        for (int i = k; i < dailyDonations.length; i++) {
            sum += dailyDonations[i] - dailyDonations[i - k];
            best = Math.max(best, sum);
        }
        return best;
    }

    // Prefix Sums: Build array once in O(n), answer any range sum query in O(1)
    static int[] buildPrefix(int[] dailyDonations) {
        int[] p = new int[dailyDonations.length + 1];
        for (int i = 0; i < dailyDonations.length; i++) {
            p[i + 1] = p[i] + dailyDonations[i];
        }
        return p;
    }

    static int rangeTotal(int[] prefix, int l, int r) {
        return prefix[r + 1] - prefix[l];
    }

    // ---------------------------------------------------------
    // 5. CO4: SEARCHING & BINARY SEARCH
    // ---------------------------------------------------------
    // Iterative Binary Search on sorted Donor IDs - O(log n) time, O(1) space
    static int binarySearchDonorId(int[] sortedIds, int targetId) {
        int low = 0, high = sortedIds.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;                    // Avoids integer overflow
            if (sortedIds[mid] == targetId) return mid;
            else if (targetId < sortedIds[mid]) high = mid - 1;
            else low = mid + 1;
        }
        return -1;
    }

    // First Occurrence of a blood-unit batch code (with duplicates) - O(log n)
    static int firstOccurrence(int[] sortedBatchCodes, int target) {
        int low = 0, high = sortedBatchCodes.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedBatchCodes[mid] == target) {
                ans = mid;
                high = mid - 1;                                  // Keep searching left
            } else if (sortedBatchCodes[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    // Last Occurrence of a blood-unit batch code (with duplicates) - O(log n)
    static int lastOccurrence(int[] sortedBatchCodes, int target) {
        int low = 0, high = sortedBatchCodes.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedBatchCodes[mid] == target) {
                ans = mid;
                low = mid + 1;                                   // Keep searching right
            } else if (sortedBatchCodes[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    // Binary Search on Answer: Minimum daily processing speed to test all blood batches in h hours
    static boolean canProcessBatches(int[] batches, int maxHours, int speed) {
        long hours = 0;
        for (int b : batches) {
            hours += (b + speed - 1) / speed;                    // Ceiling division
        }
        return hours <= maxHours;
    }

    static int minProcessingSpeed(int[] batches, int maxHours) {
        int low = 1, high = 0;
        for (int b : batches) high = Math.max(high, b);
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (canProcessBatches(batches, maxHours, mid)) {
                high = mid;                                      // Feasible: try smaller speed
            } else {
                low = mid + 1;                                   // Not feasible: need faster speed
            }
        }
        return low;
    }

    // ---------------------------------------------------------
    // MAIN: RUN DEMO
    // ---------------------------------------------------------
    public static void main(String[] args) {
        // Seed donors
        addDonor("D101", "Ravi", "O+");
        addDonor("D202", "Asha", "A+");
        addDonor("D101", "John", "O+");

        // Seed blood units & stock dictionary
        addBloodUnit("O+", LocalDate.of(2026, 12, 20));
        addBloodUnit("O+", LocalDate.of(2026, 12, 12));
        addBloodUnit("A-", LocalDate.of(2026, 12, 15));
        addBloodUnit("AB-", LocalDate.of(2026, 12, 28));

        // 1. Sort by expiry (FEFO)
        sortUnitsByExpiry();
        System.out.println("Units sorted by nearest expiry (FEFO): " + units);

        // 2. Search donors (Linear Search)
        System.out.println("O+ Donors found: " + searchDonorsByGroup("O+"));

        // 3. Emergency Queue processing
        requests.add(new EmergencyRequest("City Hospital", "O+"));
        requests.add(new EmergencyRequest("Apollo Care", "B+"));
        System.out.println("\nServing Request 1: " + serveNextRequest());
        System.out.println("Serving Request 2: " + serveNextRequest());

        // 4. Low-stock alerts
        checkLowStockAlerts();

        // 5. CO1 Demo: Duplicate check (Brute Force vs HashSet)
        System.out.println("\n[CO1] Duplicate ID (Brute O(n^2)): " + hasDuplicateDonorBrute());
        System.out.println("[CO1] Duplicate ID (HashSet O(n)): " + hasDuplicateDonorFast());

        // 6. CO2 Demo: Recursion
        System.out.println("\n[CO2] Recursive count of O+ units: " + countUnitsRecursive(0, "O+"));
        System.out.println("[CO2] Is Donor ID 'D101D' a palindrome? "
                + isPalindromeIdRecursive("D101D", 0, 4));

        // 7. CO3 Demo: Two Pointers, Sliding Window, Prefix Sums
        int[] dailyDonations = {4, 7, 10, 12, 15, 6};
        int[] sortedDonations = dailyDonations.clone();
        Arrays.sort(sortedDonations);

        System.out.println("\n[CO3] Pair of days summing to 19 (Two Pointers): "
                + hasDonationPair(sortedDonations, 19));
        System.out.println("[CO3] Max donations in 3 consecutive days (Sliding Window): "
                + maxDonationsInWindow(dailyDonations, 3));

        int[] prefix = buildPrefix(dailyDonations);
        System.out.println("[CO3] Total donations from day 1 to day 4 (Prefix Sum): "
                + rangeTotal(prefix, 1, 4));

        // 8. CO4 Demo: Binary Search, First/Last Occurrence, Binary Search on Answer
        int[] sortedDonorIds = {101, 105, 112, 120, 134, 150};
        System.out.println("\n[CO4] Binary Search for Donor ID 120 -> index: "
                + binarySearchDonorId(sortedDonorIds, 120));

        int[] sortedBatchCodes = {2, 4, 4, 4, 7, 9};
        System.out.println("[CO4] First occurrence of batch code 4 -> index: "
                + firstOccurrence(sortedBatchCodes, 4));
        System.out.println("[CO4] Last occurrence of batch code 4 -> index: "
                + lastOccurrence(sortedBatchCodes, 4));

        int[] bloodBatches = {3, 6, 7, 11};
        System.out.println("[CO4] Min lab processing speed to finish in 8 hrs (BS on Answer): "
                + minProcessingSpeed(bloodBatches, 8));
    }
}