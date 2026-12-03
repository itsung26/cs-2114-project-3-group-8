import java.io.Serializable;
import java.util.Arrays;

import javax.naming.OperationNotSupportedException;

/**
 * The restaurant model: a named collection of tables and a waitlist of
 * {@link Party} parties. Tables are numbered starting at 1 and may use
 * {@link Table#DEFAULT_CAPACITY} or a caller-specified capacity. Intended to
 * become fully serializable for save/load and swappable at runtime.
 */
public class Restaurant implements Serializable {
    private final String Name;
    private final WaitlistQueue<Party> waitlistQueue;
    private final Table[] tables;

    /**
     * Creates a restaurant with the given name, an empty waitlist, and
     * {@code tableCount} vacant tables at {@link Table#DEFAULT_CAPACITY},
     * numbered starting at 1.
     *
     * @param name the restaurant name, or {@code null} to use an empty string
     * @param tableCount the number of tables to create; must be greater than 0
     * @throws IllegalArgumentException if {@code tableCount} is not greater than 0
     */
    public Restaurant(String name, int tableCount) {
        this(name, tableCount, Table.DEFAULT_CAPACITY);
    }

    /**
     * Creates a restaurant with the given name, an empty waitlist, and
     * {@code tableCount} vacant tables each seating {@code tableCapacity}
     * guests, numbered starting at 1.
     *
     * @param name the restaurant name, or {@code null} to use an empty string
     * @param tableCount the number of tables to create; must be greater than 0
     * @param tableCapacity seats per table; must be greater than 0
     * @throws IllegalArgumentException if {@code tableCount} or
     *         {@code tableCapacity} is not greater than 0
     */
    public Restaurant(String name, int tableCount, int tableCapacity) {
        if (tableCount <= 0) {
            throw new IllegalArgumentException("Table count must be greater than 0.");
        }
        if (tableCapacity <= 0) {
            throw new IllegalArgumentException("Table capacity must be greater than 0.");
        }

        // Allocate the list and queue.
        waitlistQueue = new WaitlistQueue<Party>();
        tables = new Table[tableCount];

        // Set name to "" if name is null. Otherwise use name.
        this.Name = name == null ? "" : name;

        // Populate tables array.
        // Table numbers start at 1.
        for (int i = 0; i < tables.length; i++) {
            tables[i] = new Table(i + 1, tableCapacity);
        }
    }

    /**
     * Clears the seated party from the table with the given number, leaving
     * the table vacant. Table numbers start at 1.
     *
     * @param tableNumber the 1-based table number to clear
     * @throws IndexOutOfBoundsException if {@code tableNumber} is less than 1
     *         or greater than the number of tables
     */
    public void clearTable(int tableNumber) {
        if (tableNumber < 1 || tableNumber > tables.length) {
            throw new IndexOutOfBoundsException(tableNumber);
        }

        tables[tableNumber - 1].setSeatedParty(null);
    }

    /**
     * Clears the seated party from every table, leaving all tables vacant.
     * The waitlist is unchanged.
     */
    public void clearAllTables() {
        for (Table table : tables) {
            table.setSeatedParty(null);
        }
    }

    /**
     * Removes every party from the waitlist, leaving it empty.
     * Seated parties at tables are unchanged.
     */
    public void ClearWaitlist() {
        waitlistQueue.clear();
    }

    /**
     * Returns a shallow copy of the tables array owned by this restaurant.
     * Mutating the returned array does not change which tables this restaurant
     * holds; mutating the {@link Table} elements themselves does.
     *
     * @return a new array containing the same table references, in table-number order
     */
    public Table[] getTablesSnapshot() {
        Table[] copiedTables = new Table[tables.length];

        for (int i = 0; i < tables.length; i++) {
            copiedTables[i] = tables[i];
        }

        return copiedTables;
    }

    /**
     * Returns the name of this restaurant.
     *
     * @return the restaurant name; never {@code null} (empty string if none was given)
     */
    public String getName() {
        return Name;
    }

    /**
     * Returns the maximum number of guests this restaurant can seat,
     * which is the sum of every table's capacity.
     *
     * @return the total seating capacity across all tables
     */
    public int getGuestCapacity() {
        int total = 0;
        for (Table table : tables) {
            total += table.getCapacity();
        }
        return total;
    }

    /**
     * Returns the total number of guests currently seated in this restaurant.
     *
     * @return the sum of seated guest counts across all tables
     */
    public int getGuestCount() {
        int total = 0;
        for (Table table : tables) {
            total += table.getSeatedGuestCount();
        }
        return total;
    }

    /**
     * Adds a party to the end of the waitlist.
     *
     * @param party the party to enqueue; must not be {@code null}
     * @throws IllegalArgumentException if {@code party} is {@code null}
     */
    public void addPartyToWaitlist(Party party) {
        if (party == null) {
            throw new IllegalArgumentException();
        }
        waitlistQueue.enqueue(party);
    }

