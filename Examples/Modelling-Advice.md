Advice on constructing mathematical programming models with ojAlgo 

### 1. Use ExpressionsBasedModel

Don't use the various solvers directly. [ExpressionsBasedModel](http://ojalgo.org/generated/org/ojalgo/optimisation/ExpressionsBasedModel.html) should always be your starting point. Be sure to read its documentation and have a look at [The Diet Problem](The-Diet-Problem) example.

### 2. Be as terse as possible (information-dense model entities)

Fewer variables and expressions is practically always better. Adding auxiliary variables and expressions may make the model easier to construct and/or to read, but most of the time it becomes harder to solve.

Model entities (variables and expressions) can contribute to the objective function and be constrained (at both ends) simultaneously - do not create separate expressions to define these properties.

In most cases it is not beneficial to model redundant constraints - don't routinely set both lower and upper limits on all expressions. In many cases you only need to limit expressions on one side (lower or upper).

Remember that variables are model entities just like expressions. Do not create single variable expressions. What ever properties you intend for that expression you can set on the variable directly.