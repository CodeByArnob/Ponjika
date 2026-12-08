package com.example.domain.data

data class DevotionalMantra(
  val id: String,
  val titleBn: String,
  val categoryBn: String,
  val deityOrOccasionBn: String,
  val textBn: String,
  val meaningBn: String,
  val audioSrc: String? = null,
)

/**
 * Curated offline collection of Pushpanjali, Pranam Mantras, and Ekadashi Vrata guidance.
 */
object DevotionalMantraDatabase {

  val MANTRAS: List<DevotionalMantra> = listOf(
    DevotionalMantra(
      id = "gayatri",
      titleBn = "গায়ত্রী মহামন্ত্র",
      categoryBn = "নিত্য জপ",
      deityOrOccasionBn = "সন্ধ্যা-আহ্নিক ও প্রাতঃস্মরণ",
      textBn = "ওঁ ভূর্ভুবঃ স্বঃ তৎসবিতুর্বরেণ্যং\nভর্গো দেবস্য ধীমহি ধিয়ো যো নঃ প্রচোদয়াৎ॥",
      meaningBn = "সর্বলোকের স্রষ্টা ও আলোকস্বরূপ পরমেশ্বরের সেই বরেণ্য জ্যোতি আমরা ধ্যান করি; তিনি যেন আমাদের বুদ্ধিকে সৎপথে পরিচালিত করেন।",
      audioSrc = "/audio/mantras/gayatri_mahamantra.mp3",
    ),
    DevotionalMantra(
      id = "durga_pushpanjali",
      titleBn = "মা দুর্গা পুষ্পাঞ্জলি ও প্রণাম",
      categoryBn = "পুষ্পাঞ্জলি",
      deityOrOccasionBn = "শারদীয় দুর্গাপূজা",
      textBn = "ওঁ জয়ন্তী মঙ্গলা কালী ভদ্রকালী কপালিনী।\nদুর্গা শিবা ক্ষমা ধাত্রী স্বাহা স্বধা নমোহস্তু তে॥\nসর্বমঙ্গলমঙ্গল্যে শিবে সর্বার্থসাধিকে।\nশরণ্যে ত্র্যম্বকে গৌরি নারায়ণি নমোহস্তু তে॥",
      meaningBn = "হে কল্যাণময়ী, ত্রিলোকরক্ষণকারিণী, শরণাগতবৎসলা দেবী নারায়ণী দুর্গা, তোমাকে বারংবার প্রণাম।",
      audioSrc = "/audio/mantras/durga_pushpanjali.mp3",
    ),
    DevotionalMantra(
      id = "saraswati_pushpanjali",
      titleBn = "মা সরস্বতী পুষ্পাঞ্জলি ও প্রণাম",
      categoryBn = "পুষ্পাঞ্জলি",
      deityOrOccasionBn = "বসন্ত পঞ্চমী ও বিদ্যারম্ভ",
      textBn = "ওঁ সরস্বতি মহাভাগে বিদ্যে কমললোচনে।\nবিশ্বরূপে বিশালাক্ষি বিদ্যাং দেহি নমোহস্তু তে॥",
      meaningBn = "হে কমলনয়না, বিশ্বরূপা, জ্ঞানদায়িনী দেবী সরস্বতী—আমাদের নির্মল বিদ্যা ও প্রজ্ঞা দান করো।",
      audioSrc = "/audio/mantras/saraswati_pushpanjali.mp3",
    ),
    DevotionalMantra(
      id = "lakshmi_pranam",
      titleBn = "শ্রীশ্রী লক্ষ্মী দেবীর প্রণাম মন্ত্র",
      categoryBn = "প্রণাম মন্ত্র",
      deityOrOccasionBn = "কোজাগরী লক্ষ্মীপূজা ও বৃহস্পতিবার",
      textBn = "ওঁ বিশ্বরূপস্য ভার্যাসি পদ্মে পদ্মালয়ে শুভে।\nসর্বতঃ পাহি মাং দেবি মহালক্ষ্মী নমোহস্তু তে॥",
      meaningBn = "হে পদ্মালয়া, শুভস্বরূপা মা মহালক্ষ্মী—সর্বদিক থেকে আমাদের কল্যাণ ও শান্তিতে রক্ষা করো।",
      audioSrc = "/audio/mantras/lakshmi_pranam.mp3",
    ),
    DevotionalMantra(
      id = "kali_pranam",
      titleBn = "শ্রীশ্রী শ্যামা (কালী) প্রণাম",
      categoryBn = "প্রণাম মন্ত্র",
      deityOrOccasionBn = "শ্যামাপূজা ও অমাবস্যা",
      textBn = "ওঁ সর্ব্বমঙ্গল-মঙ্গল্যে শিবে সর্বার্থ-সাধিকে।\nশরণ্যে ত্র্যম্বকে গৌরি নারায়ণি নমোহস্তু তে॥\nকরালবদনাং ঘোরাং মুক্তকেশীং চতুর্ভুজাম্।\nকালিকাং দক্ষিণাং দিব্যাং মুণ্ডমালাবিভূষিতাম্॥",
      meaningBn = "অজ্ঞান ও ভয়ের অন্ধকার নাশকারিণী, অভয়দায়িনী মা দক্ষিণা কালীকে ভক্তিপূর্ণ প্রণাম।",
      audioSrc = "/audio/mantras/shyama_kali_pranam.mp3",
    ),
    DevotionalMantra(
      id = "shiva_pranam",
      titleBn = "দেবাদিদেব মহাদেব প্রণাম ও পঞ্চাক্ষর",
      categoryBn = "স্তোত্র ও জপ",
      deityOrOccasionBn = "মহাশিবরাত্রি ও সোমবার",
      textBn = "ওঁ নমঃ শিবায়।\nনমঃ শিবায় শান্তায় কারণত্রয়হেতবে।\nনিবেদয়ামি চাত্মানং ত্বং গতিঃ পরমেশ্বর॥",
      meaningBn = "শান্তস্বরূপ, সৃষ্টি-স্থিতি-প্রলয়ের মূল কারণ হে পরমেশ্বর শিব, তোমার চরণে আত্মসমর্পণ করি।",
      audioSrc = "/audio/mantras/mahadeb_panchakshar.mp3",
    ),
    DevotionalMantra(
      id = "krishna_pranam",
      titleBn = "শ্রীকৃষ্ণ ও গীতা প্রণাম মন্ত্র",
      categoryBn = "নিত্য জপ",
      deityOrOccasionBn = "জন্মাষ্টমী ও একাদশী",
      textBn = "ওঁ নমো ভগবতে বাসুদেবায়।\nহে কৃষ্ণ করুণাসিন্ধো দীনবন্ধো জগৎপতে।\nগোপেশ গোপিকাকান্ত রাধাকান্ত নমোহস্তু তে॥",
      meaningBn = "হে করুণার সাগর, দীনের বন্ধু, জগতের অধীশ্বর শ্রীরাধাকান্ত ভগবান শ্রীকৃষ্ণ—তোমাকে প্রণাম।",
      audioSrc = "/audio/mantras/krishna_gita_pranam.mp3",
    ),
    DevotionalMantra(
      id = "ekadashi_parana_vidhi",
      titleBn = "একাদশী ব্রত ও পারণ বিধি",
      categoryBn = "একাদশী ব্রতকথা",
      deityOrOccasionBn = "সকল একাদশী ও দ্বাদশী পারণ",
      textBn = "সংকল্প: 'একাদশ্যাং নিরাহারঃ স্থিত্বাহমপরেহহনি।\nভোক্ষ্যামি পুণ্ডরীকাক্ষ শরণং মে ভবাচ্যুত॥'\nপারণ মন্ত্র: 'অজ্ঞান-তিমিরান্ধস্য ব্রতেনানেন কেশব।\nপ্রসীদ সুমুখো নাথ জ্ঞানদৃষ্টিপ্রদো ভব॥'",
      meaningBn = "দশমী রাত্রে সাত্ত্বিক সংযম, একাদশীতে পঞ্চরবিশস্য (চাল, ডাল, গম, সরিষা ইত্যাদি) বর্জন করে হরিনাম স্মরণ ও পরদিন দ্বাদশীতে নির্দিষ্ট পারণ সময়ের মধ্যে ফল-তুলসী ও অন্নসহ ব্রত সমাপন।",
      audioSrc = "/audio/mantras/ekadashi_brata_parana.mp3",
    ),
  )
}
