import java.time.LocalDate;
import java.util.*;

public class BloodBankSystem {

    record Donor(String id, String name, String group) {}
    record BloodUnit(String group, LocalDate expiry) {}
    record Request(String hospital, String group) {}

    static List<Donor> donors = new ArrayList<>();
    static List<BloodUnit> units = new ArrayList<>();
    static Map<String, Integer> stock = new HashMap<>(); // [CO1] O(1) lookup
    static Queue<Request> requests = new LinkedList<>(); // FIFO Queue

    // --- CORE OPERATIONS ---
    static void addUnit(String group, LocalDate exp) {
        units.add(new BloodUnit(group, exp));
        stock.put(group, stock.getOrDefault(group, 0) + 1);
    }

    static String serveNext() {
        if (requests.isEmpty()) return "No pending requests";
        Request r = requests.poll();
        int count = stock.getOrDefault(r.group, 0);
        if (count == 0) return "Out of stock: " + r.group;
        stock.put(r.group, count - 1);
        return "Issued " + r.group + " to " + r.hospital;
    }

    // --- CO1: HashSet O(n) Duplicate Check (Time-Space Trade-off) ---
    static boolean hasDuplicateDonor() {
        Set<String> seen = new HashSet<>();
        for (Donor d : donors) if (!seen.add(d.id)) return true;
        return false;
    }

    // --- CO2: Recursion (Count Blood Units) ---
    static int countUnits(int i, String group) {
        if (i == units.size()) return 0; // Base case
        return (units.get(i).group.equals(group) ? 1 : 0) + countUnits(i + 1, group);
    }

    // --- CO3: Array Patterns (Sliding Window & Prefix Sum) ---
    static int maxIn3Days(int[] days, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) sum += days[i];
        int best = sum;
        for (int i = k; i < days.length; i++)
            best = Math.max(best, sum += days[i] - days[i - k]);
        return best;
    }

    static int rangeSum(int[] days, int l, int r) {
        int[] p = new int[days.length + 1];
        for (int i = 0; i < days.length; i++) p[i + 1] = p[i] + days[i];
        return p[r + 1] - p[l];
    }

    // --- CO4: Iterative Binary Search O(log n) ---
    static int binarySearchId(int[] ids, int target) {
        int lo = 0, hi = ids.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (ids[mid] == target) return mid;
            if (target < ids[mid]) hi = mid - 1;
            else lo = mid + 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        donors.add(new Donor("D101", "Ravi", "O+"));
        donors.add(new Donor("D202", "Asha", "A+"));
        donors.add(new Donor("D101", "John", "O+"));

        addUnit("O+", LocalDate.of(2026, 12, 20));
        addUnit("O+", LocalDate.of(2026, 12, 12));
        addUnit("A-", LocalDate.of(2026, 12, 15));

        units.sort(Comparator.comparing(BloodUnit::expiry)); // FEFO Sort
        System.out.println("Units (FEFO): " + units);

        requests.add(new Request("City Hospital", "O+"));
        System.out.println("Serve: " + serveNext());

        System.out.println("[CO1] Duplicate ID? " + hasDuplicateDonor());
        System.out.println("[CO2] O+ unit count: " + countUnits(0, "O+"));

        int[] days = {4, 7, 10, 12, 15, 6};
        System.out.println("[CO3] Max in 3 days: " + maxIn3Days(days, 3));
        System.out.println("[CO3] Total days 1..4: " + rangeSum(days, 1, 4));

        int[] sortedIds = {101, 105, 112, 120, 134};
        System.out.println("[CO4] ID 120 at index: " + binarySearchId(sortedIds, 120));
    }
}
