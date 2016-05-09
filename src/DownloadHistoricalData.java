import java.util.Map.Entry;

import org.ojalgo.finance.FinanceUtils;
import org.ojalgo.finance.data.GoogleSymbol;
import org.ojalgo.finance.data.YahooSymbol;
import org.ojalgo.function.UnaryFunction;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.SampleSet;
import org.ojalgo.random.process.GeometricBrownianMotion;
import org.ojalgo.series.CalendarDateSeries;
import org.ojalgo.series.CoordinationSet;
import org.ojalgo.series.primitive.DataSeries;
import org.ojalgo.type.CalendarDateUnit;

public abstract class DownloadHistoricalData {

    public static void main(final String[] args) {

        final YahooSymbol tmpYahooAAPL = new YahooSymbol("AAPL", CalendarDateUnit.DAY);
        final GoogleSymbol tmpGoogleAAPL = new GoogleSymbol("AAPL", CalendarDateUnit.DAY);

        final CalendarDateSeries<Double> tmpYahooSeries = tmpYahooAAPL.getPriceSeries();
        final CalendarDateSeries<Double> tmpGoogleSeries = tmpGoogleAAPL.getPriceSeries();

        final CoordinationSet<Double> tmpUncoordinated = new CoordinationSet<>();
        tmpUncoordinated.put("Yahoo", tmpYahooSeries);
        tmpUncoordinated.put("Google", tmpGoogleSeries);

        BasicLogger.debug("Uncoordinated");
        for (final Entry<String, CalendarDateSeries<Double>> tmpEntry : tmpUncoordinated.entrySet()) {
            BasicLogger.debug("\tSeries: {} = {}", tmpEntry.getKey(), tmpEntry.getValue());
        }

        final CoordinationSet<Double> tmpCoordinated = tmpUncoordinated.prune(CalendarDateUnit.MONTH);

        BasicLogger.debug();
        BasicLogger.debug("Coordinated");
        for (final Entry<String, CalendarDateSeries<Double>> tmpEntry : tmpCoordinated.entrySet()) {
            BasicLogger.debug("\tSeries: {} = {}", tmpEntry.getKey(), tmpEntry.getValue());
        }

        final DataSeries tmpDataSeries = tmpCoordinated.get("Yahoo").getDataSeries().quotients().log().toDataSeries();
        tmpDataSeries.modify(new UnaryFunction<Double>() {

            public Double invoke(final Double arg) {
                return this.invoke(arg.doubleValue());
            }

            public double invoke(final double arg) {
                // TODO Auto-generated method stub
                return FinanceUtils.toAnnualReturnFromGrowthRate(arg, CalendarDateUnit.MONTH);
            }
        });
        final SampleSet tmpYahooSet = SampleSet.wrap(tmpDataSeries);

        final SampleSet tmpGoolgleSet = SampleSet.wrap(tmpCoordinated.get("Google").getDataSeries().log().differences());

        BasicLogger.debug();
        BasicLogger.debug("Sample statistics");
        BasicLogger.debug("Yahoo:  {}", tmpYahooSet);
        BasicLogger.debug("Google: {}", tmpGoolgleSet);
        BasicLogger.debug("Correlation: {}", tmpGoolgleSet.getCorrelation(tmpYahooSet));

        final double tmpSamplePeriod = CalendarDateUnit.YEAR.convert(tmpCoordinated.getResolution());

        final GeometricBrownianMotion tmpYahooProc = GeometricBrownianMotion.estimate(tmpCoordinated.get("Yahoo").getDataSeries(), tmpSamplePeriod);
        tmpYahooProc.setValue(1.0);
        final GeometricBrownianMotion tmpGoogleProc = GeometricBrownianMotion.estimate(tmpCoordinated.get("Google").getDataSeries(), tmpSamplePeriod);
        tmpGoogleProc.setValue(1.0);

        BasicLogger.debug();
        BasicLogger.debug("Sample statistics");
        BasicLogger.debug("Value:  {}", tmpYahooProc.getValue());
        BasicLogger.debug("Expected:  {}", tmpYahooProc.getExpected());
        BasicLogger.debug("Std Dev:  {}", tmpYahooProc.getStandardDeviation());
        BasicLogger.debug("Yahoo:  {}", tmpYahooProc.getDistribution(1.0));

    }

}
