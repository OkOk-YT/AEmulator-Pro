/* Added for AEmulator Plus, 2026-12-10: tests for encrypted ZIP import rejection. GPL-3.0; see LICENSE and NOTICE.md. */
package app.aemu.importer.tools;

import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength;
import net.lingala.zip4j.model.enums.EncryptionMethod;



public class EncryptedZipTest {
    // Not JUnit's TemporaryFolder: Gradle test workers on Windows may not inherit
    // TEMP/TMP, making java.io.tmpdir fall back to C:\WINDOWS (not writable).
    private File root;

    @Before public void createRoot() throws IOException {
        Path parent = Path.of(System.getProperty("user.dir"), "build", "test-tmp");
        Files.createDirectories(parent);
        root = Files.createTempDirectory(parent, "EncryptedZipTest-").toFile();
    }

    @After public void deleteRoot() throws IOException {
        if (root == null) return;
        try (Stream<Path> walk = Files.walk(root.toPath())) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    private File newFolder(String name) throws IOException {
        File dir = new File(root, name);
        Files.createDirectories(dir.toPath());
        return dir;
    }

    private File plainZip() throws IOException {
        File zip = new File(root, "plain.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zip))) {
            zos.putNextEntry(new ZipEntry("system.img"));
            zos.write("hello firmware".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return zip;
    }

    private File encryptedZip(String name, EncryptionMethod method) throws Exception {
        File img = new File(root, "system.img");
        Files.write(img.toPath(), "hello firmware".getBytes(StandardCharsets.UTF_8));
        File zip = new File(root, name);
        ZipParameters params = new ZipParameters();
        params.setEncryptFiles(true);
        params.setEncryptionMethod(method);
        if (method == EncryptionMethod.AES) params.setAesKeyStrength(AesKeyStrength.KEY_STRENGTH_256);
        try (net.lingala.zip4j.ZipFile z4 = new net.lingala.zip4j.ZipFile(zip, "test123".toCharArray())) {
            z4.addFile(img, params);
        }
        return zip;
    }

    @Test public void plainZipStillExtracts() throws Exception {
        File out = newFolder("out-plain");
        FirmwareToolset.Pkg.unzip(plainZip(), out);
        assertEquals("hello firmware",
            new String(Files.readAllBytes(new File(out, "system.img").toPath()), StandardCharsets.UTF_8));
    }

    @Test public void zipCryptoEncryptedZipFailsCleanly() throws Exception {
        assertEncryptedRejected(encryptedZip("enc-zipcrypto.zip", EncryptionMethod.ZIP_STANDARD), "out-zipcrypto");
    }

    @Test public void aesEncryptedZipFailsCleanly() throws Exception {
        assertEncryptedRejected(encryptedZip("enc-aes.zip", EncryptionMethod.AES), "out-aes");
    }

    private void assertEncryptedRejected(File zip, String outName) throws Exception {
        File out = newFolder(outName);
        try {
            FirmwareToolset.Pkg.unzip(zip, out);
            fail("encrypted ZIP should be rejected");
        } catch (IOException e) {
            assertTrue("unexpected message: " + e.getMessage(),
                e.getMessage() != null && e.getMessage().contains("encrypted ZIP entries are not supported"));
        }
        assertFalse(new File(out, "system.img").exists());
    }
}
