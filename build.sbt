// sbt version
scalaVersion := "2.13.16" // Or "3.3.3" if you prefer Scala 3

// Project name
name := "dog-management-system"

// Project organization (usually your company or personal domain)
organization := "com.learning.dogmanagement"

// Project version
version := "0.1.0-SNAPSHOT"

// Standard library dependencies
libraryDependencies ++= Seq(
  // Cats core library for functional programming abstractions
  "org.typelevel" %% "cats-core" % "2.13.0",

  // Cats Effect for purely functional effects (for eg: IO Monad)
  "org.typelevel" %% "cats-effect" % "3.6.1",

  // Test dependencies
  // to add later
)

// Optional: Compiler flags for better code quality and warnings
scalacOptions ++= Seq(
  "-deprecation",                    // Emit warning and location for usages of deprecated APIs.
  "-feature",                        // Emit warning and location for usages of features that should be imported explicitly.
  "-unchecked",                      // Enable additional warnings where generated code depends on assumptions.
  "-Xlint",                          // Enable recommended additional warnings.
  "-Ywarn-unused:imports",           // Warn if an import is unused.
  "-Ywarn-unused:patvars",           // Warn if a pattern variable is unused.
  "-Ywarn-unused:privates",          // Warn if a private member is unused.
  "-Ywarn-unused:locals",            // Warn if a local definition is unused.
  "-Ywarn-unused:params",            // Warn if a method parameter is unused.
  "-Ywarn-unused:implicits",         // Warn if an implicit parameter is unused.
  "-Ywarn-unused:synthetics",        // Warn if a synthetic parameter is unused.
  "-Wconf:cat=deprecation:ws,cat=feature:ws", // Suppress deprecation and feature warnings as suggestions
  "-Wconf:cat=unused-imports:s",     // Suppress unused imports as suggestions
  "-Wconf:cat=unused-locals:s",      // Suppress unused locals as suggestions
  "-Wconf:cat=unused-params:s",      // Suppress unused params as suggestions
)

// To include Scala 3 source files if using mixed Scala 2/3 project or purely Scala 3
// This line is not needed if you only use Scala 2.
// If you use Scala 3, you'd set scalaVersion := "3.3.3" and not need this line
// crossScalaVersions := Seq("2.13.16", "3.3.3")
