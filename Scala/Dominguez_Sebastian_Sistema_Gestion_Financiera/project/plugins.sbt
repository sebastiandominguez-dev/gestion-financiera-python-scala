resolvers ++= Seq(
  "JetBrains IntelliJ releases" at "https://www.jetbrains.com/intellij-repository/releases",
  "JetBrains IntelliJ dependencies" at "https://packages.jetbrains.team/maven/p/ij/intellij-dependencies"
)

libraryDependencies ++= Seq(
  "com.jetbrains.intellij.java" % "java-compiler-ant-tasks" % "242.23339.11",
  "org.apache.ant" % "ant" % "1.10.18"
)
