package com.example.data.model

import java.net.URI
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class Supermarket(
    val displayName: String,
    val colorHex: String,
    val emoji: String
) {
    MERCADONA("Mercadona", "#007A3D", "🛒"),
    CARREFOUR("Carrefour", "#004E98", "🛍️"),
    LIDL("Lidl", "#0050AA", "🟡"),
    OTRO("Otro", "#64748B", "🏪");

    companion object {
        fun fromString(value: String): Supermarket {
            if (value.equals("Alcampo", ignoreCase = true)) return MERCADONA
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: MERCADONA
        }
    }
}

enum class ItemPriority(
    val displayName: String,
    val badgeText: String,
    val colorHex: String
) {
    NORMAL("Normal", "Normal", "#475569"),
    URGENTE("Urgente", "⚡ Urgente", "#DC2626"),
    CLUB("Club", "⭐ Club", "#7C3AED");

    companion object {
        fun fromString(value: String): ItemPriority {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NORMAL
        }
    }
}

enum class MealType(val displayName: String, val emoji: String) {
    DESAYUNO("Desayuno", "🥐"),
    COMIDA("Comida", "🍲"),
    MERIENDA("Merienda", "🍎"),
    CENA("Cena", "🥗");

    companion object {
        val plannerTypes: List<MealType> = listOf(COMIDA, CENA)

        fun fromString(value: String): MealType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: COMIDA
        }
    }
}

enum class TaskPriority(val displayName: String, val colorHex: String) {
    ALTA("Alta", "#DC2626"),
    MEDIA("Media", "#F59E0B"),
    BAJA("Baja", "#10B981");

    companion object {
        fun fromString(value: String): TaskPriority {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIA
        }
    }
}

enum class EventCategory(val displayName: String, val emoji: String, val colorHex: String) {
    GENERAL("General", "📌", "#3B82F6"),
    ESCUELA("Colegio", "🎒", "#8B5CF6"),
    TRABAJO("Trabajo", "💼", "#0284C7"),
    SALUD("Médico", "🩺", "#EF4444"),
    EXTRAESCOLAR("Extraescolar", "⚽", "#10B981"),
    OCIO("Ocio familiar", "🎉", "#F59E0B"),
    HOGAR("Hogar", "🏠", "#6366F1");

    companion object {
        fun fromString(value: String): EventCategory {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: GENERAL
        }
    }
}

enum class CategoryScope(val displayName: String, val emoji: String) {
    EVENT("Agenda", "📅"),
    TASK("Tareas", "✅"),
    SHOPPING("Compra", "🛒"),
    RECIPE("Recetas", "📖")
}

data class DefaultCategoryTemplate(
    val idSuffix: String,
    val scope: CategoryScope,
    val name: String,
    val emoji: String,
    val colorHex: String
)

