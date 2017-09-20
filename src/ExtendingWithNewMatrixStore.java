import static org.ojalgo.constant.PrimitiveMath.*;

import org.ojalgo.OjAlgoUtils;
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

    static class BetterPerformingEye extends MostBasicEye {

        public BetterPerformingEye(final long rowsCount, final long columnsCount) {
            super(rowsCount, columnsCount);
        }

        public int firstInColumn(final int col) {
            return Math.min(col, (int) this.countRows());
        }

        public int firstInRow(final int row) {
            return Math.min(row, (int) this.countColumns());
        }

        public int limitOfColumn(final int col) {
            return Math.min(col + 1, (int) this.countRows());
        }

        public int limitOfRow(final int row) {
            return Math.min(row + 1, (int) this.countColumns());
        }

        public void supplyTo(final ElementsConsumer<Double> receiver) {

            receiver.reset();

            receiver.fillDiagonal(ONE);
        }

    }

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

        public double doubleValue(final long row, final long col) {
            return row == col ? ONE : ZERO;
        }

        public Double get(final long row, final long col) {
            return this.doubleValue(row, col);
        }

        public PhysicalStore.Factory<Double, PrimitiveDenseStore> physical() {
            return PrimitiveDenseStore.FACTORY;
        }

    }

    public static void main(final String[] args) {

        BasicLogger.debug();
        BasicLogger.debug(ExtendingWithNewMatrixStore.class.getSimpleName());
        BasicLogger.debug(OjAlgoUtils.getTitle());
        BasicLogger.debug(OjAlgoUtils.getDate());
        BasicLogger.debug();

        final MatrixStore<Double> mostBasicEye = new MostBasicEye(2000, 1000);

        final MatrixStore<Double> identityStore = MatrixStore.PRIMITIVE.makeIdentity(1000).below(1000).get();

        final MatrixStore<Double> betterPerformingEye = new BetterPerformingEye(2000, 1000);

        final PhysicalStore<Double> right = PrimitiveDenseStore.FACTORY.makeFilled(1000, 1000, new Normal());
        PhysicalStore<Double> product = PrimitiveDenseStore.FACTORY.makeZero(2000, 1000);

        final Stopwatch stopwatch = new Stopwatch();

        stopwatch.reset();
        product.fillByMultiplying(mostBasicEye, right);
        BasicLogger.debug("MostBasicEye multiplied in {}", stopwatch.stop());

        stopwatch.reset();
        product.fillByMultiplying(identityStore, right);
        BasicLogger.debug("Built-in ojAlgo multiplied in {}", stopwatch.stop());

        stopwatch.reset();
        product.fillByMultiplying(betterPerformingEye, right);
        BasicLogger.debug("BetterPerformingEye multiplied in {}", stopwatch.stop());

        stopwatch.reset();
        product = mostBasicEye.copy();
        BasicLogger.debug("MostBasicEye copied in {}", stopwatch.stop());

        stopwatch.reset();
        product = identityStore.copy();
        BasicLogger.debug("Built-in ojAlgo copied in {}", stopwatch.stop());

        stopwatch.reset();
        product = betterPerformingEye.copy();
        BasicLogger.debug("BetterPerformingEye copied in {}", stopwatch.stop());

    }

}
