import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.function.aggregator.Aggregator;
import org.ojalgo.matrix.store.SparseStore;
import org.ojalgo.netio.BasicLogger;

public class SparseMatrices {

    private static final Random RANDOM = new Random();

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(SparseMatrices.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final int dim = 10_000;

        final SparseStore<Double> mtrxA = SparseStore.PRIMITIVE.make(dim, dim);
        final SparseStore<Double> mtrxB = SparseStore.PRIMITIVE.make(dim, dim);
        final SparseStore<Double> mtrxC = SparseStore.PRIMITIVE.make(dim, dim);

        for (int i = 0; i < dim; i++) {
            final int j = RANDOM.nextInt(dim);
            final double val = RANDOM.nextDouble();
            mtrxA.set(i, j, val);
        }

        for (int j = 0; j < dim; j++) {
            final int i = RANDOM.nextInt(dim);
            final double val = RANDOM.nextDouble();
            mtrxB.set(i, j, val);
        }

        final Instant start = Instant.now();
        BasicLogger.debug("Start: {}", start);

        mtrxA.multiply(mtrxB, mtrxC);

        final Instant end = Instant.now();
        BasicLogger.debug("End: {}", end);

        BasicLogger.debug("{} non-zezroes in a {}x{} matrix calculated in {} ms", mtrxC.aggregateAll(Aggregator.CARDINALITY).intValue(), dim, dim,
                ChronoUnit.MILLIS.between(start, end));

    }

}
