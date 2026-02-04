package com.example.pilltracker

import androidx.wear.tiles.ActionBuilders
import androidx.wear.tiles.ColorBuilders
import androidx.wear.tiles.DimensionBuilders
import androidx.wear.tiles.LayoutElementBuilders
import androidx.wear.tiles.ModifiersBuilders
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.ResourceBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import androidx.wear.tiles.TimelineBuilders
import com.google.common.util.concurrent.ListenableFuture
import androidx.wear.tiles.material.Text
import androidx.wear.tiles.material.Typography
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

class PillTileService : TileService() {
    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<TileBuilders.Tile> {
        return CallbackToFutureAdapter.getFuture { completer ->
            completer.set(buildTile())
            "pill_tile"
        }
    }

    private fun buildTile(): TileBuilders.Tile {
        val now = System.currentTimeMillis()
        val lastPill = LastPillStore.read(this)

        val elapsed = if (lastPill == null) 0L else (now - lastPill).coerceAtLeast(0)
        val hours = elapsed / 3_600_000
        val minutes = (elapsed / 60_000) % 60
        val formatted = String.format("%02d:%02d", hours, minutes)
        val timeColor = if (hours < 12) 0xFF9E9E9E.toInt() else 0xFFFFFFFF.toInt()

        val dayOfWeek = Instant.ofEpochMilli(now)
            .atZone(ZoneId.systemDefault())
            .dayOfWeek
        val pillCount = if (dayOfWeek == DayOfWeek.SATURDAY) 2 else 3
        val pills = "💊".repeat(pillCount)

        val clickAction = ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(packageName)
                    .setClassName(ResetPillActivity::class.java.name)
                    .build()
            )
            .build()

        val pillText = Text.Builder(this, pills)
            .setTypography(Typography.TYPOGRAPHY_DISPLAY2)
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder()
                    .setClickable(
                        ModifiersBuilders.Clickable.Builder()
                            .setOnClick(clickAction)
                            .setId("reset_pill")
                            .build()
                    )
                    .build()
            )
            .build()

        val timeText = LayoutElementBuilders.Text.Builder()
            .setText(formatted)
            .setFontStyle(
                LayoutElementBuilders.FontStyle.Builder()
                    .setColor(ColorBuilders.argb(timeColor))
                    .setSize(DimensionBuilders.sp(36f))
                    .build()
            )
            .build()

        val layout = LayoutElementBuilders.Column.Builder()
            .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
            .addContent(pillText)
            .addContent(timeText)
            .build()

        val timeline = TimelineBuilders.Timeline.Builder()
            .addTimelineEntry(
                TimelineBuilders.TimelineEntry.Builder()
                    .setLayout(
                        LayoutElementBuilders.Layout.Builder()
                            .setRoot(layout)
                            .build()
                    )
                    .build()
            )
            .build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion("1")
            .setTimeline(timeline)
            .setFreshnessIntervalMillis(60_000)
            .build()
    }

    override fun onResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        return CallbackToFutureAdapter.getFuture { completer ->
            completer.set(
                ResourceBuilders.Resources.Builder()
                    .setVersion("1")
                    .build()
            )
            "pill_resources"
        }
    }
}
