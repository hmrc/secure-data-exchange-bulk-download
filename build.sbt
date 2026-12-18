import uk.gov.hmrc.DefaultBuildSettings.addTestReportOption

val appName = "secure-data-exchange-bulk-download"

lazy val microservice = Project(appName, file("."))
  .enablePlugins(play.sbt.PlayScala, SbtDistributablesPlugin)
  .disablePlugins(sbt.plugins.JUnitXmlReportPlugin)
  .settings(
    libraryDependencies ++= AppDependencies.compile ++ AppDependencies.test,
    dependencyOverrides += "com.rabbitmq" % "amqp-client" % "5.38.0",
    update / evictionWarningOptions := EvictionWarningOptions.default.withWarnScalaVersionEviction(false),
    scalaVersion := "2.13.18",
    scalacOptions ++= Seq("-Xlint", "-Wconf:src=target/.*:s", "-feature")
  )
  .settings(majorVersion := 0)
  .configs(IntegrationTest)
  .settings(inConfig(IntegrationTest)(Defaults.itSettings): _*)
  .settings(
    IntegrationTest / Keys.fork := false,
    IntegrationTest / unmanagedSourceDirectories := (IntegrationTest / baseDirectory)(base => Seq(base / "it")).value,
    IntegrationTest / parallelExecution := false,
    Test / parallelExecution := false,
    addTestReportOption(IntegrationTest, "int-test-reports"),
    scoverageSettings
  )
  .settings(scoverageSettings)
  .settings(scalastyleSettings)
  .settings(scalafmtSettings)
  .settings( // command aliases for use in sbt
    addCommandAlias("test-with-coverage", ";clean;compile;coverage;test;coverageReport;coverageOff")
  )

lazy val scoverageSettings: Seq[Setting[_]] = Seq(
  coverageExcludedPackages := """"<empty>"; .*(BuildInfo|Routes|Reverse).*""",
  coverageMinimumStmtTotal := 95,
  coverageFailOnMinimum := true,
  coverageHighlighting := true,
  Test / compile / coverageEnabled := true,
  Compile / compile / coverageEnabled := false
)

lazy val scalastyleSettings = Seq(
  scalastyleConfig := baseDirectory.value / "scalastyle-config.xml"
)

lazy val scalafmtSettings = Seq(
  Compile / compile := (Compile / compile)
        .dependsOn(Compile / scalafmtSbt)
        .dependsOn(scalafmtAll)
        .value
)
