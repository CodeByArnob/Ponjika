package com.example.domain.data

import com.example.domain.model.EclipseEvent
import java.time.LocalDate

/**
 * NASA / Fred Espenak Five Millennium Catalog derived Solar & Lunar Eclipses (2025-2028)
 * converted to Bangladesh Standard Time (UTC+6) with regional visibility notes.
 */
object EclipseDatabase {
  val ECLIPSES: List<EclipseEvent> = listOf(
    EclipseEvent(
      id = "le_2025_03_14",
      titleBn = "পূর্ণ চন্দ্রগ্রহণ",
      titleEn = "Total Lunar Eclipse",
      isSolar = false,
      typeBn = "পূর্ণগ্রাস চন্দ্রগ্রহণ",
      date = LocalDate.of(2025, 3, 14),
      startBdt = "০৯:৫৭ পূর্বাহ্ণ",
      peakBdt = "১২:৫৮ অপরাহ্ণ",
      endBdt = "০৪:০০ অপরাহ্ণ",
      visibleInBangladesh = false,
      visibilityNotesBn = "দিনের বেলা সংঘটিত হওয়ায় বাংলাদেশ থেকে দৃশ্যমান নয় (আমেরিকা ও পশ্চিম ইউরোপ থেকে দৃশ্যমান)।"
    ),
    EclipseEvent(
      id = "se_2025_03_29",
      titleBn = "আংশিক সূর্যগ্রহণ",
      titleEn = "Partial Solar Eclipse",
      isSolar = true,
      typeBn = "খণ্ডগ্রাস সূর্যগ্রহণ",
      date = LocalDate.of(2025, 3, 29),
      startBdt = "০২:৫০ অপরাহ্ণ",
      peakBdt = "০৪:৪৭ অপরাহ্ণ",
      endBdt = "০৬:৪৩ সন্ধ্যা",
      visibleInBangladesh = false,
      visibilityNotesBn = "বাংলাদেশ থেকে দৃশ্যমান নয়; উত্তর আটলান্টিক, ইউরোপ ও উত্তর-পশ্চিম আফ্রিকা থেকে দৃশ্যমান।"
    ),
    EclipseEvent(
      id = "le_2025_09_07",
      titleBn = "পূর্ণ চন্দ্রগ্রহণ (ব্লাড মুন)",
      titleEn = "Total Lunar Eclipse",
      isSolar = false,
      typeBn = "পূর্ণগ্রাস চন্দ্রগ্রহণ",
      date = LocalDate.of(2025, 9, 7),
      startBdt = "০৯:২৮ রাত",
      peakBdt = "১২:১১ মধ্যরাত (৮ সেপ্ট.)",
      endBdt = "০২:৫৫ ভোর (৮ সেপ্ট.)",
      visibleInBangladesh = true,
      visibilityNotesBn = "বাংলাদেশের সর্বত্র পরিষ্কার আকাশে পূর্ণরূপে দৃশ্যমান।"
    ),
    EclipseEvent(
      id = "se_2026_02_17",
      titleBn = "বলয়গ্রাস সূর্যগ্রহণ",
      titleEn = "Annular Solar Eclipse",
      isSolar = true,
      typeBn = "বলয়গ্রাস সূর্যগ্রহণ",
      date = LocalDate.of(2026, 2, 17),
      startBdt = "০৩:৫৬ অপরাহ্ণ",
      peakBdt = "০৬:১২ সন্ধ্যা",
      endBdt = "০৮:২৭ রাত",
      visibleInBangladesh = false,
      visibilityNotesBn = "বাংলাদেশ থেকে দৃশ্যমান নয়; অ্যান্টার্কটিকা ও দক্ষিণ মহাসাগরে দৃশ্যমান।"
    ),
    EclipseEvent(
      id = "le_2026_03_03",
      titleBn = "পূর্ণ চন্দ্রগ্রহণ (দোল পূর্ণিমা)",
      titleEn = "Total Lunar Eclipse",
      isSolar = false,
      typeBn = "পূর্ণগ্রাস চন্দ্রগ্রহণ",
      date = LocalDate.of(2026, 3, 3),
      startBdt = "০২:৪৪ অপরাহ্ণ",
      peakBdt = "০৫:৩৩ সন্ধ্যা",
      endBdt = "০৮:২২ রাত",
      visibleInBangladesh = true,
      visibilityNotesBn = "বাংলাদেশে চন্দ্রোদয়ের সাথে সাথে গ্রহণযুক্ত অবস্থায় আংশিক/সমাপনী পর্যায় দৃশ্যমান।"
    ),
    EclipseEvent(
      id = "se_2026_08_12",
      titleBn = "পূর্ণ সূর্যগ্রহণ",
      titleEn = "Total Solar Eclipse",
      isSolar = true,
      typeBn = "পূর্ণগ্রাস সূর্যগ্রহণ",
      date = LocalDate.of(2026, 8, 12),
      startBdt = "০৯:৩৪ রাত",
      peakBdt = "১১:৪৬ রাত",
      endBdt = "০১:৫৭ ভোর (১৩ আগ.)",
      visibleInBangladesh = false,
      visibilityNotesBn = "রাতে সংঘটিত হওয়ায় বাংলাদেশে দৃশ্যমান নয় (গ্রিনল্যান্ড, আইসল্যান্ড ও স্পেন থেকে দৃশ্যমান)।"
    ),
    EclipseEvent(
      id = "le_2026_08_28",
      titleBn = "আংশিক চন্দ্রগ্রহণ",
      titleEn = "Partial Lunar Eclipse",
      isSolar = false,
      typeBn = "খণ্ডগ্রাস চন্দ্রগ্রহণ",
      date = LocalDate.of(2026, 8, 28),
      startBdt = "০৭:২৩ সকাল",
      peakBdt = "১০:১২ সকাল",
      endBdt = "০১:০১ অপরাহ্ণ",
      visibleInBangladesh = false,
      visibilityNotesBn = "দিনের বেলা হওয়ায় বাংলাদেশ থেকে দেখা যাবে না।"
    ),
    EclipseEvent(
      id = "le_2027_02_20",
      titleBn = "উপচ্ছায়া চন্দ্রগ্রহণ",
      titleEn = "Penumbral Lunar Eclipse",
      isSolar = false,
      typeBn = "উপচ্ছায়া গ্রহণ",
      date = LocalDate.of(2027, 2, 20),
      startBdt = "০৩:১২ ভোর (২১ ফেব.)",
      peakBdt = "০৫:১২ ভোর (২১ ফেব.)",
      endBdt = "০৭:১৩ সকাল (২১ ফেব.)",
      visibleInBangladesh = true,
      visibilityNotesBn = "বাংলাদেশে ভোররাতে সূক্ষ্ম উপচ্ছায়া চন্দ্রগ্রহণ পশ্চিম আকাশে দৃশ্যমান।"
    ),
    EclipseEvent(
      id = "se_2027_08_02",
      titleBn = "পূর্ণ সূর্যগ্রহণ",
      titleEn = "Total Solar Eclipse",
      isSolar = true,
      typeBn = "পূর্ণগ্রাস সূর্যগ্রহণ",
      date = LocalDate.of(2027, 8, 2),
      startBdt = "০১:৩০ অপরাহ্ণ",
      peakBdt = "০৪:০৭ অপরাহ্ণ",
      endBdt = "০৬:৪৪ সন্ধ্যা",
      visibleInBangladesh = true,
      visibilityNotesBn = "বাংলাদেশের পশ্চিম ও উত্তর-পশ্চিমাঞ্চলে বিকেলে আংশিকভাবে সামান্য দৃশ্যমান হতে পারে।"
    ),
    EclipseEvent(
      id = "le_2028_07_07",
      titleBn = "আংশিক চন্দ্রগ্রহণ",
      titleEn = "Partial Lunar Eclipse",
      isSolar = false,
      typeBn = "খণ্ডগ্রাস চন্দ্রগ্রহণ",
      date = LocalDate.of(2028, 7, 7),
      startBdt = "০৯:৪৫ রাত",
      peakBdt = "১২:১৯ মধ্যরাত",
      endBdt = "০২:৫২ ভোর",
      visibleInBangladesh = true,
      visibilityNotesBn = "বাংলাদেশ থেকে রাত্রিবেলা স্পষ্টভাবে দৃশ্যমান।"
    ),
  )
}