object DefaultCategories {
    val all: List<DefaultCategoryTemplate> = listOf(
        // Agenda
        DefaultCategoryTemplate("ev_general", CategoryScope.EVENT, "General", "📌", "#3B82F6"),
        DefaultCategoryTemplate("ev_colegio", CategoryScope.EVENT, "Colegio", "🎒", "#8B5CF6"),
        DefaultCategoryTemplate("ev_trabajo", CategoryScope.EVENT, "Trabajo", "💼", "#0284C7"),
        DefaultCategoryTemplate("ev_medico", CategoryScope.EVENT, "Médico", "🩺", "#EF4444"),
        DefaultCategoryTemplate("ev_extraescolar", CategoryScope.EVENT, "Extraescolar", "⚽", "#10B981"),
        DefaultCategoryTemplate("ev_ocio", CategoryScope.EVENT, "Ocio familiar", "🎉", "#F59E0B"),
        DefaultCategoryTemplate("ev_hogar", CategoryScope.EVENT, "Hogar", "🏠", "#6366F1"),
        // Tareas
        DefaultCategoryTemplate("tk_hogar", CategoryScope.TASK, "Hogar", "🏠", "#1B4D3E"),
        DefaultCategoryTemplate("tk_colegio", CategoryScope.TASK, "Colegio", "🎒", "#8B5CF6"),
        DefaultCategoryTemplate("tk_coche", CategoryScope.TASK, "Coche", "🚗", "#0284C7"),
        DefaultCategoryTemplate("tk_deporte", CategoryScope.TASK, "Deporte", "⚽", "#10B981"),
        DefaultCategoryTemplate("tk_compras", CategoryScope.TASK, "Compras", "🛒", "#C25934"),
        DefaultCategoryTemplate("tk_mascotas", CategoryScope.TASK, "Mascotas", "🐾", "#D97706"),
        DefaultCategoryTemplate("tk_salud", CategoryScope.TASK, "Salud", "🩺", "#EF4444"),
        // Compra
        DefaultCategoryTemplate("sh_despensa", CategoryScope.SHOPPING, "Despensa", "🥫", "#8C6239"),
        DefaultCategoryTemplate("sh_lacteos", CategoryScope.SHOPPING, "Lácteos", "🥛", "#0284C7"),
        DefaultCategoryTemplate("sh_frutas", CategoryScope.SHOPPING, "Frutas y Verduras", "🥬", "#157A4B"),
        DefaultCategoryTemplate("sh_carniceria", CategoryScope.SHOPPING, "Carnicería", "🥩", "#B9382C"),
        DefaultCategoryTemplate("sh_pescaderia", CategoryScope.SHOPPING, "Pescadería", "🐟", "#1D4E89"),
        DefaultCategoryTemplate("sh_limpieza", CategoryScope.SHOPPING, "Limpieza", "🧼", "#0D9488"),
        DefaultCategoryTemplate("sh_panaderia", CategoryScope.SHOPPING, "Panadería", "🥖", "#D97706"),
        DefaultCategoryTemplate("sh_bebidas", CategoryScope.SHOPPING, "Bebidas", "🧃", "#6D3FB8"),
        DefaultCategoryTemplate("sh_congelados", CategoryScope.SHOPPING, "Congelados", "🧊", "#2847D6"),
        // Recetas
        DefaultCategoryTemplate("rc_principal", CategoryScope.RECIPE, "Plato principal", "🍽️", "#1B4D3E"),
        DefaultCategoryTemplate("rc_primeros", CategoryScope.RECIPE, "Primeros Platos", "🥣", "#0D9488"),
        DefaultCategoryTemplate("rc_guisos", CategoryScope.RECIPE, "Guisos", "🍲", "#C25934"),
        DefaultCategoryTemplate("rc_pastas", CategoryScope.RECIPE, "Pastas", "🍝", "#D97706"),
        DefaultCategoryTemplate("rc_cenas", CategoryScope.RECIPE, "Cenas Rápidas", "🍳", "#2847D6"),
        DefaultCategoryTemplate("rc_postres", CategoryScope.RECIPE, "Postres", "🧁", "#6D3FB8"),
        DefaultCategoryTemplate("rc_ensaladas", CategoryScope.RECIPE, "Ensaladas", "🥗", "#157A4B")
    )

    fun forScope(scope: CategoryScope): List<FamilyCategory> {
        return all.filter { it.scope == scope }.map {
            FamilyCategory(
                id = "default_${it.idSuffix}",
                scope = it.scope.name,
                name = it.name,
                emoji = it.emoji,
                colorHex = it.colorHex
            )
        }
    }
}

object ShoppingOfferPresets {
    val presets: List<String> = listOf(
        "2x1",
        "3x2",
        "2ª ud al 70%",
        "2ª ud al 50%",
        "-20% dto.",
        "-30% dto.",
        "-50% dto.",
        "Cupón Club",
        "Pack ahorro"
    )
}

object EventReminderOptions {
    val options: List<Pair<Int, String>> = listOf(
        0 to "A la hora",
        15 to "15 min",
        30 to "30 min",
        60 to "1 hora",
        1440 to "1 día",
        2880 to "2 días",
        4320 to "3 días",
        10080 to "1 semana"
    )

    fun formatShort(minutes: Int): String = when (minutes) {
        0 -> "A la hora"
        15 -> "15 min"
        30 -> "30 min"
        60 -> "1 hora"
        1440 -> "1 día"
        2880 -> "2 días"
        4320 -> "3 días"
        10080 -> "1 sem."
        else -> if (minutes >= 1440) "${minutes / 1440} días" else "$minutes min"
    }
}

data class RecipeIngredient(
    val name: String = "",
    val quantity: String = "",
    val unit: String = "ud"
)

object RecipeFormatters {
    val units: List<String> = listOf("ud", "g", "kg", "L", "ml", "cdas", "cdtas", "tazas", "pizca")

