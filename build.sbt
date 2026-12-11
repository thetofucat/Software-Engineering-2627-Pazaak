val scala3Version = "3.10.0"

lazy val root = project
  .in(file("."))
  .settings(
    name := "Pazaak",
    version := "0.1.0-SNAPSHOT",

    scalaVersion := scala3Version,

    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test,
    libraryDependencies += "com.tngtech.archunit" % "archunit" % "1.0.1" % Test,
    libraryDependencies += "org.scalactic" %% "scalactic" % "3.2.14",
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.14" % "test"
  )
