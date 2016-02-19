import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.matrix.task.iterative.ConjugateGradientSolver;
import org.ojalgo.matrix.task.iterative.GaussSeidelSolver;
import org.ojalgo.matrix.task.iterative.JacobiSolver;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.type.context.NumberContext;

/**
 * UsingTheIterativeSolvers
 *
 * @author apete
 */
public class UsingTheIterativeSolvers {

    public static void main(final String[] args) {

        final PrimitiveDenseStore tmpBody = PrimitiveDenseStore.FACTORY.rows(new double[][] { { 4, 2, 3 }, { 3, -5, 2 }, { -2, 3, 8 } });
        final PrimitiveDenseStore tmpRHS = PrimitiveDenseStore.FACTORY.columns(new double[] { 8, -14, 27 });

        final JacobiSolver tmpJacobi = new JacobiSolver();
        tmpJacobi.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("Jacobi");
        tmpJacobi.solve(tmpBody, tmpRHS);

        final GaussSeidelSolver tmpGaussSeidel = new GaussSeidelSolver();
        tmpGaussSeidel.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("GaussSeidel");
        tmpGaussSeidel.solve(tmpBody, tmpRHS);

        tmpGaussSeidel.setRelaxationFactor(0.9);
        BasicLogger.debug();
        BasicLogger.debug("GaussSeidel (relaxed x 0.9)");
        tmpGaussSeidel.solve(tmpBody, tmpRHS);

        final PrimitiveDenseStore tmpBody1952 = PrimitiveDenseStore.FACTORY
                .rows(new double[][] { { 1, 2, -1, 1 }, { 2, 5, 0, 2 }, { -1, 0, 6, 0 }, { 1, 2, 0, 3 } });
        final PrimitiveDenseStore tmpRHS1952 = PrimitiveDenseStore.FACTORY.columns(new double[] { 3, 9, 5, 6 });

        final ConjugateGradientSolver tmpConjugateGradient = new ConjugateGradientSolver();
        tmpConjugateGradient.configurator().debug(BasicLogger.DEBUG).iterations(50).accuracy(NumberContext.getMath(6));
        BasicLogger.debug();
        BasicLogger.debug("ConjugateGradient");
        tmpConjugateGradient.solve(tmpBody1952, tmpRHS1952);

        tmpGaussSeidel.setRelaxationFactor(1.75);
        BasicLogger.debug();
        BasicLogger.debug("GaussSeidel (relaxed x 1.75)");
        tmpGaussSeidel.solve(tmpBody1952, tmpRHS1952);

    }

}
