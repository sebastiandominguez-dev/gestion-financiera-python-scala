import com.intellij.ant.InstrumentIdeaExtensions
import org.apache.tools.ant.{Project => AntProject}
import org.apache.tools.ant.types.{Path => AntPath}
import sbt.util.{FileFunction, FilesInfo}

ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.15"

lazy val root = (project in file("."))
  .settings(
    name := "Dominguez_Sebastian_Sistema_Gestion_Financiera",
    resolvers += "JetBrains IntelliJ releases" at "https://www.jetbrains.com/intellij-repository/releases",
    libraryDependencies ++= Seq(
      "org.jfree" % "jfreechart" % "1.5.4",
      "com.jetbrains.intellij.java" % "java-gui-forms-rt" % "242.23339.11",
      "org.scalameta" %% "munit" % "1.0.4" % Test
    ),
    Compile / javacOptions ++= Seq("--release", "17", "-encoding", "UTF-8"),
    Compile / scalacOptions ++= Seq("-release:17", "-encoding", "UTF-8"),
    Compile / run / fork := true,
    Test / fork := true,
    Compile / classDirectory := crossTarget.value / "classes-sin-formularios",
    Compile / compileAnalysisFile := crossTarget.value / "zinc" / "compile-sin-formularios.zip",
    Compile / products := {
      val compiled = (Compile / products).value.head
      val classes = crossTarget.value / "classes-swing"
      val sources = (Compile / scalaSource).value
      val dependencies = (Compile / dependencyClasspath).value.files
      val buildFiles = Seq(baseDirectory.value / "build.sbt", baseDirectory.value / "project" / "plugins.sbt")
      val files = Path.allSubpaths(compiled).filter(_._1.isFile).toList
      val forms = (sources ** "*.form").get
      val prepareSwing = FileFunction.cached(streams.value.cacheDirectory / "gui-designer", FilesInfo.hash, FilesInfo.hash) { _ =>
        // GUI Designer adds methods to its input classes, so each pass starts from raw bytecode.
        val copies = files.map { case (source, relative) => (source, classes / relative) }
        val outputs = copies.map(_._2).toSet
        val stale = Path.allSubpaths(classes).map(_._1).filter(_.isFile).toSet -- outputs
        IO.delete(stale)
        IO.createDirectory(classes)
        copies.foreach { case (source, destination) => IO.copyFile(source, destination) }

        val ant = new AntProject()
        ant.init()
        val instrument = new InstrumentIdeaExtensions()
        instrument.setProject(ant)
        instrument.setSrcdir(new AntPath(ant, sources.getAbsolutePath))
        instrument.setDestdir(classes)
        instrument.setClasspath(new AntPath(ant, dependencies.map(_.getAbsolutePath).mkString(java.io.File.pathSeparator)))
        instrument.setIncludeantruntime(false)
        instrument.setInstrumentNotNull(false)
        instrument.execute()
        outputs
      }
      prepareSwing((files.map(_._1) ++ forms ++ buildFiles).toSet)
      Seq(classes)
    }
  )
