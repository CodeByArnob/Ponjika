package com.example.ui.screens.utilities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReminderEntity
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.DevotionalMantraDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.data.TideAndFolkloreDatabase
import com.example.domain.model.FestivalObservance
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesAndRemindersHubView(
  settings: PonjikaSettings,
  notes: List<PersonalNoteEntity>,
  reminders: List<ReminderEntity>,
  onOpenDateInPanchang: (LocalDate) -> Unit,
  onDeleteNote: (String) -> Unit,
  onToggleReminder: (ReminderEntity) -> Unit,
  onDeleteReminder: (String) -> Unit,
) {
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  var activeTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }

  val q = searchQuery.trim()
  val filteredNotes = remember(notes, q) {
    if (q.isEmpty()) notes
    else notes.filter { it.noteText.contains(q, ignoreCase = true) || it.dateIso.contains(q, ignoreCase = true) }
  }
  val filteredReminders = remember(reminders, q) {
    if (q.isEmpty()) reminders
    else reminders.filter {
      it.titleBn.contains(q, ignoreCase = true) ||
        it.messageBn.contains(q, ignoreCase = true) ||
        it.dateIso.contains(q, ignoreCase = true)
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("notes_reminders_hub_list"),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("notes_hub_search_input"),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Outlined.Close, contentDescription = "অনুসন্ধান মুছুন")
            }
          }
        },
        placeholder = { Text("নোট বা রিমাইন্ডার খুঁজুন...") },
      )
    }

    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = activeTab == 0,
          onClick = { activeTab = 0 },
          label = { Text("সব (${(filteredNotes.size + filteredReminders.size).toBengaliDigits()})") },
          colors = ponjikaUtilityChipColors(),
        )
        FilterChip(
          selected = activeTab == 1,
          onClick = { activeTab = 1 },
          label = { Text("নোট (${filteredNotes.size.toBengaliDigits()})") },
          colors = ponjikaUtilityChipColors(),
        )
        FilterChip(
          selected = activeTab == 2,
          onClick = { activeTab = 2 },
          label = { Text("রিমাইন্ডার (${filteredReminders.size.toBengaliDigits()})") },
          colors = ponjikaUtilityChipColors(),
        )
      }
    }

    if ((activeTab == 0 || activeTab == 2) && filteredReminders.isNotEmpty()) {
      items(filteredReminders, key = { "rem_${it.id}" }) { rem ->
        val date = runCatching { LocalDate.parse(rem.dateIso) }.getOrNull()
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            date?.let(onOpenDateInPanchang)
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                GlassPillBadge(text = date?.formatBengaliDate() ?: rem.dateIso.toBengaliDigits())
              }
              Text(rem.titleBn, style = MaterialTheme.typography.titleSmall)
              Text(rem.messageBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
              checked = rem.isEnabled,
              onCheckedChange = {
                performHaptic(PonjikaHapticStyle.TICK)
                onToggleReminder(rem)
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
              ),
            )
            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                onDeleteReminder(rem.id)
              },
              modifier = Modifier.size(46.dp),
            ) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "রিমাইন্ডার মুছুন", tint = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }

    if ((activeTab == 0 || activeTab == 1) && filteredNotes.isNotEmpty()) {
      items(filteredNotes, key = { "note_${it.dateIso}" }) { note ->
        val date = runCatching { LocalDate.parse(note.dateIso) }.getOrNull()
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            date?.let(onOpenDateInPanchang)
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                GlassPillBadge(text = date?.formatBengaliDate() ?: note.dateIso.toBengaliDigits())
              }
              Text(note.noteText, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                onDeleteNote(note.dateIso)
              },
              modifier = Modifier.size(46.dp),
            ) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "নোট মুছুন", tint = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }

    val isEmptyShown = when (activeTab) {
      1 -> filteredNotes.isEmpty()
      2 -> filteredReminders.isEmpty()
      else -> filteredNotes.isEmpty() && filteredReminders.isEmpty()
    }
    if (isEmptyShown) {
      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("কোনো সংরক্ষিত নোট বা রিমাইন্ডার নেই", style = MaterialTheme.typography.titleSmall)
            Text(
              "বাংলা বা ইংরেজী ক্যালেন্ডারের যেকোনো তারিখে ট্যাপ করে ব্যক্তিগত নোট ও পূজা রিমাইন্ডার যোগ করতে পারেন।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

private sealed interface GlobalSearchHit {
  val key: String
  val badgeBn: String
  val titleBn: String
  val subtitleBn: String

  data class FestivalHit(val festival: FestivalObservance) : GlobalSearchHit {
    override val key = "f_${festival.id}"
    override val badgeBn = festival.category.labelBn
    override val titleBn = festival.nameBn
    override val subtitleBn = "${festival.date.formatBengaliDate()} · ${festival.shortNoteBn}"
  }

  data class HolidayHit(val date: LocalDate, val nameBn: String, val descBn: String, val id: String) : GlobalSearchHit {
    override val key = "h_$id"
    override val badgeBn = "সরকারি ছুটি"
    override val titleBn = nameBn
    override val subtitleBn = "${date.formatBengaliDate()} · $descBn"
  }

  data class MantraHit(val id: String, val title: String, val cat: String, val snippet: String) : GlobalSearchHit {
    override val key = "m_$id"
    override val badgeBn = cat
    override val titleBn = title
    override val subtitleBn = snippet
  }

  data class FolkloreHit(val id: String, val title: String, val body: String, val cue: String) : GlobalSearchHit {
    override val key = "fl_$id"
    override val badgeBn = title
    override val titleBn = cue
    override val subtitleBn = body
  }

  data class NoteHit(val dateIso: String, val text: String) : GlobalSearchHit {
    override val key = "n_$dateIso"
    override val badgeBn = "ব্যক্তিগত নোট"
    override val titleBn = runCatching { LocalDate.parse(dateIso).formatBengaliDate() }.getOrElse { dateIso }
    override val subtitleBn = text
  }
}

@Composable
fun GlobalSearchDialog(
  notes: List<PersonalNoteEntity>,
  onDismiss: () -> Unit,
  onOpenDate: (LocalDate) -> Unit,
  onOpenFestival: (FestivalObservance) -> Unit,
  onOpenMantras: () -> Unit,
  onOpenFolklore: () -> Unit = {},
) {
  val glass = LocalPonjikaGlass.current
  var query by remember { mutableStateOf("") }

  val hits = remember(query, notes) {
    val q = query.trim()
    if (q.length < 2) emptyList()
    else {
      val fests = SUPPORTED_CALENDAR_YEARS.flatMap { FestivalDatabase.curatedForYear(it) }
        .filter { it.nameBn.contains(q, true) || it.nameEn.contains(q, true) || it.shortNoteBn.contains(q, true) }
        .take(10)
        .map { GlobalSearchHit.FestivalHit(it) }
      val holidays = BangladeshHolidayDatabase.HOLIDAYS
        .filter { it.nameBn.contains(q, true) || it.nameEn.contains(q, true) || it.descriptionBn.contains(q, true) }
        .take(10)
        .map { GlobalSearchHit.HolidayHit(it.date, it.nameBn, it.descriptionBn, it.id) }
      val mantras = DevotionalMantraDatabase.MANTRAS
        .filter { it.titleBn.contains(q, true) || it.textBn.contains(q, true) || it.deityOrOccasionBn.contains(q, true) }
        .take(6)
        .map { GlobalSearchHit.MantraHit(it.id, it.titleBn, it.categoryBn, it.deityOrOccasionBn) }
      val folklore = (TideAndFolkloreDatabase.TIL_TATTWA + TideAndFolkloreDatabase.TIKTIKI_TATTWA)
        .filter { it.bodyPartOrCueBn.contains(q, true) || it.traditionalMeaningBn.contains(q, true) }
        .take(6)
        .map { GlobalSearchHit.FolkloreHit(it.id, it.categoryBn, it.traditionalMeaningBn, it.bodyPartOrCueBn) }
      val noteHits = notes
        .filter { it.noteText.contains(q, true) }
        .take(6)
        .map { GlobalSearchHit.NoteHit(it.dateIso, it.noteText) }
      fests + holidays + mantras + noteHits + folklore
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = glass.solidModalSurface,
        border = BorderStroke(1.dp, glass.specularBorderTop),
        shadowElevation = 14.dp,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("গ্লোবাল পঞ্জিকা অনুসন্ধান", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
              Icon(Icons.Outlined.Close, contentDescription = "বন্ধ")
            }
          }

          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("global_search_input"),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
              if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) {
                  Icon(Icons.Outlined.Close, contentDescription = "অনুসন্ধান মুছুন")
                }
              }
            },
            placeholder = { Text("পূজা, ছুটি, মন্ত্র বা নোট লিখুন...") },
          )

          if (query.trim().length < 2) {
            Text(
              "অন্তত ২টি অক্ষর লিখে ২০২৫–২০৩০ সালের উৎসব, সরকারি ছুটি, মন্ত্র, লোকবিশ্বাস এবং আপনার নোট একসাথে খুঁজুন।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else if (hits.isEmpty()) {
            Text(
              "কোনো ফলাফল পাওয়া যায়নি।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(hits, key = { it.key }) { hit ->
                GlassInnerCard(
                  modifier = Modifier.fillMaxWidth(),
                  onClick = {
                    when (hit) {
                      is GlobalSearchHit.FestivalHit -> {
                        onDismiss()
                        onOpenFestival(hit.festival)
                      }
                      is GlobalSearchHit.HolidayHit -> {
                        onDismiss()
                        onOpenDate(hit.date)
                      }
                      is GlobalSearchHit.MantraHit -> {
                        onDismiss()
                        onOpenMantras()
                      }
                      is GlobalSearchHit.NoteHit -> {
                        onDismiss()
                        runCatching { LocalDate.parse(hit.dateIso) }.getOrNull()?.let(onOpenDate)
                      }
                      is GlobalSearchHit.FolkloreHit -> {
                        onDismiss()
                        onOpenFolklore()
                      }
                    }
                  },
                ) {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassPillBadge(text = hit.badgeBn)
                    Text(hit.titleBn, style = MaterialTheme.typography.titleSmall)
                    Text(hit.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = onDismiss) { Text("বন্ধ") }
          }
        }
      }
    }
  }
}
