# Compose Spotlight

**Compose Spotlight** is a Jetpack Compose showcase/walkthrough library for highlighting UI elements and guiding users through important app features.

It helps you build onboarding flows like dashboard walkthroughs, bottom navigation tutorials, top bar action highlights, profile hints, and feature introductions.

> Current version: Android Jetpack Compose V1 Alpha
> Future plan: Compose Multiplatform / KMP support

---

## Features

* Highlight any composable using `Modifier.spotlightTarget()`
* Circle and rounded rectangle highlight shapes
* Dark overlay with transparent cutout
* Pulse/ripple animation around the highlighted target
* Floating card style walkthrough
* Expanded panel style walkthrough
* Per-target content style support
* Image support inside the info box
* Image position support: Top, Bottom, Start, End
* Custom highlight width and height
* Custom target padding
* Auto and manual content placement
* Skip, Back, Next, and Done actions
* Custom button text
* Optional previous button
* Progress indicator
* Overlay click to move next
* Clean completed/hidden state support
* App-layer persistence support

---

## Preview

Compose Spotlight supports two main showcase styles.

### Floating Card Style

Use this for normal app walkthroughs, bottom navigation items, dashboard cards, and top bar actions.

```kotlin
SpotlightHost(
    state = spotlightState,
    contentStyle = SpotlightContentStyle.Card
) {
    DashboardScreen()
}
```

### Expanded Panel Style

Use this for premium onboarding screens where the content is shown inside a large custom-shaped panel.

```kotlin
contentStyle = SpotlightContentStyle.Expanded(
    height = 430.dp,
    widthFraction = 1f,
    alignment = Alignment.TopCenter,
    contentAlignment = Alignment.Center,
    shape = RoundedCornerShape(
        bottomStart = 280.dp,
        bottomEnd = 280.dp
    ),
    backgroundColor = Color(0xFFFFE4B8).copy(alpha = 0.78f)
)
```

---

## Installation

This library is currently in local development.

Add the library module to your app:

```kotlin
dependencies {
    implementation(project(":spotlight"))
}
```

Later, after publishing to Maven Central, installation will look like:

```kotlin
dependencies {
    implementation("io.github.raghusharman:compose-spotlight:0.1.0")
}
```

---

## Basic Usage

Create a `SpotlightState`:

```kotlin
val spotlightState = rememberSpotlightState()
```

Wrap your screen with `SpotlightHost`:

```kotlin
SpotlightHost(
    state = spotlightState,
    onCompleted = {
        // Save completion status here
    }
) {
    DashboardScreen(
        spotlightState = spotlightState
    )
}
```

Mark any composable as a spotlight target:

```kotlin
IconButton(
    onClick = {},
    modifier = Modifier.spotlightTarget(
        state = spotlightState,
        key = "search",
        title = "Search anything",
        description = "Use search to quickly find items, users, reports, or settings.",
        order = 1,
        shape = SpotlightShape.Circle
    )
) {
    Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search"
    )
}
```

---

## Full Example

```kotlin
@Composable
fun DashboardScreen() {
    val spotlightState = rememberSpotlightState()

    SpotlightHost(
        state = spotlightState,
        style = SpotlightStyle(
            overlayColor = Color.Black.copy(alpha = 0.35f),
            titleColor = Color.Black,
            descriptionColor = Color.DarkGray,
            buttonColor = Color(0xFF2563EB),
            buttonTextColor = Color.White,
            pulseEnabled = true,
            pulseColor = Color.White,
            pulseStrokeWidth = 4.dp,
            pulseMaxExpansion = 22.dp,
            skipText = "Skip",
            nextText = "Next",
            previousText = "Back",
            doneText = "Done",
            showPreviousButton = true,
            showProgress = true
        ),
        contentStyle = SpotlightContentStyle.Card,
        enableOverlayClick = true,
        onCompleted = {
            // Save completed status
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Compose Spotlight")
                    },
                    actions = {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.spotlightTarget(
                                state = spotlightState,
                                key = "search",
                                title = "Search anything",
                                description = "Use search to quickly find content.",
                                order = 1,
                                shape = SpotlightShape.Circle
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding)
            ) {
                Text("Dashboard Content")
            }
        }
    }
}
```

---

## Highlight Shapes

### Circle

```kotlin
shape = SpotlightShape.Circle
```

### Rounded Rectangle

```kotlin
shape = SpotlightShape.RoundedRect(
    cornerRadius = 24.dp
)
```

---

## Custom Highlight Size

Some composables, like `NavigationBarItem`, have a large clickable area. You can customize the highlight size:

```kotlin
Modifier.spotlightTarget(
    state = spotlightState,
    key = "home_tab",
    title = "Home tab",
    description = "This is your main dashboard.",
    order = 1,
    shape = SpotlightShape.RoundedRect(24.dp),
    padding = 0.dp,
    highlightWidth = 112.dp,
    highlightHeight = 88.dp
)
```

---

## Content Placement

Control where the info card appears:

```kotlin
contentPlacement = SpotlightContentPlacement.Auto
contentPlacement = SpotlightContentPlacement.Top
contentPlacement = SpotlightContentPlacement.Bottom
contentPlacement = SpotlightContentPlacement.Center
```

Example for bottom navigation:

```kotlin
Modifier.spotlightTarget(
    state = spotlightState,
    key = "home_tab",
    title = "Home tab",
    description = "View your main dashboard from here.",
    order = 1,
    shape = SpotlightShape.RoundedRect(24.dp),
    highlightWidth = 112.dp,
    highlightHeight = 88.dp,
    contentPlacement = SpotlightContentPlacement.Top
)
```

