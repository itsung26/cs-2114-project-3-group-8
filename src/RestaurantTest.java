import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.naming.OperationNotSupportedException;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Restaurant}.
 */
public class RestaurantTest {
    /**
     * Verifies that {@link Restaurant#addPartyToWaitlist(Party)} enqueues a party
     * at the end of the waitlist, and that a {@code null} party throws
     * {@link IllegalArgumentException}.
     */
    @Test
    void testAddPartyToWaitlist() {
        Restaurant restaurant = new Restaurant("Test", 12);
        Party first = new Party("Smith", 4);
        Party second = new Party("Jones", 2);

        restaurant.addPartyToWaitlist(first);
        restaurant.addPartyToWaitlist(second);

        Party[] snapshot = restaurant.getWaitlistSnapshot();
        assertEquals(2, snapshot.length);
        assertEquals(first, snapshot[0]);
        assertEquals(second, snapshot[1]);

        assertThrows(IllegalArgumentException.class, () -> restaurant.addPartyToWaitlist(null));
    }

    /**
     * Verifies that {@link Restaurant#clearTable(int)} vacates the given 1-based
     * table without affecting other tables or the waitlist, and throws
     * {@link IndexOutOfBoundsException} for invalid table numbers.
     */
    @Test
    void testClearTable() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        Party first = new Party("Smith", 4);
        Party second = new Party("Jones", 2);
        Party waiting = new Party("Lee", 3);
        restaurant.addPartyToWaitlist(first);
        restaurant.addPartyToWaitlist(second);
        restaurant.addPartyToWaitlist(waiting);
        restaurant.seatNextParty();
        restaurant.seatNextParty();

        restaurant.clearTable(1);

        assertFalse(restaurant.getTablesSnapshot()[0].isOccupied());
        assertTrue(restaurant.getTablesSnapshot()[1].isOccupied());
        assertEquals(second, restaurant.getTablesSnapshot()[1].getSeatedParty());
        assertEquals(2, restaurant.getGuestCount());
        assertEquals(1, restaurant.getWaitlistSnapshot().length);
        assertEquals(waiting, restaurant.getWaitlistSnapshot()[0]);

