import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.array.LongToNumberMap;
import org.ojalgo.array.Primitive64Array;
import org.ojalgo.array.SparseArray;
import org.ojalgo.function.aggregator.Aggregator;
import org.ojalgo.matrix.store.SparseStore;
import org.ojalgo.matrix.task.iterative.ConjugateGradientSolver;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.series.BasicSeries;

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

        // 3 matrices * 10k rows * 10k cols * 8 bytes per => would be more than 2GB if dense
        // This program runs with default settings of any JVM

        for (int i = 0; i < dim; i++) {
            final int j = RANDOM.nextInt(dim);
            final double val = RANDOM.nextDouble();
            mtrxA.set(i, j, val);
        } // Each row of A contains 1 non-zero element at random column

        for (int j = 0; j < dim; j++) {
            final int i = RANDOM.nextInt(dim);
            final double val = RANDOM.nextDouble();
            mtrxB.set(i, j, val);
        } // Each column of B contains 1 non-zero element at random row

        final Instant start = Instant.now();
        BasicLogger.debug("Start: {}", start);

        mtrxA.multiply(mtrxB, mtrxC);

        final Instant end = Instant.now();
        BasicLogger.debug("  End: {}", end);

        BasicLogger.debug("{} non-zeroes out of {} matrix elements calculated in {} ms", mtrxC.aggregateAll(Aggregator.CARDINALITY).intValue(), dim * dim,
                ChronoUnit.MILLIS.between(start, end));

        // SparseStore is backed ojAlgo's SparseArray implementation
        final SparseArray<Double> array = SparseArray.factory(Primitive64Array.FACTORY, dim).make();

        // Other types that are backed by SparseArray includes
        final LongToNumberMap<Double> map = LongToNumberMap.factory(Primitive64Array.FACTORY).make();
        final BasicSeries<Instant, Double> series = BasicSeries.INSTANT.build(Primitive64Array.FACTORY);
        final ConjugateGradientSolver solver = new ConjugateGradientSolver();

    }

}
