import java.util.Map.Entry;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.finance.data.YahooSymbol;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.SampleSet;
import org.ojalgo.random.process.GeometricBrownianMotion;
import org.ojalgo.random.process.RandomProcess.SimulationResults;
import org.ojalgo.series.CalendarDateSeries;
import org.ojalgo.series.CoordinationSet;
import org.ojalgo.series.primitive.PrimitiveSeries;
import org.ojalgo.type.CalendarDateUnit;

public abstract class FinancialData {

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(FinancialData.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final YahooSymbol tmpAAPL = new YahooSymbol("AAPL", CalendarDateUnit.DAY);
        final YahooSymbol tmpGOOG = new YahooSymbol("GOOG", CalendarDateUnit.DAY);

        final CalendarDateSeries<Double> tmpSeriesAAPL = tmpAAPL.getPriceSeries();
        final CalendarDateSeries<Double> tmpSeriesGOOG = tmpGOOG.getPriceSeries();

        final CoordinationSet<Double> tmpUncoordinated = new CoordinationSet<>();
        tmpUncoordinated.put("Apple", tmpSeriesAAPL);
        tmpUncoordinated.put("Google", tmpSeriesGOOG);

        BasicLogger.debug("Downloaded daily data");
        for (final Entry<String, CalendarDateSeries<Double>> tmpEntry : tmpUncoordinated.entrySet()) {
            BasicLogger.debug("\tSeries: {} = {}", tmpEntry.getKey(), tmpEntry.getValue());
        }

        final CoordinationSet<Double> tmpCoordinated = tmpUncoordinated.prune(CalendarDateUnit.MONTH);

        BasicLogger.debug();
        BasicLogger.debug("Coordinated monthly data");
        for (final Entry<String, CalendarDateSeries<Double>> tmpEntry : tmpCoordinated.entrySet()) {
            BasicLogger.debug("\tSeries: {} = {}", tmpEntry.getKey(), tmpEntry.getValue());
        }

        final PrimitiveSeries tmpMonthlyDataAAPL = tmpCoordinated.get("Apple").asPrimitive();
        final PrimitiveSeries tmpMonthlyDataGoogle = tmpCoordinated.get("Google").asPrimitive();

        final SampleSet tmpYahooSet = SampleSet.wrap(tmpMonthlyDataAAPL.log().differences());
        final SampleSet tmpGoolgleSet = SampleSet.wrap(tmpMonthlyDataGoogle.log().differences());

        BasicLogger.debug();
        BasicLogger.debug("Sample statistics (logarithmic differences on monthly data)");
        BasicLogger.debug("\tApple:  {}", tmpYahooSet);
        BasicLogger.debug("\tGoogle: {}", tmpGoolgleSet);
        BasicLogger.debug("\tCorrelation: {}", tmpGoolgleSet.getCorrelation(tmpYahooSet));

        final GeometricBrownianMotion tmpAppleProcMonth = GeometricBrownianMotion.estimate(tmpMonthlyDataAAPL, 1.0);
        final GeometricBrownianMotion tmpGoogleProcMonth = GeometricBrownianMotion.estimate(tmpMonthlyDataGoogle, 1.0);
        tmpAppleProcMonth.setValue(1.0); // To normalize the current value
        tmpGoogleProcMonth.setValue(1.0);

        final double tmpYearsPerMonth = CalendarDateUnit.YEAR.convert(tmpCoordinated.getResolution());

        final GeometricBrownianMotion tmpAppleProcYear = GeometricBrownianMotion.estimate(tmpMonthlyDataAAPL, tmpYearsPerMonth);
        final GeometricBrownianMotion tmpGoogleProcYear = GeometricBrownianMotion.estimate(tmpMonthlyDataGoogle, tmpYearsPerMonth);
        tmpAppleProcYear.setValue(1.0); // To normalize the current value
        tmpGoogleProcYear.setValue(1.0);

        // Comparing the month and year based stochastic processes for AAPL

        BasicLogger.debug();
        BasicLogger.debug("    Apple \t Monthly proc \t\t\t Annual proc \t\t (6 months from now)");
        BasicLogger.debug("Expected: {} \t {}", tmpAppleProcMonth.getDistribution(6.0).getExpected(), tmpAppleProcYear.getDistribution(0.5).getExpected());
        BasicLogger.debug("StdDev:   {} \t {}", tmpAppleProcMonth.getDistribution(6.0).getStandardDeviation(),
                tmpAppleProcYear.getDistribution(0.5).getStandardDeviation());
        BasicLogger.debug("Var:      {} \t {}", tmpAppleProcMonth.getDistribution(6.0).getVariance(), tmpAppleProcYear.getDistribution(0.5).getVariance());

        // Comparing the annualized stochastic processes for AAPL and GOOG

        BasicLogger.debug();
        BasicLogger.debug(" \t\t\t Apple \t\t\t\t\t Google");
        BasicLogger.debug("Current:  {} \t\t\t\t\t {}", tmpAppleProcYear.getValue(), tmpGoogleProcYear.getValue());
        // getExpected() is a shortcut to getDistribution(1.0).getExpected()
        BasicLogger.debug("Expected: {} \t {}", tmpAppleProcYear.getExpected(), tmpGoogleProcYear.getExpected());
        // getStandardDeviation() is a shortcut to getDistribution(1.0).getStandardDeviation()
        BasicLogger.debug("StdDev:   {} \t {}", tmpAppleProcYear.getStandardDeviation(), tmpGoogleProcYear.getStandardDeviation());
        // getVariance() is a shortcut to getDistribution(1.0).getVariance()
        BasicLogger.debug("Var:      {} \t {}", tmpAppleProcYear.getVariance(), tmpGoogleProcYear.getVariance());

        final SimulationResults tmpSimResults = tmpGoogleProcYear.simulate(1000, 12, tmpYearsPerMonth);
        BasicLogger.debug();
        BasicLogger.debug("Simulate future Google");
        BasicLogger.debug("Simulated sample set:  {}", tmpSimResults.getSampleSet(11));

    }

}
