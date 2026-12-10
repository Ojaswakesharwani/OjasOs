@file:OptIn(org.jetbrains.compose.resources.InternalResourceApi::class)

package ojasos.composeapp.generated.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi

private object CommonMainDrawable0 {
  public val pippo_avatar: DrawableResource by 
      lazy { init_pippo_avatar() }
}

@InternalResourceApi
internal fun _collectCommonMainDrawable0Resources(map: MutableMap<String, DrawableResource>) {
  map.put("pippo_avatar", CommonMainDrawable0.pippo_avatar)
}

internal val Res.drawable.pippo_avatar: DrawableResource
  get() = CommonMainDrawable0.pippo_avatar

private fun init_pippo_avatar(): DrawableResource =
    org.jetbrains.compose.resources.DrawableResource(
  "drawable:pippo_avatar",
    setOf(
      org.jetbrains.compose.resources.ResourceItem(setOf(),
    "composeResources/ojasos.composeapp.generated.resources/drawable/pippo_avatar.jpg", -1, -1),
    )
)
