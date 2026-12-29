// SPDX-License-Identifier: Apache-2.0
package org.lineageos.ldy_an00.display;

import com.android.server.display.plugin.types.BrightnessThermalPolicy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public final class ThermalPolicyPublisherTest implements BrightnessThermalPolicy.Owner {
    private int mPosts;

    public void post(Runnable command) { ++mPosts; command.run(); }
    public void postDelayed(Runnable command, long delayMillis) {} // Clock stays fixed.
    public boolean isCurrentThread() { return true; }
    public void invalidate() {}

    public static void main(String[] args) throws Exception {
        var owner = new ThermalPolicyPublisherTest();
        var panel = StockLcdPanelLoader.load(Files.readAllBytes(Path.of(args[0])));
        var policy = new StockLcdPolicy[1];
        var publisher = new ThermalPolicyPublisher(panel, (id, value) -> policy[0] = value);
        var context = new StockLcdPolicy.StockContext(true, null, null, null);
        publisher.offer(null, context, null, Set.of("primary"));
        var session = policy[0].bind("primary", owner);
        owner.mPosts = 0;
        for (int i = 0; i < 200; ++i) publisher.manualHistoryLux(50f);
        if (owner.mPosts != 1) throw new AssertionError("Repeated lux posted " + owner.mPosts);
        publisher.manualHistoryLux(230f);
        publisher.manualHistoryLux(null);
        publisher.manualHistoryLux(null);
        publisher.manualHistoryLux(230f);
        if (owner.mPosts != 4) throw new AssertionError("Lost lux change, clear or restart");
        session.close();
    }
}