    fun formatIngredients(items: List<RecipeIngredient>): String {
        return items
            .map { it.copy(name = it.name.trim(), quantity = it.quantity.trim(), unit = it.unit.trim().ifBlank { "ud" }) }
            .filter { it.name.isNotBlank() }
            .joinToString("\n") { ing ->
                val qtyPart = ing.quantity.ifBlank { "1" }
                "$qtyPart ${ing.unit} · ${ing.name}"
            }
    }

    fun parseIngredients(raw: String): List<RecipeIngredient> {
        val lines = raw.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return listOf(RecipeIngredient())
        return lines.map { line ->
            val dotIdx = line.indexOf(" · ")
            if (dotIdx > 0) {
                val left = line.substring(0, dotIdx).trim()
                val name = line.substring(dotIdx + 3).trim()
                val parts = left.split(Regex("\\s+"), limit = 2)
                val qty = parts.getOrNull(0) ?: "1"
                val unit = parts.getOrNull(1)?.takeIf { it in units } ?: parts.getOrNull(1) ?: "ud"
                RecipeIngredient(name = name, quantity = qty, unit = unit)
            } else {
                val m = Regex("^(\\d+(?:[.,]\\d+)?)\\s*(kg|ml|ud|g|l|cdas?|tazas?|pizca)?\\s+(.+)$", RegexOption.IGNORE_CASE)
                    .find(line)
                if (m != null) {
                    val qty = m.groupValues[1]
                    val rawUnit = m.groupValues[2]
                    val normalizedUnit = when (rawUnit.lowercase()) {
                        "l" -> "L"
                        "g", "kg", "ml", "ud", "pizca" -> rawUnit.lowercase()
                        "cda", "cdas" -> "cdas"
                        "taza", "tazas" -> "tazas"
                        else -> "ud"
                    }
                    RecipeIngredient(
                        name = m.groupValues[3].trim(),
                        quantity = qty,
                        unit = normalizedUnit
                    )
                } else {
                    RecipeIngredient(name = line, quantity = "1", unit = "ud")
                }
            }
        }
    }

    fun formatQuantityNumber(value: Double): String {
        if (!value.isFinite() || value <= 0.0) return "1"
        val rounded = Math.round(value * 100.0) / 100.0
        val effective = if (rounded <= 0.0) 0.01 else rounded
        val asLong = effective.toLong()
        return if (kotlin.math.abs(effective - asLong.toDouble()) < 0.005) {
            asLong.toString()
        } else {
            String.format(Locale.US, "%.2f", effective)
                .trimEnd('0')
                .trimEnd('.')
        }
    }

    fun scaleIngredient(
        ing: RecipeIngredient,
        fromServings: Int,
        toServings: Int
    ): RecipeIngredient {
        val cleanName = ing.name.trim()
        if (cleanName.isBlank()) return ing
        val from = fromServings.coerceAtLeast(1)
        val to = toServings.coerceAtLeast(1)
        if (from == to) return ing
        val cleanUnit = ing.unit.trim().ifBlank { "ud" }
        if (cleanUnit.equals("pizca", ignoreCase = true)) {
            return ing.copy(name = cleanName, unit = cleanUnit)
        }
        val parsedQty = ing.quantity.trim()
            .ifBlank { "1" }
            .replace(",", ".")
            .toDoubleOrNull()
            ?: return ing
        val scaled = parsedQty * (to.toDouble() / from.toDouble())
        return ing.copy(
            name = cleanName,
            quantity = formatQuantityNumber(scaled),
            unit = cleanUnit
        )
    }

    fun scaleIngredients(raw: String, fromServings: Int, toServings: Int): String {
        if (raw.isBlank()) return ""
        val parsed = parseIngredients(raw).filter { it.name.isNotBlank() }
        if (parsed.isEmpty()) return ""
        val scaled = parsed.map { scaleIngredient(it, fromServings, toServings) }
        return formatIngredients(scaled)
    }

    fun scaleIngredientLines(raw: String, fromServings: Int, toServings: Int): List<String> {
        val lines = raw.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()
        return lines.map { line ->
            val parsed = parseIngredients(line).firstOrNull { it.name.isNotBlank() }
            if (parsed == null) {
                line
            } else {
                val scaled = scaleIngredient(parsed, fromServings, toServings)
                val qtyPart = scaled.quantity.ifBlank { "1" }
                val unitPart = scaled.unit.ifBlank { "ud" }
                "$qtyPart $unitPart · ${scaled.name}"
            }
        }
    }

