A relatively new design feature of ojAlgo is the functionality provided by the ElementsSupplier and ElementsConsumer interfaces - they bring important benefits.

Primarily they make it possible to setup chains of operations and have those executed all at once without the need to allocate memory for intermediate results. Further the end result can be "consumed" by predefined memory structures. The chain of operations are encapsulated by [ElementsSupplier](http://ojalgo.org/generated/org/ojalgo/matrix/store/ElementsSupplier.html) instances and [ElementsConsumer](http://ojalgo.org/generated/org/ojalgo/matrix/store/ElementsConsumer.html):s are the memory structures that accept/receive results.

## Example code
```java
import static org.ojalgo.function.PrimitiveFunction.*;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.matrix.store.ElementsConsumer;
import org.ojalgo.matrix.store.ElementsSupplier;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.Normal;
import org.ojalgo.random.Uniform;

/**
 * A small example to show what can be done with {@link ElementsSupplier}s and {@link ElementsConsumer}s. To
 * realy "see" the benefit of using these you should take this example, scale up the matrix dimensions and
 * extend the loop. Then run the code in a profiler and monitor memory allocation and garbage collection.
 *
 * @author apete
 */
public class ElementConsumersAndSuppliers {

    static final int ITERATIONS = 3;
    static final int MATRIX_SIZE_SCALE = 1;

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(ElementConsumersAndSuppliers.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final Normal tmpNormalDistribution = new Normal();
        final Uniform tmpUniformDistribution = new Uniform();

        // Assume you have the matrices [A],[B],[C] and [D]
        final PrimitiveDenseStore tmpMtrxA = PrimitiveDenseStore.FACTORY.makeZero(5 * MATRIX_SIZE_SCALE, 7 * MATRIX_SIZE_SCALE);
        final PrimitiveDenseStore tmpMtrxB = PrimitiveDenseStore.FACTORY.makeZero(7 * MATRIX_SIZE_SCALE, 9 * MATRIX_SIZE_SCALE);
        final PrimitiveDenseStore tmpMtrxC = PrimitiveDenseStore.FACTORY.makeZero(5 * MATRIX_SIZE_SCALE, 9 * MATRIX_SIZE_SCALE);
        final PrimitiveDenseStore tmpMtrxD = PrimitiveDenseStore.FACTORY.makeZero(9 * MATRIX_SIZE_SCALE, 5 * MATRIX_SIZE_SCALE);

        // Imagine the matrices involved to be gigantic and the iterations (loop) many
        for (int l = 1; l <= ITERATIONS; l++) {

            BasicLogger.debug();
            BasicLogger.debug("Iteration {}", l);

            tmpMtrxA.fillAll(tmpUniformDistribution);
            tmpMtrxB.fillAll(tmpNormalDistribution);

            // [E] = [A][B]
            final ElementsSupplier<Double> tmpIntermediateE = tmpMtrxB.multiplyLeft(tmpMtrxA);
            // Note that the multiplcation is not yet performed - it's a placeholder for a deferred operation.
            BasicLogger.debug("The matrix [E] = [A][B] will have {} rows and {} columns.", tmpIntermediateE.countRows(), tmpIntermediateE.countColumns());

            tmpMtrxC.fillAll(tmpUniformDistribution);

            // [F] = [A][B] - [C]
            final ElementsSupplier<Double> tmpIntermediateF = tmpIntermediateE.operateOnMatching(SUBTRACT, tmpMtrxC);
            // Still, nothing is actually done - no calculations and no memory/array allocation.
            BasicLogger.debug("The matrix [F] = [A][B] - [C] will have {} rows and {} columns.", tmpIntermediateF.countRows(), tmpIntermediateF.countColumns());

            // [G] = [F]t
            final ElementsSupplier<Double> tmpIntermediateG = tmpIntermediateF.transpose();
            // Still nothing...
            BasicLogger.debug("The matrix [G] will have {} rows and {} columns.", tmpIntermediateG.countRows(), tmpIntermediateG.countColumns());

            // Now it happens all at once!
            tmpIntermediateG.supplyTo(tmpMtrxD);
            // ...and you get to decide where to put the results.

            if (tmpIntermediateG.count() <= 100) {
                BasicLogger.debug("Resulting D", tmpMtrxD);
            }
        }

    }

}
```
## Console output
Not very interesting at all...

What you should do take the code and start experimenting yourself.
```

ElementConsumersAndSuppliers
ojAlgo
2015-10-29


Iteration 1
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
 -0.425854 -0.500063 -0.657170 -0.523319  0.114462
 -1.175522 -1.654434 -1.467588 -1.503387 -1.314038
  0.486599  1.532472  1.369570 -0.344503  0.603893
 -0.766911 -1.096869 -0.575497 -1.547323 -0.965391
 -2.747291 -2.550986 -4.180213 -2.362009 -2.491322
  1.272466  1.202970  2.387191  1.979247  2.219727
  1.530819  1.559948  0.970814  0.877622  0.163344
 -0.417110 -0.385740 -0.481186  0.375600 -0.516352
 -2.039211 -1.528243 -1.732336 -2.057073 -1.400452

Iteration 2
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
 -2.251969 -2.572554 -2.182327 -1.950984 -2.104014
 -0.854828 -1.957308 -1.347779 -0.295505 -0.854146
 -0.083582 -0.833237  0.547265 -0.425235  0.672651
 -1.818239 -1.323994 -2.896985 -0.566107 -1.294537
  1.681703  0.759275  2.203858 -0.583038  0.798322
  1.325761  1.109624  2.532425  1.534003  1.339475
  0.437760  1.432706  0.112562  0.702287  0.969392
  2.319532  3.972449  3.164963  2.174215  2.229624
 -2.253316 -1.031877 -2.167626 -0.078037 -2.977516

Iteration 3
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
  0.722234 -0.168083  1.073928  1.754326  0.845113
 -1.306569 -0.630619 -1.261822 -1.540723 -0.977127
  0.087261 -0.357925 -2.163195 -1.395912 -1.289359
 -0.565154 -1.542530 -1.171406 -0.870599 -0.839279
 -1.769941 -1.524494 -1.099902 -2.090985 -1.062968
 -0.387550 -1.334298  0.999135  1.309406  0.312663
 -1.593280 -1.400490 -3.953065 -2.506673 -2.354791
 -0.656226 -1.457996 -1.145322 -1.662440 -0.408559
 -1.309704 -1.023236 -1.986465 -3.154384 -1.675662

```