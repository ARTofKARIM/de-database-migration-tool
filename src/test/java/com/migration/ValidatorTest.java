package com.migration;

import com.migration.core.Migration;
import com.migration.core.MigrationStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class ValidatorTest {
    @Test
    public void testMigrationStatusFlow() {
        Migration m = new Migration("test_table");
        assertEquals(MigrationStatus.PENDING, m.getStatus());
        m.start();
        assertEquals(MigrationStatus.RUNNING, m.getStatus());
        m.setTotalRows(100);
        m.incrementRows(50);
        assertEquals(50.0, m.getProgress(), 0.1);
        m.complete();
        assertEquals(MigrationStatus.COMPLETED, m.getStatus());
    }

    @Test
    public void testMigrationFailure() {
        Migration m = new Migration("test");
        m.start();
        m.fail("Connection lost");
        assertEquals(MigrationStatus.FAILED, m.getStatus());
    }
}
