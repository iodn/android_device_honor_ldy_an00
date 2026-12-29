// SPDX-License-Identifier: Apache-2.0
package org.lineageos.ldy_an00.display;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class StockAplDeploymentTest {
    private static final String PATCH = "ro.vendor.build.security_patch";
    private static final String DATE = "ro.vendor.build.date.utc";

    private static void reject(Path root, Map<String, String> properties) {
        if (StockAplDeployment.qualifyAndClaim(root, true, true, properties)) {
            throw new AssertionError("Unexpected display owner for " + properties);
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        var properties = Map.of(
                "ro.vendor.build.fingerprint",
                "alps/vext_k6993v1_64/k6993v1_64:16/BP2A.250605.031.A3/mp1tc36spV1:user/release-keys",
                "ro.vendor.build.version.incremental", "mp1tc36spV1",
                "ro.vendor.build.version.release", "16",
                "ro.vendor.build.id", "BP2A.250605.031.A3",
                "ro.product.vendor.device", "k6993v1_64",
                PATCH, args[1], DATE, args[2]);
        if (!properties.keySet().equals(StockAplDeployment.VENDOR_KEYS)) {
            throw new AssertionError("Runtime vendor property set differs");
        }
        if (StockAplDeployment.qualifyAndClaim(root, false, true, properties)
                || StockAplDeployment.qualifyAndClaim(root, true, false, properties)) {
            throw new AssertionError("Missing opt-in or competing authority");
        }
        for (String key : properties.keySet()) {
            var changed = new HashMap<>(properties);
            changed.remove(key);
            reject(root, changed);
            changed.put(key, "unexpected");
            reject(root, changed);
        }
        var mixed = new HashMap<>(properties);
        mixed.put(DATE, args[3]);
        reject(root, mixed);
        Path owner = root.resolve("system_ext/bin/displayengineserver");
        Files.createDirectories(owner.getParent());
        Files.createSymbolicLink(owner, Path.of("missing"));
        reject(root, properties);
        Files.delete(owner);
        if (!StockAplDeployment.qualifyAndClaim(root, true, true, properties)) {
            throw new AssertionError("Qualified build rejected " + args[1]);
        }
        reject(root, properties);
    }
}
