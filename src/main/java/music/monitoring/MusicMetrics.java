
package music.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

public class MusicMetrics {

    private final Counter operations;
    private final Counter successfulOperations;
    private final Counter errorOperations;

    public MusicMetrics(MeterRegistry registry) {

        operations = Counter.builder("music.operations")
                .description("Total music playback attempts")
                .register(registry);

        successfulOperations =
                Counter.builder("music.operations.success")
                        .description("Successful music playbacks")
                        .register(registry);

        errorOperations =
                Counter.builder("music.operations.error")
                        .description("Failed music playback attempts")
                        .register(registry);
    }

    public void incrementOperations() {
        operations.increment();
    }

    public void incrementSuccessfulOperations() {
        successfulOperations.increment();
    }

    public void incrementErrorOperations() {
        errorOperations.increment();
    }
}
