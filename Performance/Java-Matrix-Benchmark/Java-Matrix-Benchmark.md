![Summary Performance (pure Java only)](http://www.ojalgo.org/generated/ejml/summary_size.png)

The author of EJML benchmark his library against several other libraries. ojAlgo is one of them. What I did (2015-07-03):

1. Downloaded the test code and third party libraries from <http://code.google.com/p/java-matrix-benchmark/source/checkout>
2. Updated all libraries to their latest released versions
3. Ran the tests (takes about 2 weeks) and generated the charts.

### Tested Libraries

Library | Version | Comment
----------------|----------------|----------------
[Colt](https://dst.lbl.gov/ACSSoftware/colt/) | 1.2.0 |
[Commons&nbsp;Math](http://commons.apache.org/proper/commons-math/) | 3.5 |
[EJML](http://ejml.org/wiki/index.php?title=Main_Page) | 0.27 |
[JAMA](http://math.nist.gov/javanumerics/jama/) | 1.0.3 |
[la4j](http://la4j.org) | 0.5.5 |
[MTJ](https://github.com/fommil/matrix-toolkits-java) | 1.0.3 | Configured to run pure Java code.
[ojAlgo](http://ojalgo.org) | 38.1 |
[Parallel&nbsp;Colt](https://sites.google.com/site/piotrwendykier/software/parallelcolt) | 0.10.1 | A classpath problem prevented Parallel Colt from functioning properly. Three different jars contain the exact same class (package and name) but with different sets of methods. The benchmark loads the "incorrect" alternative and therefore cannot execute several (most) of the benchmark cases. In terms of practical results Parallel Colt cannot be included in this comparison. Therefore it has been removed from the summary chart above.
[UJMP](https://ujmp.org) | 0.2.5 | UJMP is a kind of a meta library. It has optional dependecies on many other libraries. Potentially it could always be as fast as the fastest library, but achieving that would require complex configuration and/or execution logic. Further it's been a while since UJMP released a new version (other than maven snapshot builds).

#### Native Code Libraries

This is a **Java** linear algebra benchmark, but it contains 2 libraries using native code. These are included in the benchmark calculations but excluded from the main chart generation (presenting the results). For each specific operation (test case) an additional chart including the native code libraries have been generated. (It's quite interesting to see how pure Java compares to native code.)

Library | Version | Comment
----------------|----------------|----------------
[jBLAS](http://jblas.org) | 1.2.4 | 
[MTJ-N](https://github.com/fommil/matrix-toolkits-java) | 1.0.3 | MTJ configured to use native code. In this case Apple's vecLib framework - it is very fast. Running MTJ on a Linux box with some generally available native code library will NOT give you the same performance. It'll probably performance more like jBLAS.

### Hardware & JVM

MacPro, 2 x 2.26 GHz Quad-Core Intel Xeon, 12 GB 1066 MHz DDR3, OS X 10.10.4 (64-bit kernel), JVM 1.8.0_45-b14 64-bit

### Benchmark Cases

See the sidebar menu...

### Chart Explanations

For each operation there are two charts. One that shows the absolute operation timings for each library and matrix size, and one that shows relative performance. The fastest library, for each operation at each matrix size, has relative performance 1.0. A library that performs a specific operation for a specific matrix size, half as fast has the fastest library has relative performance 0.5...

In the absolute time charts; a "lower" curve is better as it means less time. In the relative performance charts it's better to be "above" as it means greater speed.

In either chart it is no good if a library is missing values. If the curve for a specific library is not drawn at all it means that function is not supported or has a problem. If only the last points (representing the largest matrices) are missing the implementation is too slow and/or consumes too much memory. None of the tested libraries could do a singular values decomposition for a 10 000 x 10 000 matrix within the benchmark's time/memory limit.

Each of these 2 charts can be drawn with or excluding the libraries using native code - resulting in 4 different charts. Here we show the relative performance chart excluding the native libraries and the absolute time chart including the native libraries.