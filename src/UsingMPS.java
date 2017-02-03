import java.io.File;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.MathProgSysModel;
import org.ojalgo.optimisation.Optimisation.Result;
import org.ojalgo.optimisation.Variable;

/**
 * A program that shows how to use an MPS file with ojAlgo
 *
 * @author apete
 */
public class UsingMPS {

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(UsingMPS.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        // Get a refrence to the MPS-file
        final File tmpFile = new File("./src/testprob.mps");

        // Instantiate the MPS-model
        final MathProgSysModel model = MathProgSysModel.make(tmpFile);

        // Optionally validate the model
        if (model.validate()) {
            BasicLogger.debug("MPS-model ok!");
        } else {
            BasicLogger.debug("MPS-model problem!");
        }
        BasicLogger.debug(model);

        // The MPS format does not include a standard way to specify if the
        // model/problem is meant to be minimised or maximised. There is a convention
        // to include an OBJSENSE section where this would be specified, but this
        // is not a requirement. By default ojAlgo will minimise the problem.
        final Result solveResult = model.solve();

        // Print the result
        BasicLogger.debug("Solved => " + solveResult);
        // The solution variable values are returned in the order the columns/variables
        // were defined in the MPS-file.

        // Optionally you may explicitly call minimise() or maximise() rather than solve().
        final Result maximiseResult = model.maximise();
        final Result minimiseResult = model.minimise();

        BasicLogger.debug("Maximised => " + maximiseResult);
        BasicLogger.debug("Minimised => " + minimiseResult);

        // Internally MathProgSysModel contains an ExpressionsBasedModel. You may
        // extract that underlying model and continue working with it. ExpressionsBasedModel
        // is ojAlgo's main modelling "tool".
        final ExpressionsBasedModel underlying = model.getExpressionsBasedModel();

        // Among other things you get explicit access to model variables...
        BasicLogger.debug();
        BasicLogger.debug("=== Variables ===");
        for (final Variable var : underlying.getVariables()) {
            BasicLogger.debug(var);
        }

        // ...and expressions.
        BasicLogger.debug();
        BasicLogger.debug("=== Expressions ===");
        for (final Expression exp : underlying.getExpressions()) {
            BasicLogger.debug(exp);
        }
        BasicLogger.debug();

        // Alter the two inequalities to allow a slightly wider range
        underlying.getExpression("LIM1").upper(5.5); // Change from 5.0 to 5.5
        underlying.getExpression("LIM2").lower(9.5); // Change from 10.0 to 9.5
        BasicLogger.debug("Modified => " + underlying.minimise());
        // Now the solution is no longer integer valued (as it happened to be before),
        // but we can add that requirement to each of the variables...
        for (final Variable var : underlying.getVariables()) {
            var.integer(true);
        }
        // We get the old solution back
        BasicLogger.debug("Integer constrained => " + underlying.minimise());

    }

}
