import static org.ojalgo.function.PrimitiveFunction.*;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.matrix.decomposition.DecompositionStore;
import org.ojalgo.matrix.decomposition.QR;
import org.ojalgo.matrix.store.ElementsConsumer;
import org.ojalgo.matrix.store.ElementsSupplier;
import org.ojalgo.matrix.store.MatrixStore;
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

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(ElementConsumersAndSuppliers.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final Normal tmpNormalDistribution = new Normal();
        final Uniform tmpUniformDistribution = new Uniform();

        // Assume you have the matrices [A],[B],[C] and [D] as well as a QR matrix decomposition
        final PrimitiveDenseStore tmpMtrxA = PrimitiveDenseStore.FACTORY.makeFilled(5, 7, tmpNormalDistribution);
        final PrimitiveDenseStore tmpMtrxB = PrimitiveDenseStore.FACTORY.makeFilled(7, 10, tmpNormalDistribution);
        final PrimitiveDenseStore tmpMtrxC = PrimitiveDenseStore.FACTORY.makeFilled(5, 10, tmpNormalDistribution);
        final PrimitiveDenseStore tmpMtrxD = PrimitiveDenseStore.FACTORY.makeZero(10, 1);
        final QR<Double> tmpDecompQR = QR.makePrimitive();

        // [E] = [A][B]
        final ElementsSupplier<Double> tmpMtrxE = tmpMtrxB.multiplyLeft(tmpMtrxA);
        // Note that the multiplcation is not yet performed - it's a placeholder for a deferred operation.
        BasicLogger.debug("The matrix [E] = [A][B] will have {} rows and {} columns.", tmpMtrxE.countRows(), tmpMtrxE.countColumns());

        // [F] = [A][B] - [C]
        final ElementsSupplier<Double> tmpMtrxF = tmpMtrxE.operateOnMatching(SUBTRACT, tmpMtrxC);
        // Still, nothing is actually done - no calculations and no memory/array allocation.
        BasicLogger.debug("The matrix [F] = [A][B] - [C] will have {} rows and {} columns.", tmpMtrxF.countRows(), tmpMtrxF.countColumns());

        // [G] = [F]t
        final ElementsSupplier<Double> tmpMtrxG = tmpMtrxF.transpose();
        // Still nothing...
        BasicLogger.debug("The matrix [G] will have {} rows and {} columns.", tmpMtrxG.countRows(), tmpMtrxG.countColumns());

        // If this matrix decomposer has been used before with a matrix of matching dimensions the internal data structure will be reused.
        tmpDecompQR.decompose(tmpMtrxG);

        // You can ask the matrix decomposition to preallocate the memory needed to do "solve"
        final DecompositionStore<Double> tmpAllocatedX = tmpDecompQR.preallocate(tmpMtrxG, tmpMtrxD);
        MatrixStore<Double> tmpMtrxX;

        // Imagine the matrices involved to be gigantic and the iterations (loop) many
        for (int l = 1; l <= 5; l++) {

            // Modifying D and then solving/extracting the results to X...
            tmpMtrxD.fillAll(tmpUniformDistribution);
            tmpMtrxX = tmpDecompQR.solve(tmpMtrxD, tmpAllocatedX);
            // ...doesn't produce any garbage (nothing big anyway).

            BasicLogger.debug();
            BasicLogger.debug("Iteration {} result", l);
            BasicLogger.debug(tmpMtrxX);
        }

    }

}
