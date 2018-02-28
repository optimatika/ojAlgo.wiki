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
            final ElementsSupplier<Double> tmpIntermediateE = tmpMtrxB.premultiply(tmpMtrxA);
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
2018-02-28


Iteration 1
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
 -1.276451 -1.158765 -1.172154 -1.281808 -1.844972
  3.284054  2.211194  0.878771  4.514007  4.538902
   0.20011 -0.296237  0.663701  1.234353  0.568008
 -1.870906 -1.898941 -1.772797 -2.954463 -3.146809
   1.18371  0.682825 -0.592917 -0.304089  0.410143
  0.448391 -0.341242 -0.817222 -0.659123  0.328915
 -1.419141 -2.114201 -1.589385 -3.268675 -1.529141
  0.759636  0.845626  0.227034  1.530426  1.316778
  0.299353   0.06229   0.41783  1.451704   0.80146

Iteration 2
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
 -0.501783 -0.574503  -0.64342 -0.801035 -1.070554
 -2.454088 -3.326611 -1.603511 -2.087996 -2.978039
 -0.759478  -0.38979 -1.441272 -1.057842 -0.996938
  0.431182  0.264416 -0.054305  1.396671  0.006961
 -2.181243 -2.607288 -1.947604 -0.214312 -2.665542
 -2.447158  -2.20394 -0.818388 -3.133368 -1.841391
  0.472749   1.10955  1.380503 -0.373451  0.447212
  -1.13858 -0.932925 -1.600312 -1.522836 -0.854756
  2.617861  2.651437    2.7455  0.903749  2.714294

Iteration 3
The matrix [E] = [A][B] will have 5 rows and 9 columns.
The matrix [F] = [A][B] - [C] will have 5 rows and 9 columns.
The matrix [G] will have 9 rows and 5 columns.
Resulting D
  1.209095  0.348773  1.289036  0.960169  0.995915
 -0.883577  -0.16523 -0.532864   -0.6504 -0.502749
  2.297146  4.171154  4.709333  4.458074  0.922937
 -1.984861 -0.890935  -1.07926 -1.603535 -0.930777
 -1.736736 -2.068718 -1.439635 -2.822534 -2.018046
 -0.974011 -0.269966 -0.944942 -0.914177 -1.228051
  0.827672 -1.578176 -1.603011 -1.625833  1.561452
 -1.625307  0.924033 -0.099732 -1.084785   0.93494
 -1.722789 -1.684277 -1.307068 -2.446181 -2.552786
```