    fun parseIngredientForShopping(raw: String): Triple<String, Double, String> {
        val trimmed = raw.trim()
        val dotIdx = trimmed.indexOf(" · ")
        if (dotIdx > 0) {
            val left = trimmed.substring(0, dotIdx).trim()
            val name = trimmed.substring(dotIdx + 3).trim().ifBlank { trimmed }
            val parts = left.split(Regex("\\s+"), limit = 2)
            val qty = parts.getOrNull(0)?.replace(",", ".")?.toDoubleOrNull()?.coerceIn(0.01, 10000.0) ?: 1.0
            val unit = parts.getOrNull(1)?.trim()?.take(20)?.ifBlank { "ud" } ?: "ud"
            return Triple(name.take(120), qty, unit)
        }
        return Triple(trimmed.take(120), 1.0, "ud")
    }

    fun formatSteps(steps: List<String>): String {
        return steps
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapIndexed { idx, step ->
                val clean = step.replaceFirst(Regex("^\\d+[.)]\\s*"), "").trim()
                "${idx + 1}. $clean"
            }
            .joinToString("\n")
    }

    fun parseSteps(raw: String): List<String> {
        val lines = raw.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return listOf("")
        return lines.map { it.replaceFirst(Regex("^\\d+[.)]\\s*"), "").trim() }
    }
}

object EventDateUtils {
    fun dayKey(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.get(Calendar.YEAR) * 10000L +
            (cal.get(Calendar.MONTH) + 1) * 100L +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    fun normalizeNoonMillis(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun shortDate(epochMillis: Long): String {
        return SimpleDateFormat("d MMM", Locale("es", "ES")).format(Date(epochMillis))
    }

    fun dateKeyString(epochMillis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMillis))
    }

    fun weekMondayMillis(epochMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val offsetFromMonday = if (dow == Calendar.SUNDAY) 6 else dow - 2
        cal.add(Calendar.DAY_OF_YEAR, -offsetFromMonday)
        return cal.timeInMillis
    }

    fun weekMondayKey(epochMillis: Long = System.currentTimeMillis()): String {
        return dateKeyString(weekMondayMillis(epochMillis))
    }

    fun parseDateKeyNoonMillis(dateKey: String): Long? {
        if (dateKey.length != 10) return null
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(dateKey)
        }.getOrNull() ?: return null
        return normalizeNoonMillis(parsed.time)
    }
}

object WorkShiftUtils {
    fun shiftForWeekMonday(
        weekMondayMillis: Long,
        anchorMondayKey: String,
        anchorShift: String
    ): String? {
        val normalizedAnchorShift = when {
            anchorShift.equals("M", ignoreCase = true) -> "M"
            anchorShift.equals("T", ignoreCase = true) -> "T"
            else -> return null
        }
        val anchorMillis = EventDateUtils.parseDateKeyNoonMillis(anchorMondayKey) ?: return null
        val rowMondayMillis = EventDateUtils.weekMondayMillis(weekMondayMillis)
        val daysDiff = Math.round((rowMondayMillis - anchorMillis) / 86_400_000.0)
        val weeksDiff = Math.floorDiv(daysDiff, 7L)
        val isEven = Math.floorMod(weeksDiff, 2L) == 0L
        return if (isEven) normalizedAnchorShift else if (normalizedAnchorShift == "M") "T" else "M"
    }
}

fun CalendarEvent.coversDayKey(targetKey: Long): Boolean {
    val startKey = EventDateUtils.dayKey(dateEpochMillis)
    val endKey = if (endDateEpochMillis > 0L) EventDateUtils.dayKey(endDateEpochMillis) else startKey
    if (targetKey in minOf(startKey, endKey)..maxOf(startKey, endKey)) return true
    return extraDatesEpochMillis.any { EventDateUtils.dayKey(it) == targetKey }
}

fun CalendarEvent.resolvedReminders(): List<Int> {
    return if (reminderMinutesList.isNotEmpty()) reminderMinutesList.distinct().sorted()
    else listOf(reminderMinutesBefore)
}

