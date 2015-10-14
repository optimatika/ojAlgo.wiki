import org.ojalgo.matrix.store.MatrixStore;
import org.ojalgo.matrix.store.PhysicalStore;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.random.Weibull;

public class InstantiatePhysicalStore {

    public static void main(final String[] args) {

        final PhysicalStore.Factory<Double, PrimitiveDenseStore> tmpFactory = PrimitiveDenseStore.FACTORY;

        final PrimitiveDenseStore tmpA = tmpFactory.makeEye(5000, 300);
        // A PrimitiveDenseStore is always a "full array". No smart data structures here...
        final PrimitiveDenseStore tmpB = tmpFactory.makeFilled(300, 2, new Weibull(5.0, 2.0));
        // The BasicMatrix and PhysicalStore factories are very similar. They both inherit a common interface.

        final MatrixStore<Double> tmpC = tmpB.multiplyLeft(tmpA).get();
        final MatrixStore<Double> tmpD = tmpA.multiply(tmpB);
        // When both matrices are PhysicalStore instances there is no major difference
        // between multiplying from the left and from the right.

        tmpA.set(1000, 19, 3.14);
        tmpA.set(10, 270, 2.18);
        // PhysicalStore instances are mutable - very mutable.
        // None of the methods defined in the PhysicalStore interface return matrices (of any type).
        // Most methods don't return anything at all... They just mutate the matrix.

        final PrimitiveDenseStore tmpE = tmpA.copy();
        final MatrixStore<Double> tmpF = tmpA.transpose();
        // If you need a copy to work with, you have to explicitly make that copy.

        final double[][] tmpData = new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 }, { 7.0, 8.0, 9.0 } };
        final PrimitiveDenseStore tmpH = tmpFactory.rows(tmpData);
        // A, perhaps, natural way to create a small matrix, but the arrays are copied.
        // Doing it this way is clumsy for larger matrices.
        // If you don't have to create that array - then don't.

        final PrimitiveDenseStore tmpI = tmpFactory.makeZero(500, 500);
        for (int j = 0; j < tmpI.countColumns(); j++) {
            for (int i = 0; i < tmpI.countRows(); i++) {
                tmpI.set(i, j, 100.0 * Math.min(i, j));
            }
        }
        // Doing this is, of course, no problem at all! In many cases it's what you should do.

        final MatrixStore<Double> tmpJ = tmpA.builder().right(tmpD).build();
        final MatrixStore<Double> tmpK = tmpJ.builder().row(1, 10, 100, 1000).build();
        // Once you have a MatrixStore instance you can build on it, logically.

        final MatrixStore<Double> tmpG = tmpA.builder().right(tmpD).row(1, 10, 100, 1000).build();
        // And of course you can do it in one movement. The matrices K and G are equal.

    }
}