---

## Image Support

You can show an image inside the info box.

```kotlin
val searchImage = rememberVectorPainter(Icons.Default.Search)

Modifier.spotlightTarget(
    state = spotlightState,
    key = "search",
    title = "Search anything",
    description = "Use search to quickly find content.",
    order = 1,
    shape = SpotlightShape.Circle,
    image = searchImage,
    imagePosition = SpotlightImagePosition.Top
)
```

Supported image positions:

```kotlin
SpotlightImagePosition.Top
SpotlightImagePosition.Bottom
SpotlightImagePosition.Start
SpotlightImagePosition.End
```

---

## Expanded Panel Style

For screenshot-style walkthroughs, use `SpotlightContentStyle.Expanded`.

```kotlin
Modifier.spotlightTarget(
    state = spotlightState,
    key = "search",
    title = "Search anything",
    description = "Use search to quickly find items, users, reports, or settings.",
    order = 1,
    shape = SpotlightShape.Circle,
    image = searchImage,
    imagePosition = SpotlightImagePosition.Top,
    contentStyle = SpotlightContentStyle.Expanded(
        height = 430.dp,
        widthFraction = 1f,
        alignment = Alignment.TopCenter,
        contentAlignment = Alignment.Center,
        shape = RoundedCornerShape(
            bottomStart = 280.dp,
            bottomEnd = 280.dp
        ),
        backgroundColor = Color(0xFFFFE4B8).copy(alpha = 0.78f),
        contentMaxWidth = 310.dp,
        contentTopPadding = 80.dp,
        contentBottomPadding = 64.dp,
        titleColor = Color.White,
        descriptionColor = Color.White,
        buttonColor = Color.White,
        buttonTextColor = Color(0xFFFF7A9A),
        skipTextColor = Color(0xFF6D51A8)
    )
)
```

---

## Styling

Customize the default style:

```kotlin
SpotlightStyle(
    overlayColor = Color.Black.copy(alpha = 0.35f),
    cardBackgroundColor = Color.White,
    cardShape = RoundedCornerShape(28.dp),
    titleColor = Color.Black,
    descriptionColor = Color.DarkGray,
    buttonColor = Color(0xFF2563EB),
    buttonTextColor = Color.White,
    pulseEnabled = true,
    pulseColor = Color.White,
    pulseStrokeWidth = 4.dp,
    pulseMaxExpansion = 22.dp,
    skipText = "Skip",
    nextText = "Next",
    previousText = "Back",
    doneText = "Done",
    showPreviousButton = true,
    showProgress = true
)
```

---

## Show Only Once

Compose Spotlight does not force a storage solution. You can use SharedPreferences, DataStore, Room, or your own persistence layer.

Example using SharedPreferences:

```kotlin
val context = LocalContext.current

val hasSeenShowcase = remember {
    mutableStateOf(
        context
            .getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            .getBoolean("dashboard_showcase_completed", false)
    )
}

val spotlightState = rememberSpotlightState(
    initialVisible = !hasSeenShowcase.value
)

SpotlightHost(
    state = spotlightState,
    onCompleted = {
        context
            .getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("dashboard_showcase_completed", true)
            .apply()

        hasSeenShowcase.value = true
    }
) {
    DashboardScreen()
}
```

To restart the showcase:

```kotlin
spotlightState.reset()
```

To start manually:

```kotlin
spotlightState.start()
```

To hide:

```kotlin
spotlightState.hide()
```

---

## API Overview

### `SpotlightHost`

```kotlin
SpotlightHost(
    state = spotlightState,
    style = SpotlightStyle(),
    contentStyle = SpotlightContentStyle.Card,
    enableOverlayClick = true,
    onCompleted = {},
) {
    // screen content
}
```

### `Modifier.spotlightTarget`

```kotlin
Modifier.spotlightTarget(
    state = spotlightState,
    key = "unique_key",
    title = "Title",
    description = "Description",
    order = 1,
    shape = SpotlightShape.Circle,
    padding = 8.dp,
    highlightWidth = null,
    highlightHeight = null,
    image = null,
    imagePosition = SpotlightImagePosition.Top,
    contentStyle = null,
    contentPlacement = SpotlightContentPlacement.Auto
)
```

### `SpotlightState`

```kotlin
spotlightState.start()
spotlightState.next()
spotlightState.previous()
spotlightState.skip()
spotlightState.complete()
spotlightState.reset()
spotlightState.hide()
```

---

## Current Status

Compose Spotlight is currently in V1 Alpha/Beta development.

### Completed

* Core walkthrough flow
* Target highlighting
* Pulse animation
* Floating card mode
* Expanded panel mode
* Image support
* Progress indicator
* Custom placement
* App-layer persistence support

### Planned

* Compose Multiplatform support
* Maven Central publishing
* Documentation website
* Advanced animations
* Arrow/pointer support
* Custom content slots
* Accessibility improvements
* UI tests

---

## Roadmap

### V1

* Android Jetpack Compose support
* Floating card and expanded panel showcase modes
* Target highlighting
* Custom styling
* Image support
* Progress indicator
* Manual placement
* Basic documentation

### V2

* Compose Multiplatform support
* Android + iOS shared showcase API
* Custom content composable slots
* Arrow and pointer support
* Advanced placement engine
* Accessibility improvements
* Maven Central release

---

## License

```text
MIT License
```

---

## Author

Created by **Raghu Sharman**

GitHub: `@raghusharman`
