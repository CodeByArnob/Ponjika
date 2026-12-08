package com.example.domain.data

import com.example.domain.model.FolkloreEntry
import com.example.domain.model.TideStationInfo
import com.example.domain.model.toBengaliDigits
import com.example.domain.panchang.AstronomicalEphemeris
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TideAndFolkloreDatabase {

  private data class StationSpec(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val coastBn: String,
    val lunitidalMinutes: Long,
    val meanRangeM: Double,
  )

  private val STATIONS = listOf(
    StationSpec("patenga", "চট্টগ্রাম (পতেঙ্গা)", "Chattogram (Patenga)", "কর্ণফুলী মোহনা / বঙ্গোপসাগর", 55, 3.8),
    StationSpec("coxs", "কক্সবাজার", "Cox's Bazar", "বঙ্গোপসাগর উপকূল", 30, 2.9),
    StationSpec("hiron", "মোংলা (হিরণ পয়েন্ট)", "Mongla (Hiron Point)", "পশুর নদী / সুন্দরবন", 85, 2.4),
    StationSpec("char_chenga", "হাতিয়া (চর চেঙ্গা)", "Hatiya (Char Chenga)", "মেঘনা মোহনা", 110, 3.3),
  )

  /**
   * Computes harmonic M2/S2 astronomical tidal phase estimates from lunar age.
   * Explicitly presented as an astronomical harmonic reference (NOT official BIWTA hydrographic navigation tables).
   */
  fun estimateTides(date: LocalDate): List<TideStationInfo> {
    val zone = ZoneId.of("Asia/Dhaka")
    val jdNoon = AstronomicalEphemeris.toJulianDay(date.atTime(12, 0).atZone(zone).toInstant())
    val lunarAge = AstronomicalEphemeris.lunarAgeDays(jdNoon) // 0..29.53
    val isSpringTide = lunarAge < 2.5 || kotlin.math.abs(lunarAge - 14.76) < 2.5 || lunarAge > 27.0
    val tidalState = if (isSpringTide) "ভরা কোটাল (Spring Tide)" else "মরা কোটাল (Neap/Moderate Tide)"
    val rangeFactor = if (isSpringTide) 1.25 else 0.78

    // Lunar transit shifts ~50.47 minutes later each day
    val baseTransitMinutes = ((lunarAge * 50.47) % 745.0).toLong()
    val fmt = DateTimeFormatter.ofPattern("hh:mm a")

    return STATIONS.map { s ->
      val ht1Min = (baseTransitMinutes + s.lunitidalMinutes) % 1440
      val lt1Min = (ht1Min + 372) % 1440 // ~6h12m after high tide
      val ht2Min = (ht1Min + 745) % 1440 // ~12h25m semidiurnal period
      val lt2Min = (lt1Min + 745) % 1440

      fun fmtMin(m: Long): String = LocalTime.of((m / 60).toInt() % 24, (m % 60).toInt()).format(fmt)
      val lowM = String.format(java.util.Locale.US, "%.1f", s.meanRangeM * rangeFactor * 0.85)
      val highM = String.format(java.util.Locale.US, "%.1f", s.meanRangeM * rangeFactor * 1.15)

      TideStationInfo(
        id = s.id,
        stationNameBn = s.nameBn,
        stationNameEn = s.nameEn,
        riverOrCoastBn = s.coastBn,
        highTide1 = fmtMin(ht1Min),
        lowTide1 = fmtMin(lt1Min),
        highTide2 = fmtMin(ht2Min),
        lowTide2 = fmtMin(lt2Min),
        tidalStateBn = tidalState,
        estimatedRangeMeters = "${lowM.toBengaliDigits()} – ${highM.toBengaliDigits()} মিটার",
      )
    }
  }

  val TIL_TATTWA = listOf(
    FolkloreEntry("til_1", "তিল তত্ত্ব (লোকবিশ্বাস)", "কপালের মাঝখানে তিল", "লোকবিশ্বাস অনুযায়ী প্রখর বুদ্ধিমত্তা, নেতৃত্বগুণ ও সুনামের প্রতীক।"),
    FolkloreEntry("til_2", "তিল তত্ত্ব (লোকবিশ্বাস)", "ডান গালে তিল", "প্রথাগত ধারণায় পারিবারিক স্নেহ, সচ্ছলতা ও দাম্পত্য সুখের ইঙ্গিত।"),
    FolkloreEntry("til_3", "তিল তত্ত্ব (লোকবিশ্বাস)", "বাম গালে তিল", "লোকপ্রথা মতে সংবেদনশীল মন, শিল্পানুরাগ ও ভ্রমণপ্রিয়তার চিহ্ন।"),
    FolkloreEntry("til_4", "তিল তত্ত্ব (লোকবিশ্বাস)", "হাতের তালুতে তিল", "প্রাচীন লোকবিশ্বাস অনুযায়ী সঞ্চয়, পরিশ্রম ও কর্মসাফল্যের সূচক।"),
    FolkloreEntry("til_5", "তিল তত্ত্ব (লোকবিশ্বাস)", "চোখের কোণে তিল", "শান্ত স্বভাব, মমত্ববোধ ও গভীর শিল্পবোধের প্রচলিত লোকজ ব্যাখ্যা।"),
    FolkloreEntry("til_6", "তিল তত্ত্ব (লোকবিশ্বাস)", "গলায় তিল", "সুমধুর কণ্ঠস্বর, ধৈর্য ও প্রাঞ্জল বাক্‌শক্তির ঐতিহ্যবাহী লোককথা।"),
    FolkloreEntry("til_7", "তিল তত্ত্ব (লোকবিশ্বাস)", "নাকের ডগায় তিল", "লোকপ্রবাদে স্পষ্টবাদিতা, দ্রুত চিন্তাশক্তি ও স্বাধীনচেতা স্বভাবের পরিচায়ক।"),
    FolkloreEntry("til_8", "তিল তত্ত্ব (লোকবিশ্বাস)", "চিবুকে (থুতনিতে) তিল", "প্রথাগত বিশ্বাসে স্থির সংকল্প, ভ্রমণ ও দায়িত্বশীলতার ইঙ্গিত।"),
    FolkloreEntry("til_9", "তিল তত্ত্ব (লোকবিশ্বাস)", "ডান কাঁধে তিল", "লোকজ মতে কর্মনিষ্ঠা, সাহস ও সামাজিক আস্থার প্রতীক।"),
    FolkloreEntry("til_10", "তিল তত্ত্ব (লোকবিশ্বাস)", "পায়ের পাতায় তিল", "প্রাচীন বাংলার প্রচলিত প্রবাদ অনুযায়ী দেশভ্রমণ ও নতুন অভিজ্ঞতার লক্ষণ।"),
  )

  val TIKTIKI_TATTWA = listOf(
    FolkloreEntry("tik_1", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "মাথার ওপর পড়া", "প্রথাগত লোকবিশ্বাসে সম্মান বৃদ্ধি, মর্যাদা বা শুভ বার্তার প্রতীক।"),
    FolkloreEntry("tik_2", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "ডান কাঁধে পড়া", "লোকবিশ্বাস মতে নতুন কর্মসুযোগ, বিজয় ও সাফল্যের ইঙ্গিত।"),
    FolkloreEntry("tik_3", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "বাম কাঁধে পড়া", "দৈনন্দিন কাজে সতর্কতা ও ধৈর্য অবলম্বনের প্রচলিত লোকজ সংকেত।"),
    FolkloreEntry("tik_4", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "ডান হাতে পড়া", "আর্থিক কল্যাণ, বকেয়া প্রাপ্তি বা উপহার লাভের লোকজ বিশ্বাস।"),
    FolkloreEntry("tik_5", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "বাম হাতে পড়া", "অযথা ব্যয় থেকে সংযমী থাকার প্রচলিত লোকউপদেশ।"),
    FolkloreEntry("tik_6", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "পায়ের পাতায় পড়া", "ভ্রমণ, অতিথি আগমন বা যাত্রার ইঙ্গিত হিসেবে লোকসমাজে প্রচলিত।"),
    FolkloreEntry("tik_7", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "পিঠে পড়া", "বন্ধু-বান্ধব বা আত্মীয়স্বজনের সাথে মিলনের প্রথাগত লোককথা।"),
    FolkloreEntry("tik_8", "টিকটিকি তত্ত্ব (লোকবিশ্বাস)", "টিকটিকি ডাক শোনা", "সত্য-মিথ্যা বিচারের পুরোনো বাঙালি লোকপ্রবাদ ('টিকটিকি সত্য বলছে')।"),
  )

  fun horoscopeInsightForRashi(rashiNumber: Int): String = when (rashiNumber) {
    1 -> "মেষ রাশি: কর্মক্ষেত্রে উদ্যম ও আত্মবিশ্বাস বজায় রাখুন; তাড়াহুড়ো এড়িয়ে ধৈর্য ধরলে শুভ ফল মিলবে।"
    2 -> "বৃষ রাশি: আর্থিক বিষয়ে সুচিন্তিত সিদ্ধান্ত ও পারিবারিক শান্তি আপনার প্রধান শক্তি হবে।"
    3 -> "মিথুন রাশি: যোগাযোগ, শিক্ষা ও সৃজনশীল কাজে নতুন সম্ভাবনা উন্মোচিত হতে পারে।"
    4 -> "কর্কট রাশি: আবেগের ভারসাম্য ও প্রিয়জনদের সাথে সময় কাটানো মানসিক প্রশান্তি দেবে।"
    5 -> "সিংহ রাশি: নেতৃত্বের সুযোগ আসতে পারে; বিনয় ও স্পষ্টতা বজায় রাখলে সম্মান বাড়বে।"
    6 -> "কন্যা রাশি: সূক্ষ্ম পরিকল্পনা ও স্বাস্থ্য সচেতনতা আপনাকে কাজে এগিয়ে রাখবে।"
    7 -> "তুলা রাশি: সম্পর্ক ও অংশীদারিত্বে ভারসাম্য বজায় রাখা জরুরি; শিল্পকর্মে আনন্দ মিলবে।"
    8 -> "বৃশ্চিক রাশি: গভীর মনোযোগ ও গবেষণামূলক কাজে অগ্রগতি সম্ভব; গোপনীয়তা রক্ষা করুন।"
    9 -> "ধনু রাশি: ভ্রমণ, উচ্চশিক্ষা ও আধ্যাত্মিক চিন্তায় ইতিবাচক অনুপ্রেরণা পাবেন।"
    10 -> "মকর রাশি: শৃঙ্খলা ও পরিশ্রমের স্বীকৃতি পাওয়ার যোগ; দীর্ঘমেয়াদি লক্ষ্যে স্থির থাকুন।"
    11 -> "কুম্ভ রাশি: নতুন ধারণা ও সামাজিক কল্যাণমূলক কাজে আগ্রহ ও সহযোগিতা পাবেন।"
    else -> "মীন রাশি: সহানুভূতি, সৃজনশীলতা ও অন্তর্দৃষ্টি আপনাকে সঠিক পথে পরিচালিত করবে।"
  }
}
