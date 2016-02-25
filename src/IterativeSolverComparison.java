import org.ojalgo.OjAlgoUtils;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.matrix.task.iterative.ConjugateGradientSolver;
import org.ojalgo.matrix.task.iterative.GaussSeidelSolver;
import org.ojalgo.matrix.task.iterative.JacobiSolver;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.type.context.NumberContext;

/**
 * IterativeSolverComparison
 *
 * @author apete
 */
public class IterativeSolverComparison {

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(IterativeSolverComparison.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        BasicLogger.debug("Simple 3x3 example from linAlg34.pdf");

        final PrimitiveDenseStore tmpBody = PrimitiveDenseStore.FACTORY.rows(new double[][] { { 4, 2, 3 }, { 3, -5, 2 }, { -2, 3, 8 } });
        final PrimitiveDenseStore tmpRHS = PrimitiveDenseStore.FACTORY.columns(new double[] { 8, -14, 27 });

        final JacobiSolver tmpJacobi = new JacobiSolver();
        // In the example the Jacobi solver is shown to converge to a sufficiently accurate solution within 50 iterations
        tmpJacobi.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("Jacobi");
        tmpJacobi.solve(tmpBody, tmpRHS);

        final GaussSeidelSolver tmpGaussSeidel = new GaussSeidelSolver();
        // Same problem and requirements/limits, but using a Gauss Seidel solver.
        tmpGaussSeidel.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("Gauss-Seidel");
        tmpGaussSeidel.solve(tmpBody, tmpRHS);

        tmpGaussSeidel.setRelaxationFactor(0.9);
        // The Gauss Seidel solver again, but this time (under) relaxed by a factor 0.9
        BasicLogger.debug();
        BasicLogger.debug("Gauss-Seidel (relaxed x 0.9)");
        tmpGaussSeidel.solve(tmpBody, tmpRHS);

        BasicLogger.debug();
        BasicLogger.debug("4x4 example from Hestenes and Steifel's original paper from 1952");
        BasicLogger.debug("\tMethods of Conjugate Gradients for Solving Linear Systems");

        final PrimitiveDenseStore tmpBody1952 = PrimitiveDenseStore.FACTORY
                .rows(new double[][] { { 1, 2, -1, 1 }, { 2, 5, 0, 2 }, { -1, 0, 6, 0 }, { 1, 2, 0, 3 } });
        final PrimitiveDenseStore tmpRHS1952 = PrimitiveDenseStore.FACTORY.columns(new double[] { 3, 9, 5, 6 });

        final ConjugateGradientSolver tmpConjugateGradient = new ConjugateGradientSolver();
        // Theoretically a conjugate gradient solver should be able to solve a 4x4 system within 4 iterations
        tmpConjugateGradient.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("Conjugate Gradient");
        tmpConjugateGradient.solve(tmpBody1952, tmpRHS1952);

        tmpGaussSeidel.setRelaxationFactor(1.75);
        // The same problem using the Gauss Seidel solver (over) relaxed by a factor 1.75
        BasicLogger.debug();
        BasicLogger.debug("Gauss-Seidel (relaxed x 1.75)");
        tmpGaussSeidel.solve(tmpBody1952, tmpRHS1952);

    }

}
