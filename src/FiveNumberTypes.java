import java.io.File;
import java.math.BigDecimal;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.array.*;
import org.ojalgo.function.BigFunction;
import org.ojalgo.function.ComplexFunction;
import org.ojalgo.function.FunctionSet;
import org.ojalgo.function.PrimitiveFunction;
import org.ojalgo.function.QuaternionFunction;
import org.ojalgo.function.RationalFunction;
import org.ojalgo.function.aggregator.AggregatorFunction;
import org.ojalgo.function.aggregator.AggregatorSet;
import org.ojalgo.function.aggregator.BigAggregator;
import org.ojalgo.function.aggregator.ComplexAggregator;
import org.ojalgo.function.aggregator.PrimitiveAggregator;
import org.ojalgo.function.aggregator.QuaternionAggregator;
import org.ojalgo.function.aggregator.RationalAggregator;
import org.ojalgo.machine.JavaType;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.Uniform;
import org.ojalgo.scalar.BigScalar;
import org.ojalgo.scalar.ComplexNumber;
import org.ojalgo.scalar.PrimitiveScalar;
import org.ojalgo.scalar.Quaternion;
import org.ojalgo.scalar.RationalNumber;
import org.ojalgo.scalar.Scalar;

public class FiveNumberTypes {

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(FiveNumberTypes.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final BasicArray<BigDecimal> tmpBigArray = BigArray.make(500);
        final BasicArray<ComplexNumber> tmpComplexArray = ComplexArray.make(500);
        final BasicArray<Double> tmpPrimitiveArray = Primitive64Array.make(500);
        final BasicArray<Quaternion> tmpQuaternionArray = QuaternionArray.make(500);
        final BasicArray<RationalNumber> tmpRationalArray = RationalArray.make(500);

        final FunctionSet<BigDecimal> tmpBigFunctionSet = BigFunction.getSet();
        final FunctionSet<ComplexNumber> tmpComplexFunctionSet = ComplexFunction.getSet();
        final FunctionSet<Double> tmpPrimitiveFunctionSet = PrimitiveFunction.getSet();
        final FunctionSet<Quaternion> tmpQuaternionFunctionSet = QuaternionFunction.getSet();
        final FunctionSet<RationalNumber> tmpRationalFunctionSet = RationalFunction.getSet();

        final AggregatorSet<BigDecimal> tmpBigAggregatorCollection = BigAggregator.getSet();
        final AggregatorSet<ComplexNumber> tmpComplexAggregatorCollection = ComplexAggregator.getSet();
        final AggregatorSet<Double> tmpPrimitiveAggregatorCollection = PrimitiveAggregator.getSet();
        final AggregatorSet<Quaternion> tmpQuaternionAggregatorCollection = QuaternionAggregator.getSet();
        final AggregatorSet<RationalNumber> tmpRationalAggregatorCollection = RationalAggregator.getSet();

        final Scalar.Factory<BigDecimal> tmpBigScalarFactory = BigScalar.FACTORY;
        final Scalar.Factory<ComplexNumber> tmpComplexNumberFactory = ComplexNumber.FACTORY;
        final Scalar.Factory<Double> tmpPrimitiveScalarFactory = PrimitiveScalar.FACTORY;
        final Scalar.Factory<Quaternion> tmpQuaternionFactory = Quaternion.FACTORY;
        final Scalar.Factory<RationalNumber> tmpRationalNumberFactory = RationalNumber.FACTORY;
        final long count = 5000;

        final BasicArray<Double> tmpPrimitiveSparse = SparseArray.factory(Primitive64Array.FACTORY, count).make();

        //        final BasicArray<Double> tmpSegmentedDense = Primitive64Array.FACTORY.makeSegmented((long) 50000);
        //        final BasicArray<Double> tmpSegmentedSparse = BasicArray.PRIMITIVE.makeSegmented((long) 500000);

        final BasicArray<Double> tmpBuffer = BufferArray.make(500);
        //   final BasicArray<Double> tmpOffHeap = OffHeapArray.make(500);

        final long tmpCount = 32L * 1024L * 1024L;

        final File tmpFile = new File("MyDemo.array");

        final long tmpMemory = OjAlgoUtils.ENVIRONMENT.memory;
        final long tmpMaxCount = (long) Math.sqrt(tmpMemory / JavaType.DOUBLE.memory());

        final Array2D<Double> tmpArray1 = BufferArray.make(tmpFile, tmpMaxCount, tmpMaxCount);
        final Array2D<Double> tmpArray2 = BufferArray.make(tmpFile, tmpMaxCount, tmpMaxCount);

        tmpArray1.fillAll(0.0);

        final long tmpIndex = Uniform.randomInteger(tmpMaxCount);

        BasicLogger.debug("Element at row {}, column {} before = {}", tmpIndex, tmpIndex, tmpArray2.doubleValue(tmpIndex, tmpIndex));

        tmpArray1.fillRow(tmpIndex, 0L, Math.PI);

        final AggregatorFunction<Double> tmpCardinality = PrimitiveAggregator.getSet().cardinality();
        tmpArray2.visitColumn(0L, tmpIndex, tmpCardinality);
        BasicLogger.debug("Number of nonzero elements in column {} = {}", tmpIndex, tmpCardinality.intValue());

        BasicLogger.debug("Element at row {}, column {} after = {}", tmpIndex, tmpIndex, tmpArray2.doubleValue(tmpIndex, tmpIndex));
    }

}
