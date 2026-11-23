# Sample integration notes (Compose Multiplatform)

This pack contains artwork, not an automatically integrated Kotlin feature. A simple Composable can use the assets as follows (replace the generated resources namespace with the one used by your project):

```kotlin
@Composable
fun WindyYoungOak() {
    val infinite = rememberInfiniteTransition(label = "forest-wind")
    val sway by infinite.animateFloat(
        initialValue = -1.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "oak-sway"
    )
    Image(
        painter = painterResource(Res.drawable.trees_oak_young),
        contentDescription = "Young oak tree",
        modifier = Modifier
            .height(260.dp)
            .graphicsLayer {
                transformOrigin = TransformOrigin(.5f, .96f)
                rotationZ = sway
            }
    )
}
```

This rotates the *whole image* subtly, rather than physically bending branches: treat it as a starter effect, not skeletal animation. For a proper living forest build independent trunk/canopy/branch layers, add touch-driven zoom and pan, z-sort by tree root position, use animal pathing and particles, and maintain deterministic asset placements. Compose overlays should never be animated by re-rendering the entire bitmap world every frame.