        assertThrows(IndexOutOfBoundsException.class, () -> restaurant.clearTable(0));
        assertThrows(IndexOutOfBoundsException.class, () -> restaurant.clearTable(3));
    }

    /**
     * Verifies that {@link Restaurant#clearAllTables()} vacates every table and
     * leaves the waitlist unchanged.
     */
    @Test
    void testClearAllTables() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        Party waiting = new Party("Lee", 3);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));
        restaurant.addPartyToWaitlist(new Party("Jones", 2));
        restaurant.addPartyToWaitlist(waiting);
        restaurant.seatNextParty();
        restaurant.seatNextParty();

        restaurant.clearAllTables();

        for (Table table : restaurant.getTablesSnapshot()) {
            assertFalse(table.isOccupied());
        }
        assertEquals(0, restaurant.getGuestCount());
        assertEquals(1, restaurant.getWaitlistSnapshot().length);
        assertEquals(waiting, restaurant.getWaitlistSnapshot()[0]);
    }

    /**
     * Verifies that {@link Restaurant#ClearWaitlist()} empties the waitlist and
     * leaves seated parties at tables unchanged.
     */
    @Test
    void testClearWaitlist() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        Party first = new Party("Smith", 4);
        Party second = new Party("Jones", 2);
        restaurant.addPartyToWaitlist(first);
        restaurant.addPartyToWaitlist(second);
        restaurant.addPartyToWaitlist(new Party("Lee", 3));
        restaurant.seatNextParty();
        restaurant.seatNextParty();

        restaurant.ClearWaitlist();

        assertEquals(0, restaurant.getWaitlistSnapshot().length);
        assertTrue(restaurant.getTablesSnapshot()[0].isOccupied());
        assertTrue(restaurant.getTablesSnapshot()[1].isOccupied());
        assertEquals(first, restaurant.getTablesSnapshot()[0].getSeatedParty());
        assertEquals(second, restaurant.getTablesSnapshot()[1].getSeatedParty());
        assertEquals(6, restaurant.getGuestCount());
    }

    /**
     * Verifies that {@link Restaurant#getTablesSnapshot()} returns the requested number of
     * vacant tables numbered starting at 1, each with
     * {@link Table#DEFAULT_CAPACITY}, and that mutating the returned array does
     * not change which tables the restaurant holds.
     */
    @Test
    void testGetTablesSnapshot() {
        Restaurant restaurant = new Restaurant("Test", 12);
        Table[] tables = restaurant.getTablesSnapshot();

        assertEquals(12, tables.length);
        for (int i = 0; i < tables.length; i++) {
            assertEquals(i + 1, tables[i].getTableNumber());
            assertEquals(Table.DEFAULT_CAPACITY, tables[i].getCapacity());
            assertFalse(tables[i].isOccupied());
        }

        Table originalFirst = tables[0];
        tables[0] = new Table(99, 1);
        Table[] unchanged = restaurant.getTablesSnapshot();
        assertEquals(originalFirst, unchanged[0]);
        assertEquals(1, unchanged[0].getTableNumber());
    }

    /**
     * Verifies that {@link Restaurant#getGuestCapacity()} returns the sum of
     * every table's capacity.
     */
    @Test
    void testGetGuestCapacity() {
        Restaurant restaurant = new Restaurant("Test", 12);

        assertEquals(12 * Table.DEFAULT_CAPACITY, restaurant.getGuestCapacity());
    }

    /**
     * Verifies that {@link Restaurant#getGuestCount()} returns {@code 0} when
     * no tables are occupied, and the sum of seated party sizes otherwise.
     */
    @Test
    void testGetGuestCount() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        assertEquals(0, restaurant.getGuestCount());

        restaurant.addPartyToWaitlist(new Party("Smith", 4));
        restaurant.addPartyToWaitlist(new Party("Jones", 2));
        restaurant.seatNextParty();
        assertEquals(4, restaurant.getGuestCount());

        restaurant.seatNextParty();
        assertEquals(6, restaurant.getGuestCount());
    }

    /**
     * Verifies that {@link Restaurant#getWaitTimeEstimate()} returns
     * {@code -1} when the waitlist is empty, {@code 0} when a vacant table can
     * fit the next party, the seated party's dining-time estimate when only
     * occupied tables can fit, and the dining-time estimate for the waiting
     * party's size when no table can fit.
     */
    @Test
    void testGetWaitTimeEstimate() {
        Restaurant restaurant = new Restaurant("Test", 12);

        assertEquals(-1, restaurant.getWaitTimeEstimate());

        restaurant.addPartyToWaitlist(new Party("Waiting", 4));
        assertEquals(0, restaurant.getWaitTimeEstimate());

        for (Table table : restaurant.getTablesSnapshot()) {
            table.setSeatedParty(new Party("Seated", 4));
        }
        assertEquals(60, restaurant.getWaitTimeEstimate());

        restaurant.ClearWaitlist();
        restaurant.addPartyToWaitlist(new Party("TooLarge", 10));
        assertEquals(95, restaurant.getWaitTimeEstimate());
    }

    /**
     * Verifies that {@link Restaurant#getWaitlistSnapshot()} returns parties in
     * front-to-rear order, and that mutating the returned array does not change
     * the waitlist.
     */
    @Test
    void testGetWaitlistSnapshot() {
        Restaurant restaurant = new Restaurant("Test", 12);
        assertEquals(0, restaurant.getWaitlistSnapshot().length);

        Party first = new Party("Smith", 4);
        Party second = new Party("Jones", 2);
        restaurant.addPartyToWaitlist(first);
        restaurant.addPartyToWaitlist(second);

        Party[] snapshot = restaurant.getWaitlistSnapshot();
        assertEquals(2, snapshot.length);
        assertEquals(first, snapshot[0]);
        assertEquals(second, snapshot[1]);

        snapshot[0] = new Party("Changed", 1);
        Party[] unchanged = restaurant.getWaitlistSnapshot();
        assertEquals(first, unchanged[0]);
        assertEquals(second, unchanged[1]);
    }

    /**
     * Verifies that {@link Restaurant#seatNextParty()} seats the front waitlist
     * party at an exact-capacity match when possible, otherwise at the smallest
     * larger vacant table, removes them from the waitlist, and throws
     * {@link OperationNotSupportedException} when the waitlist is empty or no
     * table can fit the party.
     */
    @Test
    void testSeatNextParty() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        Party exactFit = new Party("Smith", Table.DEFAULT_CAPACITY);
        Party smaller = new Party("Jones", 4);
        restaurant.addPartyToWaitlist(exactFit);
        restaurant.addPartyToWaitlist(smaller);

        restaurant.seatNextParty();
        assertEquals(1, restaurant.getWaitlistSnapshot().length);
        assertTrue(restaurant.getTablesSnapshot()[0].isOccupied());
        assertEquals(exactFit, restaurant.getTablesSnapshot()[0].getSeatedParty());
        assertFalse(restaurant.getTablesSnapshot()[1].isOccupied());

        restaurant.seatNextParty();
        assertEquals(0, restaurant.getWaitlistSnapshot().length);
        assertTrue(restaurant.getTablesSnapshot()[1].isOccupied());
        assertEquals(smaller, restaurant.getTablesSnapshot()[1].getSeatedParty());

        assertThrows(OperationNotSupportedException.class, () -> restaurant.seatNextParty());

        restaurant.addPartyToWaitlist(new Party("Huge", 10));
        assertThrows(OperationNotSupportedException.class, () -> restaurant.seatNextParty());
        assertEquals(1, restaurant.getWaitlistSnapshot().length);
    }

    /**
     * Verifies that restaurants with the same name, tables, and waitlist are
     * equal, including equality with the same instance and two empty
     * restaurants created the same way.
     */
    @Test
    void testEquals() {
        Restaurant restaurant = new Restaurant("Test", 2);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));

        Restaurant same = new Restaurant("Test", 2);
        same.addPartyToWaitlist(new Party("Smith", 4));

        Restaurant empty = new Restaurant("Empty", 3);
        Restaurant alsoEmpty = new Restaurant("Empty", 3);

        assertTrue(restaurant.equals(restaurant));
        assertTrue(restaurant.equals(same));
        assertTrue(empty.equals(alsoEmpty));
    }

    /**
     * Verifies that restaurants that differ in name, table count, seated
     * party, or waitlist are not equal, and that a restaurant is not equal
     * to {@code null} or a non-{@link Restaurant} object.
     */
    @Test
    void testDoesNotEquals() throws OperationNotSupportedException {
        Restaurant restaurant = new Restaurant("Test", 2);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));
        restaurant.addPartyToWaitlist(new Party("Jones", 2));
        restaurant.seatNextParty();

        Restaurant differentName = new Restaurant("Other", 2);
        differentName.addPartyToWaitlist(new Party("Smith", 4));
        differentName.addPartyToWaitlist(new Party("Jones", 2));
        differentName.seatNextParty();

        Restaurant differentTableCount = new Restaurant("Test", 3);
        differentTableCount.addPartyToWaitlist(new Party("Smith", 4));
        differentTableCount.addPartyToWaitlist(new Party("Jones", 2));
        differentTableCount.seatNextParty();

        Restaurant differentWaitlist = new Restaurant("Test", 2);
        differentWaitlist.addPartyToWaitlist(new Party("Smith", 4));
        differentWaitlist.addPartyToWaitlist(new Party("Lee", 2));
        differentWaitlist.seatNextParty();

        Restaurant vacant = new Restaurant("Test", 2);
        vacant.addPartyToWaitlist(new Party("Smith", 4));
        vacant.addPartyToWaitlist(new Party("Jones", 2));

        assertFalse(restaurant.equals(differentName));
        assertFalse(restaurant.equals(differentTableCount));
        assertFalse(restaurant.equals(differentWaitlist));
        assertFalse(restaurant.equals(vacant));
        assertFalse(vacant.equals(restaurant));
        assertFalse(restaurant.equals(null));
        assertFalse(restaurant.equals("Test"));
    }
}
