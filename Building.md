There are two different/parallel ways to build ojAlgo, an Ant script and a Maven configuration. They have different requirements and produce slightly different results.

ojAlgo has zero dependencies (other than JUnit for the unit tests) and there are absolutely no tricks involved in compiling the code. You don't really need a build system to build ojAlgo...

## Maven

Maven is used to build (and upload) the artefacts available at The Central Repository. The actual uploading happens in the deploy life cycle phase - this is not for you!

All you should do is:
```
mvn clean package
```
Apart from the plugins and configurations related to uploading artefacts, the pom is the simplest possible.

## Ant

The Ant script is very old. It has been used for years (decades) to package the SourceForge downloads. It is still used for this. In other words the Maven artefacts and the downloads at SourceForge are not the same.

In addition there are some "secrets" you need to know in order to execute the script:

1. You need to have all modules from the SourceForge CVS repository checked out and available on your disk (there are 8 of them).
2. In the build.properties file there are a collection of variables named alias.* These should be set to match what you named the modules/projects when you checked them out from CVS.
3. You also have to set dist.doc.alias and dist.doc.dir. Together they make out the path to where the generated javadoc ends up.

I think that's all, but if I were you; I simply wouldn't bother with the Ant script.

### Unit Tests

ojAlgo uses JUnit. The tests are not executed as part of the builds. There is a [separate page](Running-the-JUnit-tests) with some info about the tests and instructions on how to execute them.
