# SAT-based feature model analysis in Java

Can an electric car configuration omit heating? In the supplied example, choosing an electric motor requires heating. The translator turns that rule into a logical implication. A SAT solver can then check whether the requested configuration satisfies all the rules together.

## Implementation and attribution

This submission builds on [Exercise 2](https://github.com/se-buw/fm4se-featuremodels) from [Formal Methods for Software Engineering](https://github.com/fm4se/exercises) at Bauhaus-Universität Weimar. The course provided the framework. Chowdhari Sai Suresh implemented the translation and analysis logic in the following two classes for this assignment.

- [FeatureModelTranslator](src/main/java/de/buw/fm4se/featuremodels/FeatureModelTranslator.java) traverses the feature tree and produces a propositional formula. It handles mandatory and optional children, OR and XOR groups, and cross-tree requirements and exclusions.
- [FeatureModelAnalyzer](src/main/java/de/buw/fm4se/featuremodels/FeatureModelAnalyzer.java) uses Limboole to check consistency, detect dead and mandatory features, and compare valid configurations across models.

The data model, example infrastructure, solver adapter and classroom test suite provide context for the submission. This portfolio extract preserves the original Java files and includes the Apache 2.0 license from the submission. Classroom links, grading automation, compiled executables and wrapper files are omitted.

**Scope:** The original preservation check needs separate review for models with different feature sets. For example, a new mandatory feature can make an old configuration fail the implication even when it could be extended with that feature. The consistency method also returns false after certain solver execution errors. Check the error output before interpreting a negative result.

## Build and verification

Use JDK 21 and a compatible Gradle installation (for example Gradle 8.7). From the repository directory run:

    gradle classes
    gradle testClasses

For the [JUnit tests](src/test/java/de/buw/fm4se/featuremodels), supply a trusted, platform-compatible Limboole executable at the path expected by [LimbooleExecutor](src/main/java/de/buw/fm4se/featuremodels/exec/LimbooleExecutor.java). On Windows this is lib/limboole.exe. On Linux it is lib/limboole-linux-amd64.exe with execute permission. Run in an isolated checkout because the executor replaces in.txt, out.txt and error.txt in its working directory.

    gradle test

The six test classes contain 23 test methods covering translation, consistency, dead features, mandatory features, product preservation and solver invocation. The source and test classes compiled locally with javac 21 and JUnit Jupiter API 5.12.1. The submitted Gradle configuration requests JUnit Jupiter 5.8.1. The translator was run against the car and inconsistent models. The archived Gradle reports dated 10 November 2025 record 23 passes across six test classes with no failures, errors or skips. The Java sources match the archived project after line-ending normalization. These are historical results. The solver-dependent suite was not rerun for this portfolio extract.
