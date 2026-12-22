import sbt._
import sbt.Keys._

/** Makes `update` also download the compiler bridge sources. Otherwise they are downloaded by the first `compile`. */
object PrefetchCompilerBridges extends AutoPlugin {
  override def trigger = allRequirements
  override def requires = plugins.JvmPlugin
  override def projectSettings = Seq(
    // a separate configuration, so that the bridge's dependencies don't change the project's dependencies
    allDependencies := Def.uncached(
      allDependencies.value :+ scalaCompilerBridgeSource.value.withConfigurations(Some("zinc-tool"))
    )
  )
}
