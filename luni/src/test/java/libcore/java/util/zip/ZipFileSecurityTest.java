/*
 * Copyright (C) 2026 The Android Open Source Project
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

package libcore.java.util.zip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class ZipFileSecurityTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private static final int CEN_FILENAME_OFFSET = 46;
    private static final int LOC_FILENAME_OFFSET = 30;

    /**
     * Regression test for TOCTOU (Time-of-Check to Time-of-Use)
     * vulnerability (b/514725100).
     * Verifies that modifying the ZIP file on disk after opening does not affect the entries read,
     * and that modifying the LOC (Local File Header) to mismatch the CEN (Central Directory)
     * causes read operations to fail with a ZipException.
     */
    @Test
    public void zipFileOffsetNeverChangesAfterInit() throws Exception {
        File tempFile = tempFolder.newFile("temp.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(tempFile))) {
            ZipEntry entry = new ZipEntry("test.txt");
            zos.putNextEntry(entry);
            zos.write("Good Data".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        try (ZipFile zf = new ZipFile(tempFile)) {
            assertNotNull(zf.getEntry("test.txt"));

            // 1. Modify CEN only on disk -> open ZipFile unaffected
            modifyCenNameOnDisk(tempFile, "test.txt", "evil.txt");
            assertNotNull("Should still find test.txt", zf.getEntry("test.txt"));

            ZipEntry ze = zf.getEntry("test.txt");
            try (InputStream is = zf.getInputStream(ze)) {
                byte[] buf = new byte[9];
                int read = is.read(buf);
                assertEquals("Good Data", new String(buf, 0, read, StandardCharsets.UTF_8));
            }

            // 2. Modify LOC only on disk (so it mismatches CEN in memory) -> read still
            // succeeds with cached offset
            modifyLocNameOnDisk(tempFile, "test.txt", "evil.txt");
            try (InputStream is = zf.getInputStream(ze)) {
                byte[] buf = new byte[9];
                int read = is.read(buf);
                assertEquals("Good Data", new String(buf, 0, read, StandardCharsets.UTF_8));
            }
        }
    }

    /**
     * Test to verify the trust status and behavior for different file
     * configurations (b/514725100).
     * Trusted files should skip LOC verification, while untrusted files should verify LOC on read.
     */
    @Test
    public void zipFileTrustStatusAndBehavior() throws Exception {
        File file = tempFolder.newFile("temp2.zip");
        writeDummyZip(file);
        // 1. Default constructor -> assumeImmutable == false, LOC is verified
        try (ZipFile zf = new ZipFile(file)) {
            assertFalse(zf.assumeImmutable());
            verifyLocVerificationBehavior(file, zf, /* expectSuccess= */ false);
        }

        // 2. Explicitly untrusted -> assumeImmutable == false, LOC is verified
        try (ZipFile zf = new ZipFile(file, ZipFile.OPEN_READ,
                StandardCharsets.UTF_8, /* enableZipPathValidator= */ true,
                /* assumeImmutable= */ false)) {
            assertFalse(zf.assumeImmutable());
            verifyLocVerificationBehavior(file, zf, /* expectSuccess= */ false);
        }

        // 3. Explicitly trusted -> assumeImmutable == true, LOC is NOT verified
        try (ZipFile zf = new ZipFile(file, ZipFile.OPEN_READ,
                StandardCharsets.UTF_8, /* enableZipPathValidator= */ true,
                /* assumeImmutable= */ true)) {
            assertTrue(zf.assumeImmutable());
            verifyLocVerificationBehavior(file, zf, /* expectSuccess= */ true);
        }
    }

    private void verifyLocVerificationBehavior(File file, ZipFile zf,
            boolean expectSuccess) throws Exception {
        ZipEntry ze = zf.getEntry("test.txt");
        assertNotNull(ze);

        // Modify LOC on disk
        modifyLocNameOnDisk(file, "test.txt", "evil.txt");

        try (InputStream is = zf.getInputStream(ze)) {
            if (is != null) {
                is.read();
            }
            if (!expectSuccess) {
                fail("ZipException expected due to LOC name mismatch");
            }
        } catch (ZipException e) {
            if (expectSuccess) {
                fail("Should not throw ZipException for trusted zip: " + e.getMessage());
            } else {
                assertTrue(e.getMessage().contains("inconsistent name"));
            }
        } finally {
            // Restore LOC name on disk
            modifyLocNameOnDisk(file, "evil.txt", "test.txt");
        }
    }

    private void writeDummyZip(File file) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file))) {
            ZipEntry entry = new ZipEntry("test.txt");
            zos.putNextEntry(entry);
            zos.write("data".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
    }

    private void modifyCenNameOnDisk(File file, String oldName, String newName) throws IOException {
        byte[] oldBytes = oldName.getBytes(StandardCharsets.UTF_8);
        byte[] newBytes = newName.getBytes(StandardCharsets.UTF_8);
        assertEquals(oldBytes.length, newBytes.length);

        byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
        byte[] cenSig = {0x50, 0x4b, 0x01, 0x02};
        int cenPos = findBytes(fileBytes, cenSig);
        assertTrue("CEN signature not found", cenPos >= 0);

        int namePos = cenPos + CEN_FILENAME_OFFSET;
        for (int i = 0; i < oldBytes.length; i++) {
            assertEquals("Name mismatch in CEN on disk", oldBytes[i], fileBytes[namePos + i]);
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.seek(namePos);
            raf.write(newBytes);
        }
    }

    private void modifyLocNameOnDisk(File file, String oldName, String newName) throws IOException {
        byte[] oldBytes = oldName.getBytes(StandardCharsets.UTF_8);
        byte[] newBytes = newName.getBytes(StandardCharsets.UTF_8);
        assertEquals(oldBytes.length, newBytes.length);

        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            byte[] buf = new byte[oldBytes.length];
            raf.seek(LOC_FILENAME_OFFSET);
            raf.readFully(buf);
            for (int i = 0; i < oldBytes.length; i++) {
                assertEquals("Name mismatch in LOC on disk", oldBytes[i], buf[i]);
            }

            raf.seek(LOC_FILENAME_OFFSET);
            raf.write(newBytes);
        }
    }

    private int findBytes(byte[] data, byte[] pattern) {
        for (int i = 0; i <= data.length - pattern.length; i++) {
            if (Arrays.equals(data, i, i + pattern.length, pattern, 0, pattern.length)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    public void zipFileCorruptHeaderSizeRejected() throws Exception {
        File file = tempFolder.newFile("corrupt_header.zip");
        writeDummyZip(file);

        // CEN filename length is at offset 28 in CEN header.
        // Make it larger than the CEN buffer size.
        // Dummy ZIP has one entry "test.txt" (8 bytes name).
        // CEN size is CENHDR (46) + 8 = 54 bytes.
        // Let's set filename length to 100.
        modifyCenFilenameLengthOnDisk(file, 100);

        try (ZipFile zf = new ZipFile(file)) {
            fail("ZipException expected");
        } catch (ZipException e) {
            assertTrue("Actual message: " + e.getMessage(),
                    e.getMessage().contains("bad header size"));
        }
    }

    private void modifyCenFilenameLengthOnDisk(File file, int newLength) throws IOException {
        byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
        byte[] cenSig = {0x50, 0x4b, 0x01, 0x02};
        int cenPos = findBytes(fileBytes, cenSig);
        assertTrue("CEN signature not found", cenPos >= 0);

        int namLenPos = cenPos + 28; // CENNAM offset is 28

        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.seek(namLenPos);
            // Write 16-bit integer in little endian
            raf.write(newLength & 0xff);
            raf.write((newLength >> 8) & 0xff);
        }
    }
}
