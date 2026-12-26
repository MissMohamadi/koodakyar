package com.example.ui.parent

/**
 * Sample approximate WHO-inspired percentile reference curves (P3, P50, P97)
 * strictly for educational/demo visualization in Koodak Yar.
 * Always display with a clear "داده نمونه" label in the UI.
 */
object WhoSampleCurves {
    data class CurvePoint(val ageMonths: Float, val p3: Float, val p50: Float, val p97: Float)

    val weightBoys = listOf(
        CurvePoint(0f, 2.5f, 3.3f, 4.4f),
        CurvePoint(2f, 4.3f, 5.6f, 7.1f),
        CurvePoint(4f, 5.6f, 7.0f, 8.7f),
        CurvePoint(6f, 6.4f, 7.9f, 9.8f),
        CurvePoint(9f, 7.1f, 8.9f, 11.0f),
        CurvePoint(12f, 7.7f, 9.6f, 12.0f),
        CurvePoint(18f, 8.8f, 10.9f, 13.7f),
        CurvePoint(24f, 9.7f, 12.2f, 15.3f),
        CurvePoint(36f, 11.3f, 14.3f, 18.3f),
        CurvePoint(48f, 12.7f, 16.3f, 21.2f),
        CurvePoint(60f, 14.1f, 18.3f, 24.2f),
    )

    val weightGirls = listOf(
        CurvePoint(0f, 2.4f, 3.2f, 4.2f),
        CurvePoint(2f, 3.9f, 5.1f, 6.6f),
        CurvePoint(4f, 5.0f, 6.4f, 8.2f),
        CurvePoint(6f, 5.7f, 7.3f, 9.3f),
        CurvePoint(9f, 6.5f, 8.2f, 10.5f),
        CurvePoint(12f, 7.0f, 8.9f, 11.5f),
        CurvePoint(18f, 8.1f, 10.2f, 13.2f),
        CurvePoint(24f, 9.0f, 11.5f, 14.8f),
        CurvePoint(36f, 10.8f, 13.9f, 18.1f),
        CurvePoint(48f, 12.3f, 16.1f, 21.5f),
        CurvePoint(60f, 13.7f, 18.2f, 24.9f),
    )

    val heightBoys = listOf(
        CurvePoint(0f, 46.1f, 49.9f, 53.7f),
        CurvePoint(2f, 54.4f, 58.4f, 62.4f),
        CurvePoint(4f, 59.7f, 63.9f, 68.0f),
        CurvePoint(6f, 63.3f, 67.6f, 71.9f),
        CurvePoint(9f, 67.5f, 72.0f, 76.5f),
        CurvePoint(12f, 71.0f, 75.7f, 80.5f),
        CurvePoint(18f, 76.9f, 82.3f, 87.7f),
        CurvePoint(24f, 81.7f, 87.8f, 93.9f),
        CurvePoint(36f, 88.7f, 96.1f, 103.5f),
        CurvePoint(48f, 94.9f, 103.3f, 111.7f),
        CurvePoint(60f, 100.7f, 110.0f, 119.2f),
    )

    val heightGirls = listOf(
        CurvePoint(0f, 45.4f, 49.1f, 52.9f),
        CurvePoint(2f, 53.0f, 57.1f, 61.1f),
        CurvePoint(4f, 57.8f, 62.1f, 66.4f),
        CurvePoint(6f, 61.2f, 65.7f, 70.3f),
        CurvePoint(9f, 65.3f, 70.1f, 75.0f),
        CurvePoint(12f, 68.9f, 74.0f, 79.2f),
        CurvePoint(18f, 74.9f, 80.7f, 86.5f),
        CurvePoint(24f, 80.0f, 86.4f, 92.9f),
        CurvePoint(36f, 87.4f, 95.1f, 102.7f),
        CurvePoint(48f, 94.1f, 102.7f, 111.3f),
        CurvePoint(60f, 99.9f, 109.4f, 118.9f),
    )

    val headBoys = listOf(
        CurvePoint(0f, 32.1f, 34.5f, 36.9f),
        CurvePoint(2f, 36.8f, 39.1f, 41.5f),
        CurvePoint(4f, 39.3f, 41.6f, 44.0f),
        CurvePoint(6f, 40.9f, 43.3f, 45.8f),
        CurvePoint(9f, 42.6f, 45.0f, 47.5f),
        CurvePoint(12f, 43.6f, 46.1f, 48.6f),
        CurvePoint(18f, 44.9f, 47.4f, 49.9f),
        CurvePoint(24f, 45.7f, 48.3f, 50.8f),
        CurvePoint(36f, 46.8f, 49.5f, 52.1f),
        CurvePoint(48f, 47.5f, 50.2f, 53.0f),
        CurvePoint(60f, 47.9f, 50.7f, 53.5f),
    )

    val headGirls = listOf(
        CurvePoint(0f, 31.5f, 33.9f, 36.2f),
        CurvePoint(2f, 35.8f, 38.3f, 40.7f),
        CurvePoint(4f, 38.1f, 40.6f, 43.1f),
        CurvePoint(6f, 39.6f, 42.2f, 44.8f),
        CurvePoint(9f, 41.2f, 43.8f, 46.4f),
        CurvePoint(12f, 42.2f, 44.9f, 47.6f),
        CurvePoint(18f, 43.5f, 46.2f, 49.0f),
        CurvePoint(24f, 44.4f, 47.2f, 49.9f),
        CurvePoint(36f, 45.7f, 48.5f, 51.3f),
        CurvePoint(48f, 46.4f, 49.3f, 52.2f),
        CurvePoint(60f, 46.9f, 49.9f, 52.8f),
    )
}
