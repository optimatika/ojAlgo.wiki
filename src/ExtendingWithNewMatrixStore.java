import static org.ojalgo.constant.PrimitiveMath.*;

import org.ojalgo.OjAlgoUtils;
import org.ojalgo.matrix.decomposition.QR;
import org.ojalgo.matrix.store.ElementsConsumer;
import org.ojalgo.matrix.store.MatrixStore;
import org.ojalgo.matrix.store.PhysicalStore;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.random.Normal;
import org.ojalgo.type.Stopwatch;

/*
 * Copyright 1997-2017 Optimatika (www.optimatika.se)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

public class ExtendingWithNewMatrixStore {

    /**
     * In addition to the required 4 methods, you probably should also implement these.
     */
    static class BetterPerformingEye extends MostBasicEye {

        public BetterPerformingEye(final long rowsCount, final long columnsCount) {
            super(rowsCount, columnsCount);
        }

        /**
         * For a primitive valued implementation, at least, you should implement this method
         */
        public double doubleValue(final long row, final long col) {
            return row == col ? ONE : ZERO;
        }

        /**
         * May allow the standard matrix multiplication code to exploit structure, certainly possible here.
         */
        public int firstInColumn(final int col) {
            return Math.min(col, (int) this.countRows());
        }

        /**
         * @see #firstInColumn(int)
         */
        public int firstInRow(final int row) {
            return Math.min(row, (int) this.countColumns());
        }

        /**
         * @see #firstInColumn(int)
         */
        public int limitOfColumn(final int col) {
            return Math.min(col + 1, (int) this.countRows());
        }

        /**
         * @see #firstInColumn(int)
         */
        public int limitOfRow(final int row) {
            return Math.min(row + 1, (int) this.countColumns());
        }

        /**
         * Custom/optimised copy functionality.
         */
        public void supplyTo(final ElementsConsumer<Double> receiver) {
            receiver.reset();
            receiver.fillDiagonal(ONE);
        }

    }

    /**
     * There are only 4 methods you have to implement in a custom MatrixStore, but there's a whole lot you can
     * to with that implementation. It's fully functional!
     */
    static class MostBasicEye implements MatrixStore<Double> {

        private final long myColumnsCount;
        private final long myRowsCount;

        public MostBasicEye(final long rowsCount, final long columnsCount) {
            super();
            myRowsCount = rowsCount;
            myColumnsCount = columnsCount;
        }

        public long countColumns() {
            return myColumnsCount;
        }

        public long countRows() {
            return myRowsCount;
        }

        public Double get(final long row, final long col) {
            return row == col ? ONE : ZERO;
        }

        public PhysicalStore.Factory<Double, PrimitiveDenseStore> physical() {
            return PrimitiveDenseStore.FACTORY;
        }

    }

    private static final int DIM = 2000;

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(ExtendingWithNewMatrixStore.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final MatrixStore<Double> mostBasicEye = new MostBasicEye(DIM + DIM, DIM);
        final MatrixStore<Double> identityAndZero = MatrixStore.PRIMITIVE.makeIdentity(DIM).below(DIM).get();
        final MatrixStore<Double> betterPerformingEye = new BetterPerformingEye(DIM + DIM, DIM);

        final Stopwatch stopwatch = new Stopwatch();

        BasicLogger.debug();
        BasicLogger.debug("Compare multiplication");

        final PhysicalStore<Double> right = PrimitiveDenseStore.FACTORY.makeFilled(DIM, DIM, new Normal());
        final PhysicalStore<Double> product = PrimitiveDenseStore.FACTORY.makeZero(DIM + DIM, DIM);

        stopwatch.reset();
        product.fillByMultiplying(mostBasicEye, right);
        BasicLogger.debug("MostBasicEye multiplied in {}", stopwatch.stop());

        stopwatch.reset();
        product.fillByMultiplying(identityAndZero, right);
        BasicLogger.debug("Built-in ojAlgo multiplied in {}", stopwatch.stop());

        stopwatch.reset();
        product.fillByMultiplying(betterPerformingEye, right);
        BasicLogger.debug("BetterPerformingEye multiplied in {}", stopwatch.stop());

        BasicLogger.debug();
        BasicLogger.debug("Compare QR decomposition");

        final QR<Double> decompQR = QR.PRIMITIVE.make(mostBasicEye);

        stopwatch.reset();
        decompQR.compute(mostBasicEye);
        BasicLogger.debug("MostBasicEye decomposed in {}", stopwatch.stop());

        stopwatch.reset();
        decompQR.compute(identityAndZero);
        BasicLogger.debug("Built-in ojAlgo decomposed in {}", stopwatch.stop());

        stopwatch.reset();
        decompQR.compute(betterPerformingEye);
        BasicLogger.debug("BetterPerformingEye decomposed in {}", stopwatch.stop());

        // Actually decomposing should take exactly the same time for the 3 alternatives.
        // ...and the input is already in the decomposed form.
        // The time difference is the time it takes to copy the input matrix
        // to the decomposer's internal storage.

    }

}
