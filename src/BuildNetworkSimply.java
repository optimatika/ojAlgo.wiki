import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.ojalgo.ann.ANN;
import org.ojalgo.ann.ArtificialNeuralNetwork;
import org.ojalgo.ann.NetworkBuilder;
import org.ojalgo.array.ArrayAnyD;
import org.ojalgo.constant.PrimitiveMath;
import org.ojalgo.function.PrimitiveFunction;
import org.ojalgo.matrix.store.PrimitiveDenseStore;
import org.ojalgo.netio.BasicLogger;
import org.ojalgo.netio.IDX;
import org.ojalgo.structure.MatrixView;

/*
 * Copyright 1997-2018 Optimatika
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

public class BuildNetworkSimply {

    public static final String OUTPUT_TEST_IMAGES = "./data/images/test/";
    public static final String OUTPUT_TRAINING_IMAGES = "./data/images/training/";
    public static final String TEST_IMAGES = "/Users/apete/Developer/optimatika_ws/mnist-reader/data/t10k-images-idx3-ubyte";
    public static final String TEST_LABELS = "/Users/apete/Developer/optimatika_ws/mnist-reader/data/t10k-labels-idx1-ubyte";
    public static final String TRAINING_IMAGES = "/Users/apete/Developer/optimatika_ws/mnist-reader/data/train-images-idx3-ubyte";
    public static final String TRAINING_LABELS = "/Users/apete/Developer/optimatika_ws/mnist-reader/data/train-labels-idx1-ubyte";

    public static void main(final String[] args) throws IOException {

        boolean generateImages = false;
        int numberToPrint = 10;

        NetworkBuilder builder = ArtificialNeuralNetwork.builder(28 * 28, 100, 10);

        builder.activators(ANN.Activator.SIGMOID, ANN.Activator.SOFTMAX).error(ANN.Error.CROSS_ENTROPY).randomise().rate(0.05);

        ArrayAnyD<Double> traininngLabels = IDX.parse(TRAINING_LABELS);
        ArrayAnyD<Double> traininngImages = IDX.parse(TRAINING_IMAGES);
        traininngImages.modifyAll(PrimitiveFunction.DIVIDE.second(255));

        PrimitiveDenseStore input = PrimitiveDenseStore.FACTORY.makeZero(28, 28);
        PrimitiveDenseStore output = PrimitiveDenseStore.FACTORY.makeZero(10, 1);

        for (int l = 0; l < 10; l++) {
            for (MatrixView<Double> imageData : traininngImages.matrices()) {
                long imageIndex = imageData.index();

                input.fillMatching(imageData);

                long digitIndex = traininngLabels.longValue(imageIndex);
                output.fillAll(PrimitiveMath.ZERO);
                output.set(digitIndex, PrimitiveMath.ONE);

                builder.train(input, output);

                if (generateImages) {
                    BuildNetworkSimply.generateImage(imageData, digitIndex, OUTPUT_TRAINING_IMAGES);
                }
            }
        }

        
        ArtificialNeuralNetwork network = builder.get();

        ArrayAnyD<Double> testLabels = IDX.parse(TEST_LABELS);
        ArrayAnyD<Double> testImages = IDX.parse(TEST_IMAGES);
        testImages.modifyAll(PrimitiveFunction.DIVIDE.second(255));

        int right = 0;
        int wrong = 0;

        for (MatrixView<Double> imageData : testImages.matrices()) {
            long imageIndex = imageData.index();

            input.fillMatching(imageData);
            network.invoke(input).supplyTo(output);

            long expected = testLabels.longValue(imageIndex);
            long actual = output.indexOfLargest();

            if (imageIndex < numberToPrint) {
                BasicLogger.debug("");
                BasicLogger.debug("Image {}: {} <=> {}", imageIndex, expected, actual);
                IDX.print(input, BasicLogger.DEBUG, true, 1.0);
            }

            if (actual == expected) {
                right++;
            } else {
                wrong++;
            }

            if (generateImages) {
                BuildNetworkSimply.generateImage(imageData, expected, OUTPUT_TEST_IMAGES);
            }
        }

        BasicLogger.debug("");
        BasicLogger.debug("=========================================================");
        BasicLogger.debug("Error rate: {}", (double) wrong / (double) (right + wrong));
    }

    private static void generateImage(MatrixView<Double> imageData, long imageLabel, String directoryPath) throws IOException {

        int numberOfRows = (int) imageData.countRows();
        int numberOfColumns = (int) imageData.countColumns();

        BufferedImage image = new BufferedImage(numberOfRows, numberOfColumns, BufferedImage.TYPE_INT_ARGB);

        for (int i = 0; i < imageData.countRows(); i++) {
            for (int j = 0; j < imageData.countColumns(); j++) {
                // The colours are stored inverted in the idx files (255 means "ink"
                // and 0 means "no ink". In computer graphics 255 usually means "white"
                // and 0 "black".)
                int gray = (int) (255.0 * (1.0 - imageData.doubleValue(i, j)));
                int rgb = 0xFF000000 | (gray << 16) | (gray << 8) | gray;
                image.setRGB(i, j, rgb);
            }
        }

        String fullPathAndName = directoryPath + (100000 + imageData.index()) + "_" + imageLabel + ".png";
        File outputfile = new File(fullPathAndName);

        ImageIO.write(image, "png", outputfile);
    }

}
