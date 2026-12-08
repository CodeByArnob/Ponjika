package com.example.domain.panchang

import com.example.domain.model.RashiInfo
import kotlin.math.abs

data class KootScore(
  val nameBn: String,
  val maxScore: Double,
  val obtainedScore: Double,
  val detailBn: String,
)

data class AshtakootResult(
  val brideRashi: RashiInfo,
  val groomRashi: RashiInfo,
  val brideNakshatraBn: String,
  val groomNakshatraBn: String,
  val totalScore: Double,
  val maxScore: Double,
  val koots: List<KootScore>,
  val tierBn: String,
  val summaryBn: String,
  val doshaAlertsBn: List<String>,
)

/**
 * Traditional Vedic Ashtakoot (36-Guna) Jatak Milan compatibility engine.
 * Reuses [PanchangEngine.RASHIS] and [PanchangEngine.NAKSHATRA_NAMES] as its single source of truth.
 */
object AshtakootMatchEngine {

  // Nakshatra indices 1..27 -> Gana: 0=Deva, 1=Manushya, 2=Rakshasa
  private val NAKSHATRA_GANA = intArrayOf(
    0, 1, 2, 1, 0, 1, 0, 0, 2,
    2, 1, 1, 0, 2, 0, 2, 0, 2,
    2, 1, 1, 0, 2, 2, 1, 1, 0
  )

  // Nakshatra 1..27 -> Nadi: 0=Adi, 1=Madhya, 2=Antya
  private val NAKSHATRA_NADI = intArrayOf(
    0, 1, 2, 2, 1, 0, 0, 1, 2,
    0, 1, 2, 2, 1, 0, 0, 1, 2,
    0, 1, 2, 2, 1, 0, 0, 1, 2
  )

  // Nakshatra 1..27 -> Yoni animal index 0..13
  private val NAKSHATRA_YONI = intArrayOf(
    0, 1, 2, 3, 3, 4, 5, 2, 5,
    6, 6, 7, 8, 9, 8, 9, 10, 10,
    4, 11, 12, 11, 13, 0, 13, 7, 1
  )

  // Rashi 1..12 -> Varna 0=Brahmin, 1=Kshatriya, 2=Vaishya, 3=Shudra (traditional order: Karka/Vrishchik/Meen=B, Mesh/Simha/Dhanu=K, Vrish/Kanya/Makar=V, Mithun/Tula/Kumbh=S)
  private val RASHI_VARNA = intArrayOf(1, 2, 3, 0, 1, 2, 3, 0, 1, 2, 3, 0)

  // Rashi 1..12 -> Vashya group 0=Chatushpada, 1=Manava, 2=Jalachara, 3=Vanachara, 4=Keeta
  private val RASHI_VASHYA = intArrayOf(0, 0, 1, 2, 3, 1, 1, 4, 0, 2, 1, 2)

  // Rashi 1..12 -> Planet lord 0=Sun,1=Moon,2=Mars,3=Mercury,4=Jupiter,5=Venus,6=Saturn
  private val RASHI_LORD = intArrayOf(2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4)

  // Friendship table (5 = same/friend-friend, 4 = friend-neutral, 3 = neutral-neutral, 1 = friend-enemy, 0.5 = neutral-enemy, 0 = enemy-enemy)
  private val PLANET_FRIEND = arrayOf(
    // Sun, Moon, Mars, Merc, Jup, Ven, Sat
    intArrayOf(2, 2, 2, 1, 2, 0, 0), // Sun
    intArrayOf(2, 2, 1, 2, 1, 1, 1), // Moon
    intArrayOf(2, 2, 2, 0, 2, 1, 1), // Mars
    intArrayOf(2, 0, 1, 2, 1, 2, 1), // Mercury
    intArrayOf(2, 2, 2, 0, 2, 0, 1), // Jupiter
    intArrayOf(0, 0, 1, 2, 1, 2, 2), // Venus
    intArrayOf(0, 0, 0, 2, 1, 2, 2), // Saturn
  )

