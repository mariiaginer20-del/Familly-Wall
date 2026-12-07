package com.example

import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.CleaningUtils
import com.example.data.model.CleaningZone
import com.example.data.model.EventDateUtils
import com.example.data.model.LinkUtils
import com.example.data.model.LinkValidationResult
import com.example.data.model.MacroDominance
import com.example.data.model.MacroIngredient
import com.example.data.model.MacroSolver
import com.example.data.model.MacroTriple
import com.example.data.model.MealPlan
import com.example.data.model.ProductHistoryEntry
import com.example.data.model.RecipeFormatters
import com.example.data.model.ShoppingItem
import com.example.data.model.Supermarket
import com.example.data.model.WorkShiftUtils
import com.example.data.model.formatReferenceLabel
import com.example.ui.ShoppingItemDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun macroSolver_isUnitInvariantAcross75gAnd100g() {
    val target = MacroTriple(carbsG = 78.0, proteinG = 46.0, fatG = 12.0)

    val rice100g = MacroIngredient(
      id = "rice_100",
      name = "Arroz",
      referenceQuantity = 100.0,
      referenceUnit = "g",
      carbsPerRef = 78.0,
      proteinPerRef = 7.0,
      fatPerRef = 0.6,
      carbsPer100g = 78.0,
      proteinPer100g = 7.0,
      fatPer100g = 0.6
    )
    val rice75g = MacroIngredient(
      id = "rice_75",
      name = "Arroz",
      referenceQuantity = 75.0,
      referenceUnit = "g",
      carbsPerRef = 58.5,
      proteinPerRef = 5.25,
      fatPerRef = 0.45,
      carbsPer100g = 78.0,
      proteinPer100g = 7.0,
      fatPer100g = 0.6
    )
    val chicken100g = MacroIngredient(
      id = "chicken",
      name = "Pollo",
      referenceQuantity = 100.0,
      referenceUnit = "g",
      carbsPerRef = 0.0,
      proteinPerRef = 23.0,
      fatPerRef = 1.5,
      carbsPer100g = 0.0,
      proteinPer100g = 23.0,
      fatPer100g = 1.5
    )

    val res100 = MacroSolver.calculate(listOf(rice100g, chicken100g), target)
    val res75 = MacroSolver.calculate(listOf(rice75g, chicken100g), target)

    assertEquals(res100.portions[0].amount, res75.portions[0].amount, 1.0)
    assertEquals(res100.portions[1].amount, res75.portions[1].amount, 1.0)
    assertEquals("75 g", rice75g.formatReferenceLabel())
  }

  @Test
  fun macroSolver_handlesLitersAndUnitsCleanly() {
    val target = MacroTriple(carbsG = 24.0, proteinG = 28.0, fatG = 22.0)

    val milk1L = MacroIngredient(
      id = "milk_1l",
      name = "Leche entera",
      referenceQuantity = 1.0,
      referenceUnit = "L",
      carbsPerRef = 48.0,
      proteinPerRef = 32.0,
      fatPerRef = 36.0
    )
    val eggs1Ud = MacroIngredient(
      id = "egg_1ud",
      name = "Huevo M",
      referenceQuantity = 1.0,
      referenceUnit = "ud",
      carbsPerRef = 0.5,
      proteinPerRef = 6.5,
      fatPerRef = 5.5
    )

    val result = MacroSolver.calculate(listOf(milk1L, eggs1Ud), target)
    val milkPortion = result.portions[0]
    val eggPortion = result.portions[1]

    assertTrue(milkPortion.unit == "ml" || milkPortion.unit == "L")
    assertTrue(milkPortion.amount > 0.0)
    assertEquals("ud", eggPortion.unit)
    assertTrue(eggPortion.amount > 0.0)
    assertTrue(MacroSolver.hasMacro(milk1L, MacroDominance.CARB))
    assertTrue(MacroSolver.hasMacro(eggs1Ud, MacroDominance.PROTEIN))
    assertTrue(MacroSolver.hasMacro(eggs1Ud, MacroDominance.FAT))
  }

  @Test
  fun macroIngredient_legacyDocWithoutPerRefFieldsStillWorks() {
    val legacy = MacroIngredient(
      id = "legacy",
      name = "Avena",
      carbsPer100g = 60.0,
      proteinPer100g = 13.5,
      fatPer100g = 7.0
    )
    val res = MacroSolver.calculate(listOf(legacy), MacroTriple(carbsG = 60.0, proteinG = 14.0, fatG = 7.0))
    assertEquals("g", res.portions[0].unit)
    assertEquals(100.0, res.portions[0].amount, 2.0)
  }

  @Test
  fun shoppingDefaults_useCarrefourAndMealPlanSupportsAdditionalDish() {
    assertEquals("Carrefour", ShoppingItem().supermarket)
    assertEquals("Carrefour", ProductHistoryEntry().lastSupermarket)
    assertEquals(Supermarket.CARREFOUR, ShoppingItemDraft(name = "Leche").supermarket)

    val mealPlan = MealPlan(dishName = "Pollo con arroz", additionalDishName = "Ensalada de atún")
    assertEquals("Pollo con arroz", mealPlan.dishName)
    assertEquals("Ensalada de atún", mealPlan.additionalDishName)
    assertNull(mealPlan.additionalRecipeId)
  }

  @Test
  fun workShiftUtils_alternatesMorningAndAfternoonWeeksCorrectly() {
    // 2026-11-30 is Monday
    val anchorMondayKey = "2026-11-30"
    val anchorNoon = EventDateUtils.parseDateKeyNoonMillis(anchorMondayKey)!!
    val wednesdaySameWeek = EventDateUtils.parseDateKeyNoonMillis("2026-12-02")!!
    val nextMonday = EventDateUtils.parseDateKeyNoonMillis("2026-12-07")!!
    val twoWeeksLater = EventDateUtils.parseDateKeyNoonMillis("2026-12-14")!!
    val prevMonday = EventDateUtils.parseDateKeyNoonMillis("2026-11-23")!!

    assertEquals(anchorMondayKey, EventDateUtils.weekMondayKey(wednesdaySameWeek))
    assertEquals("M", WorkShiftUtils.shiftForWeekMonday(anchorNoon, anchorMondayKey, "M"))
    assertEquals("M", WorkShiftUtils.shiftForWeekMonday(wednesdaySameWeek, anchorMondayKey, "M"))
    assertEquals("T", WorkShiftUtils.shiftForWeekMonday(nextMonday, anchorMondayKey, "M"))
    assertEquals("M", WorkShiftUtils.shiftForWeekMonday(twoWeeksLater, anchorMondayKey, "M"))
    assertEquals("T", WorkShiftUtils.shiftForWeekMonday(prevMonday, anchorMondayKey, "M"))

    assertEquals("T", WorkShiftUtils.shiftForWeekMonday(anchorNoon, anchorMondayKey, "T"))
    assertEquals("M", WorkShiftUtils.shiftForWeekMonday(nextMonday, anchorMondayKey, "T"))
    assertNull(WorkShiftUtils.shiftForWeekMonday(anchorNoon, "invalid-date", "M"))
    assertNull(WorkShiftUtils.shiftForWeekMonday(anchorNoon, anchorMondayKey, "X"))
  }

  @Test
  fun recipeFormatters_normalizesToOneServingAndScalesForDiners() {
    val fourPersonIngredients = listOf(
      "400 g · Arroz",
      "1 L · Caldo",
      "2 ud · Huevos",
      "100 ml · Aceite",
      "1 pizca · Azafrán"
    ).joinToString("\n")

    val perOne = RecipeFormatters.scaleIngredients(fourPersonIngredients, fromServings = 4, toServings = 1)
    assertEquals(
      listOf(
        "100 g · Arroz",
        "0.25 L · Caldo",
        "0.5 ud · Huevos",
        "25 ml · Aceite",
        "1 pizca · Azafrán"
      ),
      perOne.split("\n")
    )

    val forThree = RecipeFormatters.scaleIngredientLines(perOne, fromServings = 1, toServings = 3)
    assertEquals(
      listOf(
        "300 g · Arroz",
        "0.75 L · Caldo",
        "1.5 ud · Huevos",
        "75 ml · Aceite",
        "1 pizca · Azafrán"
      ),
      forThree
    )

    val backToFour = RecipeFormatters.scaleIngredientLines(perOne, fromServings = 1, toServings = 4)
    assertEquals(
      listOf(
        "400 g · Arroz",
        "1 L · Caldo",
        "2 ud · Huevos",
        "100 ml · Aceite",
        "1 pizca · Azafrán"
      ),
      backToFour
    )

    val parsed = RecipeFormatters.parseIngredientForShopping("0.25 L · Caldo")
    assertEquals(Triple("Caldo", 0.25, "L"), parsed)
  }

  @Test
  fun linkUtils_validatesNormalizesAndBlocksUnsafeSchemes() {
    assertEquals(LinkValidationResult.Empty, LinkUtils.validateAndNormalize("   "))

    assertEquals(
      LinkValidationResult.Valid("https://www.amazon.es/dp/B001"),
      LinkUtils.validateAndNormalize("https://www.amazon.es/dp/B001")
    )
    assertEquals(
      LinkValidationResult.Valid("https://amazon.es/dp/B001"),
      LinkUtils.validateAndNormalize("  amazon.es/dp/B001  ")
    )
    assertEquals(
      LinkValidationResult.Valid("http://tienda.ejemplo.com/item?id=5"),
      LinkUtils.validateAndNormalize("HTTP://tienda.ejemplo.com/item?id=5")
    )

    assertTrue(LinkUtils.validateAndNormalize("javascript:alert(1)") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("data:text/html,<script>") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("file:///etc/passwd") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("intent://scan/#Intent;end") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("https://amazon.es/espacio mal") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("solo texto sin dominio") is LinkValidationResult.Invalid)
    assertTrue(LinkUtils.validateAndNormalize("https://example.com/" + "a".repeat(500)) is LinkValidationResult.Invalid)

    assertTrue(LinkUtils.isSafeHttpUrl("https://www.elcorteingles.es/producto"))
    assertEquals("elcorteingles.es", LinkUtils.displayLabel("https://www.elcorteingles.es/producto"))
    assertEquals("amazon.es", LinkUtils.displayLabel("amazon.es/dp/123"))

    val shopWithLink = ShoppingItem(name = "Aceite", link = "https://www.carrefour.es/aceite")
    assertEquals("https://www.carrefour.es/aceite", shopWithLink.link)
    assertEquals("", ShoppingItemDraft(name = "Pan").link)
  }

  @Test
  fun cleaningUtils_tracksCalendarRecurrenceDueDatesAndSorting() {
    val dayOne = EventDateUtils.parseDateKeyNoonMillis("2026-12-01")!!
    val dayTwo = EventDateUtils.parseDateKeyNoonMillis("2026-12-02")!!
    val dayFour = EventDateUtils.parseDateKeyNoonMillis("2026-12-04")!!
    val dayNine = EventDateUtils.parseDateKeyNoonMillis("2026-12-09")!!

    val dailyDoneDayOne = CleaningTask(
      id = "c1",
      title = "Encimera",
      zone = "Cocina",
      frequencyDays = 1,
      lastCompletedEpochMillis = dayOne,
      lastCompletedByName = "Jose"
    )
    assertFalse(CleaningUtils.isDueNow(dailyDoneDayOne, dayOne))
    assertEquals("Toca mañana", CleaningUtils.statusLabel(dailyDoneDayOne, dayOne))
    assertEquals("Hoy por Jose", CleaningUtils.lastDoneLabel(dailyDoneDayOne, dayOne))

    assertTrue(CleaningUtils.isDueNow(dailyDoneDayOne, dayTwo))
    assertEquals(0, CleaningUtils.daysUntilDue(dailyDoneDayOne, dayTwo))
    assertEquals("Toca hoy", CleaningUtils.statusLabel(dailyDoneDayOne, dayTwo))
    assertEquals("Ayer por Jose", CleaningUtils.lastDoneLabel(dailyDoneDayOne, dayTwo))

    assertTrue(CleaningUtils.isDueNow(dailyDoneDayOne, dayFour))
    assertEquals(-2, CleaningUtils.daysUntilDue(dailyDoneDayOne, dayFour))
    assertEquals("Atrasada 2 d", CleaningUtils.statusLabel(dailyDoneDayOne, dayFour))

    val weeklyDoneDayTwo = CleaningTask(
      id = "c2",
      title = "Baño",
      zone = "Baño",
      frequencyDays = 7,
      lastCompletedEpochMillis = dayTwo,
      lastCompletedByName = "Maria"
    )
    assertFalse(CleaningUtils.isDueNow(weeklyDoneDayTwo, dayFour))
    assertEquals(5, CleaningUtils.daysUntilDue(weeklyDoneDayTwo, dayFour))
    assertEquals("En 5 días", CleaningUtils.statusLabel(weeklyDoneDayTwo, dayFour))
    assertTrue(CleaningUtils.isDueNow(weeklyDoneDayTwo, dayNine))

    val punctualPending = CleaningTask(id = "c3", title = "Limpiar horno", zone = "Cocina", frequencyDays = 0, completed = false)
    val punctualDone = CleaningTask(id = "c4", title = "Cristales", zone = "Salón", frequencyDays = 0, completed = true)
    assertTrue(CleaningUtils.isDueNow(punctualPending, dayFour))
    assertEquals("Pendiente", CleaningUtils.statusLabel(punctualPending, dayFour))
    assertFalse(CleaningUtils.isDueNow(punctualDone, dayFour))
    assertEquals("Completada", CleaningUtils.statusLabel(punctualDone, dayFour))

    val sorted = CleaningUtils.sortForDisplay(listOf(weeklyDoneDayTwo, punctualDone, dailyDoneDayOne, punctualPending), dayFour)
    assertEquals(listOf("c1", "c3", "c2", "c4"), sorted.map { it.id })

    assertEquals(CleaningZone.BANO, CleaningZone.fromString("baño"))
    assertEquals(CleaningZone.GENERAL, CleaningZone.fromString("desconocida"))
    assertEquals(CleaningFrequency.SEMANAL, CleaningFrequency.fromDays(7))
    assertEquals(CleaningFrequency.PUNTUAL, CleaningFrequency.fromDays(0))
  }
}