    /**
     * Seats the next party from the front of the waitlist at the best-fit
     * vacant table. Prefers an exact capacity match; otherwise uses the
     * smallest vacant table whose capacity still exceeds the party size.
     * The waitlist is unchanged if seating fails.
     *
     * @throws OperationNotSupportedException if the waitlist is empty, or if no
     *                                        vacant table can fit the next party
     */
    public void seatNextParty() throws OperationNotSupportedException {
        if (waitlistQueue.size() < 1) {
            throw new OperationNotSupportedException("Cannot seat next party: waitlist is empty.");
        }

        // Only modifies the queue when neccessary.
        Party peeked = waitlistQueue.getFront();
        boolean seated = false;

        // First iteration: check for perfectly matching table size to party size.
        for (Table table : tables) {
            if (!table.isOccupied() && table.getCapacity() == peeked.getSize()) {
                table.setSeatedParty(waitlistQueue.dequeue());
                seated = true;
                break;
            }
        }

        // Second iteration: check for table with smallest capacity that can still fit
        // the party.
        if (!seated) {
            Table[] sortedCopy = sortByTableCapacity(tables);
            for (Table table : sortedCopy) {
                if (!table.isOccupied() && table.getCapacity() > peeked.getSize()) {
                    table.setSeatedParty(waitlistQueue.dequeue());
                    seated = true;
                    break;
                }
            }
        }

        if (!seated) {
            throw new OperationNotSupportedException("Cannot seat next party: no available table can fit the party.");
        }
    }

    /**
     * Returns a snapshot of the parties currently on the waitlist, in
     * front-to-rear order. The returned array is a copy; mutating it does
     * not affect the waitlist.
     *
     * @return a new array of parties on the waitlist; empty if none are waiting
     */
    public Party[] getWaitlistSnapshot() {
        Object[] waitlist = waitlistQueue.toArray();
        Party[] snapshot = new Party[waitlist.length];
        for (int i = 0; i < waitlist.length; i++) {
            snapshot[i] = (Party) waitlist[i];
        }
        return snapshot;
    }

    /**
     * Returns an estimate of wait time in minutes for the next party at the
     * front of the waitlist. If the waitlist is empty, returns {@code -1}.
     * If any vacant table can fit that party, the wait is {@code 0}. Otherwise
     * the wait is the shortest estimated remaining dining time among occupied
     * tables that can fit the party, using {@link #getDiningTimeEstimate(int)}
     * for the seated party's size. If no table can fit the party at all,
     * returns the dining-time estimate for the waiting party's size.
     *
     * @return the estimated wait time in minutes, or {@code -1} if the
     *         waitlist is empty
     */
    public int getWaitTimeEstimate() {
        if (waitlistQueue.isEmpty()) {
            return -1;
        }

        int partySize = waitlistQueue.getFront().getSize();

        for (Table table : tables) {
            if (!table.isOccupied() && table.getCapacity() >= partySize) {
                return 0;
            }
        }

        int minWait = Integer.MAX_VALUE;
        boolean foundFittingTable = false;
        for (Table table : tables) {
            if (table.isOccupied() && table.getCapacity() >= partySize) {
                int diningTime = getDiningTimeEstimate(table.getSeatedParty().getSize());
                if (diningTime < minWait) {
                    minWait = diningTime;
                }
                foundFittingTable = true;
            }
        }

        if (!foundFittingTable) {
            return getDiningTimeEstimate(partySize);
        }
        return minWait;
    }

    /**
     * Returns the estimated dining time in minutes for a party of the given size.
     * Sizes below 1 use the lowest estimate; sizes above 8 use the highest
     * estimate.
     *
     * @param partySize the number of people in the party
     * @return the estimated dining time in minutes
     */
    private static int getDiningTimeEstimate(int partySize) {
        switch (partySize) {
            case 1:
                return 35;
            case 2:
                return 45;
            case 3:
                return 55;
            case 4:
                return 60;
            case 5:
                return 75;
            case 6:
                return 90;
            case 7:
                return 93;
            case 8:
                return 95;
            default:
                if (partySize < 1) {
                    return 35;
                }
                return 95;
        }
    }

    /**
     * Selection sort that returns a new array of the given tables sorted by
     * capacity from least to greatest. The original array is left unchanged.
     *
     * @param tables the tables to sort; must not be {@code null}
     * @return a new array containing the same tables ordered by ascending capacity
     */
    private static Table[] sortByTableCapacity(Table[] tables) {
        Table[] sorted = Arrays.copyOf(tables, tables.length);
        for (int i = 0; i < sorted.length - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < sorted.length; j++) {
                if (sorted[j].getCapacity() < sorted[minIndex].getCapacity()) {
                    minIndex = j;
                }
            }
            Table temp = sorted[i];
            sorted[i] = sorted[minIndex];
            sorted[minIndex] = temp;
        }
        return sorted;
    }

    /**
     * Returns whether this restaurant is equal to the given object.
     * Two restaurants are equal when they have the same name, the same
     * tables in the same order (including seated parties), and the same
     * waitlist parties in front-to-rear order.
     *
     * @param obj the object to compare with this restaurant
     * @return {@code true} if {@code obj} is a {@code Restaurant} with the same
     *         name, tables, and waitlist; {@code false} otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Restaurant other = (Restaurant) obj;
        if (!Name.equals(other.Name)) {
            return false;
        }
        if (!Arrays.equals(tables, other.tables)) {
            return false;
        }
        return Arrays.equals(getWaitlistSnapshot(), other.getWaitlistSnapshot());
    }

}
