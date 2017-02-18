import org.ojalgo.array.Array1D;
import org.ojalgo.array.Primitive64Array;
import org.ojalgo.function.PrimitiveFunction;
import org.ojalgo.random.Uniform;

public class ModifyArray {

    public static void main(final String[] args) {

        final Primitive64Array array = Primitive64Array.make(48);

        array.fillAll(new Uniform());

        array.modifyAll(PrimitiveFunction.POW.second(3.0));

        final Array1D<Double> tmpOneD = Array1D.PRIMITIVE64.makeFilled(45, null);

    }
}
