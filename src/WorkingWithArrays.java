import java.math.BigDecimal;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.array.*;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.Exponential;
import org.ojalgo.random.Normal;
import org.ojalgo.random.Uniform;
import org.ojalgo.scalar.ComplexNumber;
import org.ojalgo.scalar.Quaternion;
import org.ojalgo.scalar.RationalNumber;

/**
 * Demonstrate some basic array functionality.
 *
 * @author apete
 */
public class WorkingWithArrays {

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(WorkingWithArrays.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        // There are (currently) 8 dense array factories available in ojAlgo
        final DenseArray.Factory<BigDecimal> bigFactory = BigArray.FACTORY;
        final DenseArray.Factory<ComplexNumber> complexFactory = ComplexArray.FACTORY;
        final DenseArray.Factory<Double> direct32Factory = BufferArray.DIRECT32;
        final DenseArray.Factory<Double> primitive64Factory = Primitive64Array.FACTORY;
        final DenseArray.Factory<Quaternion> quaternionFactory = QuaternionArray.FACTORY;
        final DenseArray.Factory<RationalNumber> rationalFactory = RationalArray.FACTORY;

        // These can be used directly to instantiate plain/dense arrays
        final DenseArray<BigDecimal> bigArray = bigFactory.makeZero(512);
        final DenseArray<ComplexNumber> complexArray = complexFactory.makeFilled(512, new Normal());
        final DenseArray<Double> direct32Array = direct32Factory.makeFilled(512, new Uniform());
        final DenseArray<Double> direct64Array = direct32Factory.makeFilled(512, new Exponential());
        direct32Factory.copy(bigArray);
        direct32Factory.copy(complexArray);
        quaternionFactory.copy(direct32Array);
        rationalFactory.copy(direct64Array);

        ArrayAnyD.factory(complexFactory).makeZero(1_000, 1_000_000, 1_000_000_000, 3);
        Array2D.factory(direct32Factory).makeZero(1_000, 1_000);
        Array1D.factory(quaternionFactory).makeZero(1_000_000);
        SparseArray.factory(bigFactory, 1_000_000_000).make();
        NumberList.factory(rationalFactory).make();
        LongToNumberMap.factory(primitive64Factory).make();

    }
}
