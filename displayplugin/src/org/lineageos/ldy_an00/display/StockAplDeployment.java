// SPDX-License-Identifier: Apache-2.0
package org.lineageos.ldy_an00.display;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime check for host-verified vendor images. These properties do not identify individual
 * binaries. The install and OTA checks pin those inputs without reading vendor ELFs at runtime.
 * The HAL has one callback slot and no atomic ownership query.
 */
final class StockAplDeployment {
    private static final Map<String,String> MAGICOS_10_113 = vendorBuild("2025-12-01", "1767002547");
    private static final Map<String,String> MAGICOS_11_117 = vendorBuild("2026-10-01", "1793106798");
    static final Set<String> VENDOR_KEYS = MAGICOS_10_113.keySet();

    private static Map<String,String> vendorBuild(String patch, String timestamp) {
        return Map.of(
                "ro.vendor.build.fingerprint",
                "alps/vext_k6993v1_64/k6993v1_64:16/BP2A.250605.031.A3/mp1tc36spV1:user/release-keys",
                "ro.vendor.build.version.incremental", "mp1tc36spV1",
                "ro.vendor.build.security_patch", patch,
                "ro.vendor.build.date.utc", timestamp,
                "ro.vendor.build.id", "BP2A.250605.031.A3",
                "ro.vendor.build.version.release", "16",
                "ro.product.vendor.device", "k6993v1_64");
    }

    static final Set<String> ABSENT=Set.of("/system/bin/displayengineserver",
            "/system/lib64/libdisplayengineservice.so","/system/lib/libdisplayengineservice.so",
            "/system_ext/bin/displayengineserver","/system_ext/lib64/libdisplayengineservice.so",
            "/system_ext/lib/libdisplayengineservice.so");
    private static final AtomicBoolean CLAIMED=new AtomicBoolean();
    static boolean qualifyAndClaim(boolean optedIn,boolean legacyAuthorityAbsent,
            Map<String,String> cohort) {
        return qualifyAndClaim(Path.of("/"),optedIn,legacyAuthorityAbsent,cohort);
    }
    // Host tests run the same admission checks under a fixture filesystem root.
    static boolean qualifyAndClaim(Path root,boolean optedIn,boolean legacyAuthorityAbsent,
            Map<String,String> cohort) {
        if (!optedIn || !legacyAuthorityAbsent) return false;
        if (!MAGICOS_10_113.equals(cohort) && !MAGICOS_11_117.equals(cohort)) return false;
        try {
            for(String name:ABSENT) {
                try { Files.readAttributes(root.resolve(name.substring(1)),BasicFileAttributes.class,
                        LinkOption.NOFOLLOW_LINKS);return false; }
                catch(NoSuchFileException absent) { /* Missing entry, never permission-denied. */ }
            }
        } catch(IOException | SecurityException unavailable) { return false; }
        // Keep the process claim even after an uncertain registration transport outcome.
        return CLAIMED.compareAndSet(false,true);
    }
}