fun CalendarEvent.formatSpanSummary(baseFormatted: String): String {
    val startKey = EventDateUtils.dayKey(dateEpochMillis)
    val endKey = if (endDateEpochMillis > 0L) EventDateUtils.dayKey(endDateEpochMillis) else startKey
    val hasRange = endKey > startKey
    val extraCount = extraDatesEpochMillis.count { EventDateUtils.dayKey(it) != startKey }
    return when {
        hasRange && extraCount > 0 ->
            "$baseFormatted → ${EventDateUtils.shortDate(endDateEpochMillis)} (+$extraCount)"
        hasRange ->
            "$baseFormatted → ${EventDateUtils.shortDate(endDateEpochMillis)}"
        extraCount > 0 ->
            "$baseFormatted (+$extraCount días)"
        else -> baseFormatted
    }
}

sealed class LinkValidationResult {
    data object Empty : LinkValidationResult()
    data class Valid(val normalizedUrl: String) : LinkValidationResult()
    data class Invalid(val errorMessage: String) : LinkValidationResult()
}

object LinkUtils {
    const val MAX_LINK_LENGTH = 500
    private val EXPLICIT_SCHEME_REGEX = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):(.*)$")

    fun validateAndNormalize(raw: String): LinkValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return LinkValidationResult.Empty
        if (trimmed.any { it.isWhitespace() }) {
            return LinkValidationResult.Invalid("El enlace no puede contener espacios")
        }

        val schemeMatch = EXPLICIT_SCHEME_REGEX.matchEntire(trimmed)
        val candidate = if (schemeMatch != null) {
            val scheme = schemeMatch.groupValues[1].lowercase(Locale.US)
            val rest = schemeMatch.groupValues[2]
            if (scheme != "http" && scheme != "https") {
                return LinkValidationResult.Invalid("Solo se permiten enlaces web (http:// o https://)")
            }
            if (!rest.startsWith("//")) {
                return LinkValidationResult.Invalid("Formato de enlace no válido (usa https://...)")
            }
            "$scheme:$rest"
        } else {
            "https://$trimmed"
        }

        if (candidate.length > MAX_LINK_LENGTH) {
            return LinkValidationResult.Invalid("El enlace es demasiado largo (máximo $MAX_LINK_LENGTH caracteres)")
        }

        val uri = runCatching { URI(candidate) }.getOrNull()
            ?: return LinkValidationResult.Invalid("El formato del enlace no es válido")

        val scheme = uri.scheme?.lowercase(Locale.US)
        val host = uri.host?.trim().orEmpty()
        if (scheme !in setOf("http", "https") ||
            host.isBlank() ||
            !host.contains('.') ||
            host.startsWith('.') ||
            host.endsWith('.')
        ) {
            return LinkValidationResult.Invalid("Introduce una dirección web válida (ej: https://amazon.es/...)")
        }

        return LinkValidationResult.Valid(candidate)
    }

    fun isSafeHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_LINK_LENGTH || trimmed.any { it.isWhitespace() }) {
            return false
        }
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US)
        val host = uri.host?.trim().orEmpty()
        return scheme in setOf("http", "https") &&
            host.isNotBlank() &&
            host.contains('.') &&
            !host.startsWith('.') &&
            !host.endsWith('.')
    }

    fun displayLabel(raw: String): String {
        val normalized = when (val res = validateAndNormalize(raw)) {
            is LinkValidationResult.Valid -> res.normalizedUrl
            else -> return "Ver enlace"
        }
        val host = runCatching { URI(normalized).host }.getOrNull().orEmpty()
            .removePrefix("www.")
        return host.ifBlank { "Ver enlace" }
    }
}

enum class CleaningZone(val displayName: String, val emoji: String) {
    COCINA("Cocina", "🍳"),
    BANO("Baño", "🚿"),
    SALON("Salón", "🛋️"),
    DORMITORIO("Dormitorio", "🛏️"),
    LAVANDERIA("Lavandería", "🧺"),
    TERRAZA("Terraza", "🌿"),
    GENERAL("General", "✨");

    companion object {
        fun fromString(value: String): CleaningZone {
            return entries.firstOrNull {
                it.displayName.equals(value.trim(), ignoreCase = true) ||
                    it.name.equals(value.trim(), ignoreCase = true)
            } ?: GENERAL
        }
    }
}

enum class CleaningFrequency(val days: Int, val label: String, val shortLabel: String) {
    DIARIA(1, "Todos los días", "Diaria"),
    CADA_3_DIAS(3, "Cada 3 días", "Cada 3 d"),
    SEMANAL(7, "Semanal (cada 7 d)", "Semanal"),
    QUINCENAL(14, "Quincenal (cada 14 d)", "Quincenal"),
    MENSUAL(30, "Mensual (cada 30 d)", "Mensual"),
    PUNTUAL(0, "Solo una vez", "Puntual");

