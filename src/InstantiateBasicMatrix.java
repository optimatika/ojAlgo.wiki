import org.ojalgo.matrix.BasicMatrix;
import org.ojalgo.matrix.BasicMatrix.Builder;
import org.ojalgo.matrix.BasicMatrix.Factory;
import org.ojalgo.matrix.PrimitiveMatrix;
import org.ojalgo.random.Weibull;

public class InstantiateBasicMatrix {

    public static void main(final String[] args) {

        final Factory<PrimitiveMatrix> tmpFactory = PrimitiveMatrix.FACTORY;
        // A MatrixFactory has 13 different methods that return BasicMatrix instances.

        final PrimitiveMatrix tmpA = tmpFactory.makeEye(5000, 300);
        // Internally this creates an "eye-structure" - not a large array...
        final PrimitiveMatrix tmpB = tmpFactory.makeFilled(300, 2, new Weibull(5.0, 2.0));
        // When you create a matrix with random elements you can specify their distribution.

        final PrimitiveMatrix tmpC = tmpB.multiplyLeft(tmpA);
        final PrimitiveMatrix tmpD = tmpA.multiply(tmpB);
        final Builder<PrimitiveMatrix> tmpBuilder1 = tmpA.copyToBuilder();

        tmpBuilder1.add(1000, 19, (Number) 3.14);
        // ojAlgo differentiates between multiplying from the left and from the right.
        // The matrices C and D will be equal, but the code executed to calculate them are different.
        // The second alternative, resulting in D, will be MUCH faster!

        final PrimitiveMatrix tmpE = tmpBuilder1.build();
        final Builder<PrimitiveMatrix> tmpBuilder2 = tmpE.copyToBuilder();

        tmpBuilder2.add(10, 270, (Number) 2.18);
        final PrimitiveMatrix tmpF = tmpBuilder2.build();
        // The BasicMatrix interface does not specify a set-method for matrix elements.
        // BasicMatrix instances are immutable.
        // The add(...) method should only be used to modify a small number of elements.

        // Don't do this!!!
        PrimitiveMatrix tmpG = tmpFactory.makeZero(500, 500);
        for (int j = 0; j < tmpG.countColumns(); j++) {
            for (int i = 0; i < tmpG.countRows(); i++) {
                final int row = i;
                final int col = j;
                final Builder<PrimitiveMatrix> tmpBuilder3 = tmpG.copyToBuilder();

                tmpBuilder3.add(row, col, (Number) (100.0 * Math.min(i, j)));
                tmpG = tmpBuilder3.build();
                // Note that add(..) actually adds the specified value to whatever is already there.
                // In this case that, kind of, works since the base matrix is all zeros.
                // Completely populating a matrix this way is a really bad idea!
            }
        }
        // Don't do this!!!

        final double[][] tmpData = new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 }, { 7.0, 8.0, 9.0 } };
        final PrimitiveMatrix tmpH = tmpFactory.rows(tmpData);
        // A, perhaps, natural way to create a small matrix, but the arrays are copied.
        // You do not want to create that array just as an intermediate step towards populating your matrix.
        // Doing it this way is clumsy for larger matrices.

        final BasicMatrix.Builder<PrimitiveMatrix> tmpBuilder = tmpFactory.getBuilder(500, 500);
        // If you want to individually set many/all elements of a larger matrix you should use the builder.
        for (int j = 0; j < 500; j++) {
            for (int i = 0; i < 500; i++) {
                tmpBuilder.set(i, j, 100.0 * Math.min(i, j));
            }
        }
        final PrimitiveMatrix tmpI = tmpBuilder.build();
        // Now you've seen 4 of the 13 MatrixFactory methods...

        final PrimitiveMatrix tmpJ = tmpA.mergeRows(tmpD);
        final PrimitiveMatrix tmpK = tmpJ.selectRows(1, 10, 100, 1000);
        // Sometimes it's practical to only use the factory/builder to create parts of the final matrix.

    }
}
