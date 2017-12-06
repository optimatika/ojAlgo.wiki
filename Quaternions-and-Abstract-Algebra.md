The org.ojalgo.algebra package contain a collection of interfaces related to abstract algebra: [Group](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/algebra/Group.java), [Field](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/algebra/Field.java), [Ring](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/algebra/Ring.java), [VectorSpace](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/algebra/VectorSpace.java)... The definition of these concepts are very abstract, but they've been turned into Java interfaces that are actually used throughout ojAlgo. For instance the concept of multiplication is defined in the [Operation.Multiplication](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/algebra/Operation.java) interface. Any-/everything in ojAlgo that can be multiplied implements that interface.

In ojAlgo there is a [org.ojalgo.scalar.Quaternion](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/scalar/Quaternion.java) class that extends java.lang.Number and implements [org.ojalgo.scalar.Scalar](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/scalar/Scalar.java) which in turn extends a number of the interfaces from the org.ojalgo.algebra package. Quaternions are not widely used nor generally well understood. In ojAlgo they're tagging along as just another Scalar, and there is quite a lot of code that works with any Scalar...

## org.ojalgo.array

You can create 1-, 2- or N-dimensional, sparse or dense, arrays of Quaternion:s – and they can be arbitrarily large (using long indices). The ojAlgo array classes are quite feature rich, and all of it works with Quaternion:s. Have a look at [Working with arrays](https://github.com/optimatika/ojAlgo/wiki/Working-with-arrays) for some examples.

## org.ojalgo.function

There is a large set of implemented Quaternion valued functions [QuaternionFunction](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/function/QuaternionFunction.java) and [QuaternionAggregator](https://github.com/optimatika/ojAlgo/blob/master/src/org/ojalgo/function/aggregator/QuaternionAggregator.java).

## org.ojalgo.matrix

Anything you can do with matrices and vectors in ojAlgo, you can do with Quaternion elements. This includes calculating various matrix decompositions. Potentially you can do things like SVD:s or EvD:s using Quaternion elements.

The are most likely other/more parts of ojAlgo that can easily be extended to also work with Quaternion:s.

Be aware that Quaternion functionality is just "tagging along". Large parts of the code base was written for ComplexNumber and then generalised to work for any Scalar. The real number implementations are generally well tested, rational number and complex number implementations are somewhat tested, but there are typically no (few) tests that explicitly test quaternions.