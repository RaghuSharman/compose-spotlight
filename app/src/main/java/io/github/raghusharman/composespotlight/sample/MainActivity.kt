package io.github.raghusharman.composespotlight.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.raghusharman.composespotlight.SpotlightHost
import io.github.raghusharman.composespotlight.SpotlightShape
import io.github.raghusharman.composespotlight.rememberSpotlightState
import io.github.raghusharman.composespotlight.spotlightTarget
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import io.github.raghusharman.composespotlight.SpotlightImagePosition
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghusharman.composespotlight.SpotlightContentStyle
import io.github.raghusharman.composespotlight.SpotlightStyle
import android.content.Context
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import io.github.raghusharman.composespotlight.SpotlightContentPlacement

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    SpotlightSampleScreen()
                }
            }
        }
    }
}

@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpotlightSampleScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val hasSeenShowcase = remember {
        mutableStateOf(
            context
                .getSharedPreferences("compose_spotlight_sample", Context.MODE_PRIVATE)
                .getBoolean("dashboard_showcase_completed", false)
        )
    }

    val spotlightState = rememberSpotlightState(
        initialVisible = !hasSeenShowcase.value
    )

    val searchIntroImage = rememberVectorPainter(Icons.Default.Search)
    val profileIntroImage = rememberVectorPainter(Icons.Default.Person)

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

            contentMaxWidth = 300.dp,
            imageSize = 48.dp,
            cardContentSpacing = 20.dp,
            cardMinHeight = null,

            cardEdgePadding = 20.dp,
            cardVerticalOffset = (-36).dp,
            cardEstimatedHeight = 250.dp,

            skipText = "Skip",
            nextText = "Next",
            previousText = "Back",
            doneText = "Done",
            showPreviousButton = true,

            showProgress = true,
            progressTextColor = Color.Gray
        ),
        contentStyle = SpotlightContentStyle.Card,
        enableOverlayClick = true,
        onCompleted = {
            context
                .getSharedPreferences("compose_spotlight_sample", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("dashboard_showcase_completed", true)
                .apply()

            hasSeenShowcase.value = true
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(text = "Compose Spotlight")
                    },
                    actions = {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.spotlightTarget(
                                state = spotlightState,
                                key = "search",
                                title = "Search anything",
                                description = "Use search to quickly find items, users, reports, or settings.",
                                order = 1,
                                shape = SpotlightShape.Circle,
                                image = searchIntroImage,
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
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }

                        IconButton(
                            onClick = {},
                            modifier = Modifier.spotlightTarget(
                                state = spotlightState,
                                key = "notifications",
                                title = "Notifications",
                                description = "Important updates and alerts will appear here.",
                                order = 2,
                                shape = SpotlightShape.Circle,
                                image = searchIntroImage,
                                imagePosition = SpotlightImagePosition.End,
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                        IconButton(
                            onClick = {
                                context
                                    .getSharedPreferences("compose_spotlight_sample", Context.MODE_PRIVATE)
                                    .edit()
                                    .putBoolean("dashboard_showcase_completed", false)
                                    .apply()

                                hasSeenShowcase.value = false
                                spotlightState.reset()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset showcase"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = {
                            Text(text = "Home")
                        },
                        modifier = Modifier.spotlightTarget(
                            state = spotlightState,
                            key = "home_tab",
                            title = "Home tab",
                            description = "This is your main dashboard where you can see everything at a glance.",
                            order = 3,
                            shape = SpotlightShape.RoundedRect(18.dp),
                            padding = 0.dp,
                            highlightWidth = 112.dp,
                            highlightHeight = 88.dp,
                            contentPlacement = SpotlightContentPlacement.Top
                        )
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile"
                            )
                        },
                        label = {
                            Text(text = "Profile")
                        },
                        modifier = Modifier.spotlightTarget(
                            state = spotlightState,
                            key = "profile_tab",
                            title = "Profile tab",
                            description = "Open your profile to manage your account and personal details.",
                            order = 4,
                            shape = SpotlightShape.RoundedRect(18.dp),
                            padding = 0.dp,
                            highlightWidth = 112.dp,
                            highlightHeight = 88.dp,
                            image = profileIntroImage,
                            imagePosition = SpotlightImagePosition.Bottom,
                            contentPlacement = SpotlightContentPlacement.Top
                        )
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = {
                            Text(text = "Settings")
                        },
                        modifier = Modifier.spotlightTarget(
                            state = spotlightState,
                            key = "settings_tab",
                            title = "Settings tab",
                            description = "Control app preferences and customize your experience from here.",
                            order = 5,
                            shape = SpotlightShape.RoundedRect(18.dp),
                            padding = 0.dp,
                            highlightWidth = 112.dp,
                            highlightHeight = 88.dp,
                            contentPlacement = SpotlightContentPlacement.Top
                        )
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F7FB))
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DashboardCard(
                    title = "Total Users",
                    value = "1,240",
                    modifier = Modifier.spotlightTarget(
                        state = spotlightState,
                        key = "total_users",
                        title = "Dashboard cards",
                        description = "Important numbers and insights are shown here.",
                        order = 6,
                        shape = SpotlightShape.RoundedRect(20.dp)
                    )
                )

                DashboardCard(
                    title = "Revenue",
                    value = "₹82,400"
                )

                DashboardCard(
                    title = "Pending Tasks",
                    value = "18"
                )
            }
        }
    }
}

@Composable
private fun DashboardCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFFE8EEFF),
                        shape = MaterialTheme.shapes.medium
                    )
            )
        }
    }
}