    companion object {
        fun fromDays(days: Int): CleaningFrequency {
            return entries.firstOrNull { it.days == days }
                ?: when {
                    days <= 0 -> PUNTUAL
                    days == 1 -> DIARIA
                    days <= 4 -> CADA_3_DIAS
                    days <= 10 -> SEMANAL
                    days <= 20 -> QUINCENAL
                    else -> MENSUAL
                }
        }
    }
}

data class CleaningStarterTemplate(
    val title: String,
    val zone: CleaningZone,
    val frequency: CleaningFrequency,
    val notes: String = ""
)

object CleaningUtils {
    private const val ONE_DAY_MILLIS = 86_400_000.0

    val starterTemplates: List<CleaningStarterTemplate> = listOf(
        CleaningStarterTemplate("Limpiar encimera, fregadero y placa", CleaningZone.COCINA, CleaningFrequency.DIARIA),
        CleaningStarterTemplate("Sacar basura y reciclaje", CleaningZone.COCINA, CleaningFrequency.CADA_3_DIAS),
        CleaningStarterTemplate("Limpiar baño, espejo y sanitarios", CleaningZone.BANO, CleaningFrequency.SEMANAL),
        CleaningStarterTemplate("Aspirar y fregar salón y pasillo", CleaningZone.SALON, CleaningFrequency.SEMANAL),
        CleaningStarterTemplate("Cambiar sábanas y ventilar", CleaningZone.DORMITORIO, CleaningFrequency.QUINCENAL),
        CleaningStarterTemplate("Limpiar filtros, lavadora o campana", CleaningZone.LAVANDERIA, CleaningFrequency.MENSUAL)
    )

    fun daysSinceLastDone(task: CleaningTask, nowMillis: Long = System.currentTimeMillis()): Int? {
        if (task.lastCompletedEpochMillis <= 0L) return null
        val todayNoon = EventDateUtils.normalizeNoonMillis(nowMillis)
        val lastNoon = EventDateUtils.normalizeNoonMillis(task.lastCompletedEpochMillis)
        return Math.round((todayNoon - lastNoon) / ONE_DAY_MILLIS).toInt().coerceAtLeast(0)
    }

    fun isDueNow(task: CleaningTask, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (task.frequencyDays <= 0) return !task.completed
        val daysSince = daysSinceLastDone(task, nowMillis) ?: return true
        return daysSince >= task.frequencyDays
    }

    fun daysUntilDue(task: CleaningTask, nowMillis: Long = System.currentTimeMillis()): Int {
        if (task.frequencyDays <= 0) return if (task.completed) 999 else 0
        val daysSince = daysSinceLastDone(task, nowMillis) ?: return 0
        return task.frequencyDays - daysSince
    }

    fun statusLabel(task: CleaningTask, nowMillis: Long = System.currentTimeMillis()): String {
        if (task.frequencyDays <= 0) {
            return if (task.completed) "Completada" else "Pendiente"
        }
        if (task.lastCompletedEpochMillis <= 0L) return "Pendiente"
        val remaining = daysUntilDue(task, nowMillis)
        return when {
            remaining < 0 -> "Atrasada ${-remaining} d"
            remaining == 0 -> "Toca hoy"
            remaining == 1 -> "Toca mañana"
            else -> "En $remaining días"
        }
    }

    fun lastDoneLabel(task: CleaningTask, nowMillis: Long = System.currentTimeMillis()): String {
        val daysSince = daysSinceLastDone(task, nowMillis) ?: return ""
        val whenPart = when (daysSince) {
            0 -> "Hoy"
            1 -> "Ayer"
            else -> "Hace $daysSince días"
        }
        val who = task.lastCompletedByName.trim()
        return if (who.isNotEmpty()) "$whenPart por $who" else whenPart
    }

    fun sortForDisplay(tasks: List<CleaningTask>, nowMillis: Long = System.currentTimeMillis()): List<CleaningTask> {
        return tasks.sortedWith(
            compareBy<CleaningTask> { !isDueNow(it, nowMillis) }
                .thenBy { daysUntilDue(it, nowMillis) }
                .thenBy { it.zone.lowercase() }
                .thenBy { it.title.lowercase() }
        )
    }
}


