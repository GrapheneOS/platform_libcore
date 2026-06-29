/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tests.java.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.platform.test.annotations.LargeTest;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import tests.support.DatabaseCreator;
import tests.support.Support_SQL;
import tests.support.ThreadPool;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@LargeTest
@RunWith(JUnit4.class)
public class StressTest {

    private static Connection conn;

    private static Statement statement;

    @Before
    public void setUp() throws Exception {
        Support_SQL.loadDriver();
        conn = Support_SQL.getConnection();
        statement = conn.createStatement();
        createTestTables();
    }

    @After
    public void tearDown() throws Exception {
        try {
            dropTestTables();
        } finally {
            try {
                statement.close();
            } finally {
                conn.close();
            }
        }
    }

    private void createTestTables() {
        try {
            dropTestTables();
            statement.execute(DatabaseCreator.CREATE_TABLE2);
        } catch (SQLException sql) {
            fail("Unexpected SQLException " + sql.toString());
        }
        return;
    }

    private void dropTestTables() throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet userTab = meta.getTables(null, null, null, null);
        try {
            while (userTab.next()) {
                String tableName = userTab.getString("TABLE_NAME");
                if (tableName.equals(DatabaseCreator.TEST_TABLE2)) {
                    statement.execute(DatabaseCreator.DROP_TABLE2);
                }
            }
        } finally {
            userTab.close();
        }
    }

    /**
     * StressTest#testManyConnectionsUsingOneThread(). Create many
     *        connections to the DataBase using one thread.
     */
    @Test
    public void testManyConnectionsUsingOneThread() {
        Collection<Connection> connections = new ConcurrentLinkedQueue<>();
        try {
            int maxConnections = getConnectionNum();
            openConnections(maxConnections, connections);
            assertEquals("Incorrect number of created connections",
                    maxConnections, connections.size());
        } catch (Exception e) {
            fail("Unexpected Exception " + e.toString());
        } finally {
            closeConnections(connections);
        }
    }

    /**
     * StressTest#testManyConnectionsUsingManyThreads(). Create many
     *        connections to the DataBase using some threads.
     */
    @Test
    public void testManyConnectionsUsingManyThreads() {
        int numTasks = getConnectionNum();
        Collection<Connection> connections = new ConcurrentLinkedQueue<>();
        Collection<Throwable> failures = new ConcurrentLinkedQueue<>();
        ThreadPool threadPool = new ThreadPool(numTasks);

        try {
            // run example tasks
            for (int i = 0; i < numTasks; i++) {
                threadPool.runTask(createTask(connections, failures));
            }
            // close the pool and wait for all tasks to finish.
            threadPool.join();

            // Assert no failures in threads
            assertTrue("Unexpected failures in threads: " + failures, failures.isEmpty());

            assertEquals("Unable to create a connection", numTasks, connections.size());
            if (numTasks != Support_SQL.sqlMaxConnections) {
                try {
                    // try to create connection n + 1
                    Connection c = Support_SQL.getConnection();
                    c.close();
                    fail("It is possible to create more than " + numTasks
                            + "connections");
                } catch (SQLException sql) {
                    // expected
                }
            }
        } finally {
            closeConnections(connections);
        }
    }

    /**
     * StressTest#testInsertOfManyRowsUsingOneThread(). Insert a lot of
     *        records to the Database using a maximum number of connections.
     */
    @Test
    public void testInsertOfManyRowsUsingOneThread() {
        Logger.global
                .info("java.sql stress test: single thread and many operations.");
        int maxConnections = getConnectionNum();
        Logger.global.info("Opening " + maxConnections + " to database "
                + Support_SQL.getFilename());
        Collection<Connection> connections = new ConcurrentLinkedQueue<>();

        try {
            openConnections(maxConnections, connections);
            int tasksPerConnection = Support_SQL.sqlMaxTasks / maxConnections;
            Logger.global.info("TasksPerConnection =  " + Support_SQL.sqlMaxTasks
                    + " by (maxConnections) " + maxConnections + " = "
                    + tasksPerConnection);
            int pk = 1;
            int i = 0;
            for (Connection c : connections) {
                Logger.global.info(" creating " + tasksPerConnection
                        + "tasks for Connection " + i++);
                for (int j = 0; j < tasksPerConnection; ++j) {
                    insertNewRecord(c, pk++, true);
                }
            }
            try {
                ResultSet rs = statement
                        .executeQuery("SELECT COUNT(*) as counter FROM "
                                + DatabaseCreator.TEST_TABLE2);
                assertTrue("RecordSet is empty", rs.next());
                assertEquals("Incorrect number of records", (long) tasksPerConnection
                        * maxConnections, rs.getInt("counter"));
                rs.close();
            } catch (SQLException sql) {
                fail("Unexpected SQLException " + sql.toString());
            }
        } finally {
            closeConnections(connections);
        }
    }

    /**
     * @tests
     * TODO(b/169673091): Investigate why it could occasionally take 10min rather than 10s to
     * finish.
     */
    @Test
    public void testInsertOfManyRowsUsingManyThreads() {
        Logger.global.info("java.sql stress test: multiple threads and many operations.");

        int numConnections = getConnectionNum();
        int tasksPerConnection = Support_SQL.sqlMaxTasks / numConnections;

        Logger.global.info("Opening "+numConnections+" to database "+Support_SQL.getFilename());

        ThreadPool threadPool = new ThreadPool(numConnections);
        AtomicInteger successfulInserts = new AtomicInteger(0);
        Collection<Connection> connections = new ConcurrentLinkedQueue<>();
        Collection<Throwable> failures = new ConcurrentLinkedQueue<>();

        // Latches to synchronize connection and start phases
        CountDownLatch connectionLatch = new CountDownLatch(numConnections);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {
            for (int i = 0; i < numConnections; ++i) {
                Logger.global.info(" creating "+tasksPerConnection+ " tasks for Connection "+i);
                threadPool.runTask(insertTask(numConnections, i, successfulInserts, connectionLatch, startLatch, connections, failures));
            }

            try {
                // Wait for all threads to finish their connection attempt
                connectionLatch.await();
            } catch (InterruptedException e) {
                fail("Unexpected InterruptedException: " + e.getMessage());
            }

            // Assert no failures during connection phase
            assertTrue("Unexpected failures during connection: " + failures, failures.isEmpty());

            // Assert that all connections were successfully created before starting writes
            assertEquals("Unable to create a connection", numConnections, connections.size());

            // Signal all threads to start inserting
            startLatch.countDown();

            // close the pool and wait for all tasks to finish.
            threadPool.join();
            Logger.global.info("All threads joined");

            // Assert no failures during insertion phase
            assertTrue("Unexpected failures during insertion: " + failures, failures.isEmpty());

            try {
                ResultSet rs = statement
                        .executeQuery("SELECT COUNT(*) as counter FROM "
                                + DatabaseCreator.TEST_TABLE2);
                assertTrue("RecordSet is empty", rs.next());
                Logger.global.info("Counting statement returned");

                int expectedMinInserts = (tasksPerConnection * numConnections) / 2;
                int actualInserts = rs.getInt("counter");
                assertEquals("Incorrect number of records", successfulInserts.get(), actualInserts);
                assertTrue("Too many insertions failed", actualInserts >= expectedMinInserts);
                rs.close();
                Logger.global.info("ResultSet closed");
            } catch (SQLException sql) {
                fail("Unexpected SQLException " + sql.toString());
            }
        } finally {
            closeConnections(connections);
        }
    }

    private int getConnectionNum() {
        int num = Support_SQL.sqlMaxConnections;
        try {
            int mc = conn.getMetaData().getMaxConnections();
            if (mc != 0) {
                if (num != mc) {
                    System.err.println("Will be used no more than " + mc
                            + " connections to the DataBase");
                }
                num = mc;
            }
        } catch (SQLException sql) {
            fail("Unexpected SQLException " + sql.toString());
        }
        return num;
    }

    private void openConnections(int maxConnections, Collection<Connection> connections) {
        int i = 0;
        try {
            for (; i < maxConnections; ++i) {
                Connection c = Support_SQL.getConnection();
                if (c == null) {
                    assertEquals("Unable to create a connection",
                            maxConnections, i);
                }
                connections.add(c);
            }
        } catch (SQLException sql) {
            assertEquals("Unable to create a connection", maxConnections, i);
        }
    }

    private void closeConnections(Collection<Connection> connections) {
        int failed = 0;
        for (Connection c : connections) {
            try {
                c.close();
            } catch (SQLException sql) {
                Logger.global.warning("Failed to close connection: " + sql.getMessage());
                failed++;
            }
        }
        assertEquals("Some connections failed to close", 0, failed);
    }

    private Runnable createTask(final Collection<Connection> connections,
                                final Collection<Throwable> failures) {
        return new Runnable() {
            public void run() {
                try {
                    Connection c = Support_SQL.getConnection();
                    if (c == null) {
                        return;
                    }
                    connections.add(c);
                } catch (SQLException sql) {
                    Logger.global.log(Level.WARNING, "createTask failed to get connection", sql);
                    failures.add(sql);
                }
            }
        };
    }

    private Runnable insertTask(final int numConnections, final int taskID,
                                final AtomicInteger counter,
                                final CountDownLatch connectionLatch,
                                final CountDownLatch startLatch,
                                final Collection<Connection> connections,
                                final Collection<Throwable> failures) {
        return new Runnable() {
            public void run() {
                Connection c = null;
                try {
                    c = Support_SQL.getConnection();
                    if (c == null) {
                        return;
                    }
                    connections.add(c);
                } catch (SQLException sql) {
                    Logger.global.log(Level.WARNING, "insertTask failed to get connection", sql);
                    failures.add(sql);
                } finally {
                    connectionLatch.countDown();
                }

                if (c == null) {
                    return;
                }

                try {
                    // Wait for the signal to start inserting
                    startLatch.await();

                    int tasksPerConnection = Support_SQL.sqlMaxTasks
                            / numConnections;
                    for (int i = 0; i < tasksPerConnection; ++i) {
                        boolean success = insertNewRecord(c, (i + 1) + tasksPerConnection
                                * taskID, false);
                        if (success) {
                            counter.incrementAndGet();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };
    }

    private boolean insertNewRecord(Connection c, int pk, boolean failOnException) {
        String query = "INSERT INTO " + DatabaseCreator.TEST_TABLE2
                + "(finteger, ftext, fcharacter, fdecimal, fnumeric,"
                + " fsmallint, ffloat, freal, fdouble, fdate, ftime)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = c.prepareStatement(query);
            ps.setInt(1, pk);
            ps.setString(2, "text");
            ps.setString(3, "chr");
            ps.setFloat(4, 0.1f);
            ps.setFloat(5, 0.2f);
            ps.setShort(6, (short) 3);
            ps.setFloat(7, 0.4f);
            ps.setDouble(8, 0.5);
            ps.setDouble(9, 0.6);
            ps.setDate(10, new java.sql.Date(System.currentTimeMillis()));
            ps.setTime(11, new java.sql.Time(System.currentTimeMillis()));
            ps.execute();
            ps.close();
            return true;
        } catch (SQLException sql) {
            if (failOnException) {
                fail("Unexpected SQLException " + sql.toString());
            }
            return false;
        }
    }
}
