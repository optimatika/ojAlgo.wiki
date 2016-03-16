# ojAlgo Changelog

Here's a changelog covering the latest 10 releases, as well as what's done so far towards the next upcoming release.

The main tasks that have been started and need to be finished before the next version can be released are:

# New iterative equation system solvers
# Performance improvements with the ConvexSolver largely realized by using the new iterative solvers. Current tests indicate a 25x speed improvement on a model of roughly 4k variables. With smaller models, < 100 variables, there's no significant difference between the old and new versions.
# A complete redesign of the BasicMatrix interface. There's lots of deprecations and some (immediately) api-breaking changes.

The CVS repository at [SourceForge](http://sourceforge.net/p/ojalgo/code/) contains unbroken history since 2003-04-16 (it's still used/updated) and all versions ever released have a tag/version in that repository. The naming convention for those tags have, however, changed over the years. Here's a table over tag names associted with the releases.

Release Version | CVS tag/version
----------------|----------------
1 | jar_1_0
2 | jar_2
3 - 31 | Version3, Version4, Version5 ... Version31
32 - | v32, v33, v34...

Do NOT use anything deprecated - it will be removed very soon! Most of what was deprecated at the time of the last release has already been removed. Removing something that was already deprecated is not mentioned in the changelog. If you're lagging behind and need to update over several versions it is recommended that you upgrade incrementally to each intermediate version (and finally to the latest snapshot).