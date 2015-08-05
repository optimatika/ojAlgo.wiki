### Performance: Java Matrix Benchmark / EJML
The author of EJML benchmark his library against several other libraries. ojAlgo is one of them.

What I did:

2015-07-03

1. Downloaded the test code and third party libraries from <http://code.google.com/p/java-matrix-benchmark/source/checkout>
2. Updated all libraries to their latest released versions
3. Ran the tests (takes about 2 weeks) and generated the charts.

*** It appears something went wrong with Parallel Colt. Will try to figure out what, and then possibly rerun that part of the benchmark. ***  

Hardware & JVM: MacPro, 2 x 2.26 GHz Quad-Core Intel Xeon, 12 GB 1066 MHz DDR3, OS X 10.9.4 (64-bit kernel), JVM 1.8.0_45-b14 64-bit

Library | Version | Comment
----------------|----------------|----------------
Colt | 1.2.0 |
Commons Math | 3.5 |
EJML | 0.27 |
JAMA | 1.0.3 |
jBLAS | 1.2.4 | Not pure Java - uses native code.
la4j | 0.5.5 |
MTJ | 1.0.3 | Configured to run pure Java code.
MTJ-N | 1.0.3 | Configured to use native code. In this case Apple's vecLib framework - it is very fast. Running MTJ on a Linux box with some generally available native code library will NOT give you the same performance. It'll probably performance more like jBLAS.
ojAlgo | 38.1 |
Parallel Colt | 0.10.1 | A class path problem prevented Parallel Colt from functioning properly. Three different jars contain the exact same class (package and name) but with different sets of methods. The benchmark loads the "incorrect" alternative and therefore cannot execute several (most) of the benchmark cases.
UJMP | 0.2.5 | UJMP is a kind of a meta library. It has optional dependecies on many other libraries. Potentially it could always be as fast as the fastest library, but achieving that would require complex configuration and/or execution logic. On the other hand it's been a while since UJMP released a new version (other than maven snapshot builds).




For each operation there are two charts. One that shows the absolute operation timings for each library and matrix size - to the left - and one that shows relative performance - to the right. The fastest library, for each operation at each matrix size, has relative performance 1.0. A library that performs a specific operation for a specific matrix size, half as fast has the fastest library has relative performance 0.5...

In the charts to the left; a "lower" curve is better as it means less time. In the charts to the right it's better to be "above" as it means higher speed.

In either chart it is no good if a library has no value for the largest matrices. It means the calculations failed. Probably because the implementation is too slow and/or consumes too much memory. None of the tested libraries could do a singular values decomposition for a 10 000 x 10 000 matrix within the benchmark's time limit.

For heavy operations on large matrices using high quality native code (optimised for the specific hardware) will improve performance. With simpler operations (regardless of matrix size) or small matrices (regardless of operation) there is nothing to gain buy calling native code. Actually the benchmark includes some libraries using native code. I just didn't publish the results here. If you download the full/raw benchmark results mentioned above they include results for libraries using native code. When everything is to native code's advantage it can easily be 10x faster.