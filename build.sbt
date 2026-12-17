val scala3Version = "3.9.0"

lazy val root = project
  .in(file("."))
  .settings(
    name := "Crownfall",
    version := "0.8.0",

    scalaVersion := scala3Version,

    Test / parallelExecution := false,

    libraryDependencies += "org.scalactic" %% "scalactic" % "3.2.20",
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.20" % "test",
    libraryDependencies += "com.tngtech.archunit" % "archunit" % "1.5.1" % Test,
    libraryDependencies += "org.scalafx" %% "scalafx" % "23.0.1-R34",
    libraryDependencies += "org.scalamock" %% "scalamock-scalatest" % "7.6.3" % Test,
    libraryDependencies += "net.codingwell" %% "scala-guice" % "7.0.0",

    // Game entry point
    Compile / mainClass := Some("crownfall.hello"),

    // Name of the executable JAR file
    assembly / assemblyJarName := "crownfall.jar",

    // Entry point for the JAR file
    assembly / mainClass := Some("crownfall.hello"),

    // exclude module-info.class
    assembly / assemblyMergeStrategy := {
      case "module-info.class"                     => MergeStrategy.discard
      case x if x.endsWith("/module-info.class")   => MergeStrategy.discard
      case PathList("META-INF", "substrate", _*)  => MergeStrategy.discard
      case x =>
          val oldStrategy = (assembly / assemblyMergeStrategy).value
          oldStrategy(x)
  }
  )