  private val GANA_NAMES_BN = listOf("দেবগণ", "নরগণ", "রাক্ষসগণ")
  private val NADI_NAMES_BN = listOf("আদ্য নাড়ী", "মধ্য নাড়ী", "অন্ত্য নাড়ী")

  fun evaluate(
    brideRashiNumber: Int, // 1..12
    brideNakshatraNumber: Int, // 1..27
    groomRashiNumber: Int, // 1..12
    groomNakshatraNumber: Int, // 1..27
  ): AshtakootResult {
    val br = PanchangEngine.RASHIS[(brideRashiNumber - 1).coerceIn(0, 11)]
    val gr = PanchangEngine.RASHIS[(groomRashiNumber - 1).coerceIn(0, 11)]
    val bnIdx = (brideNakshatraNumber - 1).coerceIn(0, 26)
    val gnIdx = (groomNakshatraNumber - 1).coerceIn(0, 26)
    val bnName = PanchangEngine.NAKSHATRA_NAMES[bnIdx].first
    val gnName = PanchangEngine.NAKSHATRA_NAMES[gnIdx].first

    // 1. Varna (max 1)
    val bVarna = RASHI_VARNA[br.number - 1]
    val gVarna = RASHI_VARNA[gr.number - 1]
    val varnaScore = if (gVarna <= bVarna) 1.0 else 0.0

    // 2. Vashya (max 2)
    val bv = RASHI_VASHYA[br.number - 1]
    val gv = RASHI_VASHYA[gr.number - 1]
    val vashyaScore = when {
      bv == gv -> 2.0
      (bv == 1 && gv == 2) || (bv == 2 && gv == 1) -> 1.0
      (bv == 0 && gv == 1) || (bv == 1 && gv == 0) -> 1.0
      else -> 0.5
    }

    // 3. Tara (max 3)
    val diffBtoG = ((gnIdx - bnIdx + 27) % 27) + 1
    val diffGtoB = ((bnIdx - gnIdx + 27) % 27) + 1
    val taraBad = setOf(3, 5, 7)
    val t1 = ((diffBtoG - 1) % 9) + 1 !in taraBad
    val t2 = ((diffGtoB - 1) % 9) + 1 !in taraBad
    val taraScore = when {
      t1 && t2 -> 3.0
      t1 || t2 -> 1.5
      else -> 0.0
    }

    // 4. Yoni (max 4)
    val bYoni = NAKSHATRA_YONI[bnIdx]
    val gYoni = NAKSHATRA_YONI[gnIdx]
    val enemyYoniPairs = setOf(0 to 9, 9 to 0, 1 to 10, 10 to 1, 2 to 11, 11 to 2, 3 to 4, 4 to 3, 5 to 6, 6 to 5, 7 to 12, 12 to 7)
    val yoniScore = when {
      bYoni == gYoni -> 4.0
      (bYoni to gYoni) in enemyYoniPairs -> 0.0
      abs(bYoni - gYoni) <= 3 -> 3.0
      else -> 2.0
    }

    // 5. Graha Maitri (max 5)
    val l1 = RASHI_LORD[br.number - 1]
    val l2 = RASHI_LORD[gr.number - 1]
    val r12 = PLANET_FRIEND[l1][l2]
    val r21 = PLANET_FRIEND[l2][l1]
    val maitriScore = when {
      l1 == l2 -> 5.0
      r12 == 2 && r21 == 2 -> 5.0
      (r12 == 2 && r21 == 1) || (r12 == 1 && r21 == 2) -> 4.0
      r12 == 1 && r21 == 1 -> 3.0
      (r12 == 2 && r21 == 0) || (r12 == 0 && r21 == 2) -> 1.0
      (r12 == 1 && r21 == 0) || (r12 == 0 && r21 == 1) -> 0.5
      else -> 0.0
    }

    // 6. Gana (max 6)
    val bg = NAKSHATRA_GANA[bnIdx]
    val gg = NAKSHATRA_GANA[gnIdx]
    val ganaScore = when {
      bg == gg -> 6.0
      (bg == 0 && gg == 1) || (bg == 1 && gg == 0) -> 5.0
      gg == 0 && bg == 2 -> 1.0
      else -> 0.0
    }

    // 7. Bhakoot (max 7)
    val houseDiff = ((gr.number - br.number + 12) % 12) + 1
    val bhakootDosh = houseDiff in setOf(2, 5, 6, 8, 9, 12)
    val bhakootScore = if (bhakootDosh && l1 != l2) 0.0 else 7.0

    // 8. Nadi (max 8)
    val bNadi = NAKSHATRA_NADI[bnIdx]
    val gNadi = NAKSHATRA_NADI[gnIdx]
    val nadiDosh = bNadi == gNadi && bnIdx != gnIdx
    val nadiScore = if (nadiDosh) 0.0 else 8.0

    val koots = listOf(
      KootScore("বর্ণ কূট", 1.0, varnaScore, "কন্যার বর্ণ বরের বর্ণের সামঞ্জস্য"),
      KootScore("বশ্য কূট", 2.0, vashyaScore, "পারস্পরিক আকর্ষণ ও বোঝাপড়া"),
      KootScore("তারা কূট", 3.0, taraScore, "নক্ষত্রের অবস্থান অনুযায়ী ভাগ্য-সংযোগ"),
      KootScore("যোনি কূট", 4.0, yoniScore, "স্বভাব ও মানসিক সামঞ্জস্য"),
      KootScore("গ্রহমৈত্রী", 5.0, maitriScore, "${br.lordBn} ও ${gr.lordBn}-এর মৈত্রী সম্পর্ক"),
      KootScore("গণ বিচার", 6.0, ganaScore, "${GANA_NAMES_BN[bg]} + ${GANA_NAMES_BN[gg]}"),
      KootScore("ভকূট (রাশি মিলন)", 7.0, bhakootScore, "পারিবারিক সমৃদ্ধি ও রাশি দূরত্ব"),
      KootScore("নাড়ী বিচার", 8.0, nadiScore, "${NADI_NAMES_BN[bNadi]} + ${NADI_NAMES_BN[gNadi]}"),
    )

    val total = koots.sumOf { it.obtainedScore }
    val alerts = buildList {
      if (nadiDosh) add("একই নাড়ী (${NADI_NAMES_BN[bNadi]}) হওয়ায় নাড়ী দোষ নির্দেশিত হয়েছে; তবে রাশি/নক্ষত্র ভেদে খণ্ডন হয়।")
      if (bhakootScore == 0.0) add("ভকূট দোষ (${houseDiff} দ্বাদশ/ষড়ষ্টক/নবম-পঞ্চম অবস্থান) — তবে গ্রহমৈত্রী থাকলে পরিহার হতে পারে।")
      if (ganaScore == 0.0) add("গণ বৈষম্য (${GANA_NAMES_BN[bg]} ও ${GANA_NAMES_BN[gg]}) রয়েছে।")
    }

    val tier = when {
      total >= 28.0 -> "উত্তম যোটক"
      total >= 21.0 -> "শুভ যোটক"
      total >= 18.0 -> "গ্রহণযোগ্য মধ্যম যোটক"
      else -> "সাধারণ / পরামর্শসাপেক্ষ"
    }

    val summary = when {
      total >= 28.0 -> "৩৬ গুণের মধ্যে চমৎকার সামঞ্জস্য রয়েছে; প্রথাগত যোটক বিচারে অতি প্রশস্ত।"
      total >= 18.0 -> "ন্যূনতম ১৮ গুণের সীমা অতিক্রম করেছে; পারস্পরিক শ্রদ্ধা ও বোঝাপড়ায় শুভ।"
      else -> "প্রথাগত গুণসংখ্যা ১৮-এর নিচে; চূড়ান্ত সিদ্ধান্তের পূর্বে পারিবারিক ও বাস্তব বিবেচনা প্রধান।"
    }

    return AshtakootResult(
      brideRashi = br,
      groomRashi = gr,
      brideNakshatraBn = bnName,
      groomNakshatraBn = gnName,
      totalScore = total,
      maxScore = 36.0,
      koots = koots,
      tierBn = tier,
      summaryBn = summary,
      doshaAlertsBn = alerts,
    )
  }
}
