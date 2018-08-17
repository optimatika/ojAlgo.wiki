import org.ojalgo.OjAlgoUtils;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation.Result;
import org.ojalgo.optimisation.Variable;

public class TheMcNuggetsChallenge {

    public static void main(String[] args) {
        
        BasicLogger.debug();
        BasicLogger.debug(TheMcNuggetsChallenge.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable numberOfPack6 = model.addVariable("#6-packs").lower(0).integer(true);
        Variable numberOfPack9 = model.addVariable("#9-packs").lower(0).integer(true);
        Variable numberOfPack20 = model.addVariable("#20-packs").lower(0).integer(true);

        Expression totalNuggetsOrdered = model.addExpression().weight(1);
        totalNuggetsOrdered.set(numberOfPack6, 6);
        totalNuggetsOrdered.set(numberOfPack9, 9);
        totalNuggetsOrdered.set(numberOfPack20, 20);

        for (int i = 100; i > 0; i--) {
            totalNuggetsOrdered.upper(i);
            Result result = model.maximise();

            if (Math.round(result.getValue()) < i) {
                BasicLogger.debug("Not possible to order {} nuggets", i);
                break;
            } else {
                BasicLogger.debug(result);
            }
        }
    }

}
