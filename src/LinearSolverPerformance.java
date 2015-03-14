import static org.ojalgo.constant.PrimitiveMath.*;

import org.ojalgo.function.PrimitiveFunction;
import org.ojalgo.matrix.store.MatrixStore;
import org.ojalgo.matrix.store.PhysicalStore.Factory;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.matrix.store.SingleStore;
import org.ojalgo.matrix.store.ZeroStore;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.optimisation.Optimisation.Result;
import org.ojalgo.optimisation.linear.LinearSolver;
import org.ojalgo.random.Uniform;

/**
 * <p>
 * This example creates simple quadratic programming (QP) problems - the simplest possible - at increasing sizes. The
 * execution speed is measured for each problem size. The problem size is doubled for every iteration until the program
 * runs out of memory. Using the same hardware and Java virtual machine, no (QP model will execute faster (or use less
 * memory) than these test cases. Your specific model, with real-life data, will absolutely run slower.
 * </p>
 * <p>
 * Theoretically the ojAlgo QP solvers have an absolute limit somewhere around 20000 variables, but will most likely
 * struggle to complete long before that. Adding inequality constraints (that actually affect the solution) will slow
 * things down significantly.
 * </p>
 *
 * @author apete
 */
public class LinearSolverPerformance {

    private static final boolean[] FALSE_TRUE = new boolean[] { false, true };
    private static final Uniform UNIFORM_0_1 = new Uniform();
    private static final Factory<Double, PrimitiveDenseStore> MATRIX_FACTORY = PrimitiveDenseStore.FACTORY;

    /**
     * @param args
     */
    public static void main(final String[] args) {

        for (int exp = 1; exp <= 11; exp++) {
            final int tmpNumberOfVariables = (int) Math.pow(2, exp);

            BasicLogger.debug();
            BasicLogger.debug("Number of variables = {} =>", tmpNumberOfVariables);

            for (final boolean tmpEqualities : FALSE_TRUE) {
                for (final boolean tmpInequalities : FALSE_TRUE) {

                    BasicLogger.debug("(eq={}, ineq={})", tmpEqualities, tmpInequalities);

                    final LinearSolver tmpSolver = LinearSolverPerformance.buildSolver(tmpNumberOfVariables, tmpEqualities, tmpInequalities);

                    final long tmpBefore = System.nanoTime();
                    final Result tmpResult = tmpSolver.solve();
                    final long tmpAfter = System.nanoTime();

                    BasicLogger.debug("\t{} in {}s", tmpResult.getState(), (tmpAfter - tmpBefore) / 1000000000.0);
                }

            }
        }

    }

    private static LinearSolver buildSolver(final int numberOfVariables, final boolean equalies, final boolean inequalities) {

        final LinearSolver.Builder tmpBuilder = LinearSolver.getBuilder();

        final PrimitiveDenseStore tmpQ = MATRIX_FACTORY.makeZero(numberOfVariables, numberOfVariables);
        tmpQ.fillDiagonal(0, 0, UNIFORM_0_1);

        final PrimitiveDenseStore tmpC = MATRIX_FACTORY.makeZero(numberOfVariables, 1);
        tmpC.fillAll(UNIFORM_0_1);
        tmpC.modifyAll(PrimitiveFunction.NEGATE);

        tmpBuilder.objective(tmpC);

        if (equalies) {

            final PrimitiveDenseStore tmpAE = MATRIX_FACTORY.makeZero(1, numberOfVariables);
            tmpAE.fillAll(ONE);

            final MatrixStore<Double> tmpBE = SingleStore.makePrimitive(1.0);

            tmpBuilder.equalities(tmpAE, tmpBE);
        }

        if (false) {

            final PrimitiveDenseStore tmpAI = MATRIX_FACTORY.makeZero(numberOfVariables, numberOfVariables);
            tmpAI.fillDiagonal(0, 0, NEG); // -1.0

            final MatrixStore<Double> tmpBI = ZeroStore.PRIMITIVE.make(numberOfVariables, 1);

            //  tmpBuilder.inequalities(tmpAI, tmpBI);
        }

        return tmpBuilder.build();
    }

}
