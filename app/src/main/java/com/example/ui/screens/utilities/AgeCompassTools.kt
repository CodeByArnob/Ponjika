package com.example.ui.screens.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.domain.panchang.PanchangEngine
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.screens.SimpleGregorianDatePickerDialog
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun AgeCalculatorView(settings: PonjikaSettings) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  var birthDate by remember { mutableStateOf(LocalDate.of(2000, 1, 15)) }
  var targetDate by remember { mutableStateOf(today) }
  var pickerMode by remember { mutableStateOf<String?>(null) }

  val effectiveBirth = if (birthDate.isAfter(targetDate)) targetDate else birthDate
  val ageDiff = remember(effectiveBirth, targetDate) {
    BengaliCalendarEngine.calculateDifference(effectiveBirth, targetDate)
  }
  val bnBirth = remember(effectiveBirth, settings.calendarConvention, settings.ayanamshaMode) {
    BengaliCalendarEngine.fromGregorian(effectiveBirth, settings.calendarConvention, zone, settings.ayanamshaMode)
  }
  val birthPanchang = remember(effectiveBirth, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool) {
    PanchangEngine.calculateDay(effectiveBirth, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool)
  }
  val nextBirthday = remember(effectiveBirth, today) {
    var nb = tryWithMonthDay(today.year, effectiveBirth.monthValue, effectiveBirth.dayOfMonth)
    if (nb.isBefore(today)) {
      nb = tryWithMonthDay(today.year + 1, effectiveBirth.monthValue, effectiveBirth.dayOfMonth)
    }
    nb
  }
  val daysToBirthday = ChronoUnit.DAYS.between(today, nextBirthday).toInt()
  val totalMonths = ageDiff.years * 12 + ageDiff.months
  val totalHours = ageDiff.totalDays * 24L

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("তারিখ নির্বাচন করুন", style = MaterialTheme.typography.titleMedium)
          Button(
            onClick = { pickerMode = "birth" },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
          ) {
            Text("জন্মতারিখ: ${effectiveBirth.formatBengaliDate()}")
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { pickerMode = "target" },
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
            ) {
              Text("হিসাবের তারিখ: ${targetDate.formatBengaliDate()}")
            }
            if (targetDate != today) {
              OutlinedButton(
                onClick = { targetDate = today },
                modifier = Modifier.defaultMinSize(minWidth = 64.dp, minHeight = 48.dp),
              ) {
                Text("আজ")
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            "বাংলা জন্মতারিখ: ${bnBirth.formattedFullBn()} (${bnBirth.weekdayBn})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            "জন্মতিথি: ${birthPanchang.tithi.nameBn} · জন্মরাশি: ${birthPanchang.moonRashi.symbol} ${birthPanchang.moonRashi.nameBn}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            if (targetDate == today) "আপনার বর্তমান বয়স" else "নির্বাচিত তারিখে বয়স",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            "${ageDiff.years.toBengaliDigits()} বছর ${ageDiff.months.toBengaliDigits()} মাস ${ageDiff.days.toBengaliDigits()} দিন",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            "মোট সময়: ${totalMonths.toBengaliDigits()} মাস · ${ageDiff.totalWeeks.toInt().toBengaliDigits()} সপ্তাহ · ${ageDiff.totalDays.toInt().toBengaliDigits()} দিন",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            "আনুমানিক ঘণ্টা: ${totalHours.toString().toBengaliDigits()} ঘণ্টা",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            text = if (daysToBirthday == 0) {
              "পরবর্তী জন্মদিন: আজ শুভ জন্মদিন! (${nextBirthday.formatBengaliDate()})"
            } else {
              "পরবর্তী জন্মদিন: ${nextBirthday.formatBengaliDate()} (${nextBirthday.dayOfWeek.toBengaliWeekday()}) · ${daysToBirthday.toBengaliDigits()} দিন বাকি"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }
  }

  pickerMode?.let { mode ->
    SimpleGregorianDatePickerDialog(
      initialDate = if (mode == "birth") effectiveBirth else targetDate,
      onDismiss = { pickerMode = null },
      onConfirm = { picked ->
        if (mode == "birth") {
          birthDate = if (picked.isAfter(targetDate)) targetDate else picked
        } else {
          targetDate = if (picked.isBefore(birthDate)) birthDate else picked
        }
        pickerMode = null
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalCompassView(settings: PonjikaSettings) {
  val context = LocalContext.current
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val textMeasurer = rememberTextMeasurer()

  var rawAzimuthDeg by remember { mutableFloatStateOf(0f) }
  var continuousRotationDeg by remember { mutableFloatStateOf(0f) }
  var magneticStrengthUt by remember { mutableFloatStateOf(0f) }
  var sensorAvailable by remember { mutableStateOf(true) }
  var sensorAccuracyLabel by remember { mutableStateOf("সেন্সর সক্রিয়") }

  fun updateAzimuth(newDeg: Float) {
    rawAzimuthDeg = newDeg
    val targetDialDeg = -newDeg
    val currentWrapped = ((continuousRotationDeg % 360f) + 360f) % 360f
    val targetWrapped = ((targetDialDeg % 360f) + 360f) % 360f
    var delta = targetWrapped - currentWrapped
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    continuousRotationDeg += delta
  }

  DisposableEffect(context) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
      sensorAvailable = false
      onDispose {}
    } else {
      val accelReading = FloatArray(3)
      val magReading = FloatArray(3)
      val rotMatrix = FloatArray(9)
      val orientAngles = FloatArray(3)
      var hasAccel = false
      var hasMag = false

      val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
              SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
              SensorManager.getOrientation(rotMatrix, orientAngles)
              val deg = ((Math.toDegrees(orientAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
              updateAzimuth(deg)
            }
            Sensor.TYPE_ACCELEROMETER -> {
              System.arraycopy(event.values, 0, accelReading, 0, 3)
              hasAccel = true
              if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, accelReading, magReading)) {
                SensorManager.getOrientation(rotMatrix, orientAngles)
                val deg = ((Math.toDegrees(orientAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
                updateAzimuth(deg)
              }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
              System.arraycopy(event.values, 0, magReading, 0, 3)
              hasMag = true
              val mx = event.values[0]
              val my = event.values[1]
              val mz = event.values[2]
              magneticStrengthUt = sqrt(mx * mx + my * my + mz * mz)
            }
          }
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
          sensorAccuracyLabel = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "উচ্চ নির্ভুলতা"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "মাঝারি নির্ভুলতা"
            else -> "ক্যালিব্রেশন প্রয়োজন (∞ আকারে ফোন ঘোরান)"
          }
        }
      }

      if (rotationSensor != null) {
        sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
      } else {
        sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
      }
      if (magSensor != null && rotationSensor != null) {
        sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
      }

      onDispose { sensorManager.unregisterListener(listener) }
    }
  }

  val animatedDialAngle by animateFloatAsState(
    targetValue = continuousRotationDeg,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
    label = "compass_dial",
  )

  val octant = ((rawAzimuthDeg + 22.5f) % 360f).toInt() / 45
  val directionBn = when (octant) {
    0 -> "উত্তর (North)"
    1 -> "ঈশান / উত্তর-পূর্ব"
    2 -> "পূর্ব (East)"
    3 -> "অগ্নি / দক্ষিণ-পূর্ব"
    4 -> "দক্ষিণ (South)"
    5 -> "নৈর্ঋত / দক্ষিণ-পশ্চিম"
    6 -> "পশ্চিম (West)"
    else -> "বায়ু / উত্তর-পশ্চিম"
  }
  val vastuGuidanceBn = when (octant) {
    0 -> "অধিপতি কুবের — অর্থ, শিক্ষা ও প্রাত্যহিক শুভ কার্যের জন্য অনুকূল দিক।"
    1 -> "ঈশান কোণ (শিব/বৃহস্পতি) — ঠাকুরঘর, পূজা-ধ্যান ও গৃহপ্রবেশের সর্বশ্রেষ্ঠ দিক।"
    2 -> "অধিপতি ইন্দ্র (সূর্যোদয়) — সূর্যার্ঘ্য, অধ্যয়ন ও প্রাতঃকালীন পূজার আদর্শ দিক।"
    3 -> "অগ্নি কোণ — রান্নাঘর, হোম-যজ্ঞ ও অগ্নি-সংক্রান্ত কার্যের শাস্ত্রীয় দিক।"
    4 -> "অধিপতি যম — পিতৃতর্পণ, শ্রাদ্ধাদি কর্মে দক্ষিণমুখী হয়ে বসার প্রথা রয়েছে।"
    5 -> "নৈর্ঋত কোণ — স্থায়িত্ব ও বিশ্রামের জন্য প্রথাগত বাস্তুশাস্ত্রে প্রশস্ত।"
    6 -> "অধিপতি বরুণ — সায়ংকালীন আরতি, সৃজনশীল কাজ ও বাণিজ্যের শুভ দিক।"
    else -> "বায়ব্য কোণ (বায়ু) — ভ্রমণ প্রস্তুতি ও অতিথি আপ্যায়নের জন্য উপযোগী দিক।"
  }

  val isFacingNorth = rawAzimuthDeg < 2f || rawAzimuthDeg > 358f
  LaunchedEffect(isFacingNorth) {
    if (isFacingNorth && sensorAvailable) {
      performHaptic(PonjikaHapticStyle.TICK)
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (!sensorAvailable) {
      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              "কম্পাস সেন্সর অনুপলব্ধ",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
              "এই ডিভাইসে ম্যাগনেটোমিটার বা রোটেশন সেন্সর পাওয়া যায়নি, তাই লাইভ কম্পাস চালু করা যাচ্ছে না।",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      item {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          GlassPillBadge(text = sensorAccuracyLabel)
          if (magneticStrengthUt > 0.5f) {
            GlassPillBadge(
              text = "${magneticStrengthUt.roundToInt().toBengaliDigits()} μT",
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      item {
        FrostedGlassCard(modifier = Modifier.size(288.dp)) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val primary = MaterialTheme.colorScheme.primary
            val tertiary = MaterialTheme.colorScheme.tertiary
            val errorCol = MaterialTheme.colorScheme.error
            val rimCol = MaterialTheme.colorScheme.outline
            val labelStyle = MaterialTheme.typography.labelLarge.copy(
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            val northLabelStyle = labelStyle.copy(color = errorCol, fontSize = 14.sp)
            val labels = listOf("উ", "ঈ", "পূ", "অ", "দ", "নৈ", "প", "বা")

            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
              val r = size.minDimension / 2f
              val c = Offset(size.width / 2f, size.height / 2f)

              drawCircle(color = rimCol.copy(alpha = 0.45f), radius = r, center = c, style = Stroke(2.dp.toPx()))
              drawCircle(color = rimCol.copy(alpha = 0.22f), radius = r * 0.66f, center = c, style = Stroke(1.dp.toPx()))
              val lubber = Path().apply {
                moveTo(c.x, c.y - r - 2.dp.toPx())
                lineTo(c.x - 6.dp.toPx(), c.y - r + 8.dp.toPx())
                lineTo(c.x + 6.dp.toPx(), c.y - r + 8.dp.toPx())
                close()
              }
              drawPath(lubber, color = tertiary)

              rotate(degrees = animatedDialAngle, pivot = c) {
                for (i in 0 until 36) {
                  val isCardinal = i % 9 == 0
                  val isIntercardinal = i % 9 == 4 || i % 9 == 5
                  val len = when {
                    isCardinal -> 14.dp.toPx()
                    isIntercardinal -> 9.dp.toPx()
                    else -> 5.dp.toPx()
                  }
                  rotate(degrees = i * 10f, pivot = c) {
                    drawLine(
                      color = if (i == 0) errorCol else rimCol,
                      start = Offset(c.x, c.y - r + 5.dp.toPx()),
                      end = Offset(c.x, c.y - r + 5.dp.toPx() + len),
                      strokeWidth = if (isCardinal) 2.8.dp.toPx() else 1.3.dp.toPx(),
                      cap = StrokeCap.Round,
                    )
                  }
                }

                val labelRadius = r * 0.78f
                labels.forEachIndexed { idx, txt ->
                  val angleRad = Math.toRadians((idx * 45.0) - 90.0)
                  val style = if (idx == 0) northLabelStyle else labelStyle
                  val measured = textMeasurer.measure(txt, style = style)
                  val lx = c.x + (labelRadius * cos(angleRad)).toFloat() - measured.size.width / 2f
                  val ly = c.y + (labelRadius * sin(angleRad)).toFloat() - measured.size.height / 2f
                  drawText(measured, topLeft = Offset(lx, ly))
                }

                val northPath = Path().apply {
                  moveTo(c.x, c.y - r * 0.54f)
                  lineTo(c.x - 8.5.dp.toPx(), c.y)
                  lineTo(c.x + 8.5.dp.toPx(), c.y)
                  close()
                }
                drawPath(northPath, color = errorCol)
                val southPath = Path().apply {
                  moveTo(c.x, c.y + r * 0.54f)
                  lineTo(c.x - 8.5.dp.toPx(), c.y)
                  lineTo(c.x + 8.5.dp.toPx(), c.y)
                  close()
                }
                drawPath(southPath, color = primary.copy(alpha = 0.7f))
              }
              drawCircle(color = primary, radius = 6.dp.toPx(), center = c)
              drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 2.5.dp.toPx(), center = c)
            }
          }
        }
      }
      item {
        Text(
          text = "${rawAzimuthDeg.roundToInt().toBengaliDigits()}° · $directionBn",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              "বাস্তু ও পূজার দিকনির্দেশনা",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              vastuGuidanceBn,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              "পূজা, গৃহপ্রবেশ ও বাস্তু দিক নির্ণয়ের জন্য প্রকৃত ডিভাইস ম্যাগনেটিক সেন্সর ব্যবহৃত হচ্ছে।",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
