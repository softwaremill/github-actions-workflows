import sbt._
import sbt.Keys._

/** Makes `update` also download the Scala 2.12 compiler bridge sources. Otherwise, the first `compile` downloads them.
  * Scala 2.13 and 3 use prebuilt bridges, which `update` already downloads.
  */
object PrefetchCompilerBridges extends AutoPlugin {
  override def trigger = allRequirements
  override def requires = plugins.JvmPlugin
  override def projectSettings = Seq(
    allDependencies := Def.uncached {
      val deps = allDependencies.value
      // a separate configuration, so that the bridge's dependencies don't change the project's dependencies
      if (scalaBinaryVersion.value == "2.12") deps :+ scalaCompilerBridgeSource.value.withConfigurations(Some("zinc-tool"))
      else deps
    }
  )
}
