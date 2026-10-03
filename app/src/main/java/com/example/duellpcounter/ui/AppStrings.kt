package com.example.duellpcounter.ui

import com.example.duellpcounter.domain.model.AppLanguage
import com.example.duellpcounter.domain.model.LifePointOperation

data class AppStrings(
    val playerOne: String,
    val playerTwo: String,
    val selected: String,
    val optionsTitle: String,
    val keepAwake: String,
    val haptics: String,
    val orientation: String,
    val switchToLandscape: String,
    val switchToPortrait: String,
    val language: String,
    val english: String,
    val spanish: String,
    val on: String,
    val off: String,
    val toolsTitle: String,
    val dice: String,
    val coin: String,
    val rollDie: String,
    val tossCoin: String,
    val noToolResult: String,
    val undo: String,
    val redo: String,
    val shareLog: String,
    val undoAvailable: String,
    val undoUnavailable: String,
    val redoAvailable: String,
    val redoUnavailable: String,
    val shareLogDescription: String,
    val clear: String,
    val apply: String,
    val equals: String,
    val halveLifePoints: String,
    val selectAddMode: String,
    val selectSubtractMode: String,
    val calculatorInput: String,
    val mode: String,
    val error: String,
    val recentLog: String,
    val recentActionLog: String,
    val noActionsYet: String,
    val startNewMatchWith: String,
    val confirmNewMatchTitle: String,
    val confirmNewMatchMessage: String,
    val cancel: String,
    val confirm: String,
    val lifePoints: String,
    val closeCalculator: String,
    val closeCalculatorDescription: String,
    val tapPlayerToOpenCalculator: String,
    val tapPlayerToOpenCalculatorDescription: String
) {
    fun operationLabel(operation: LifePointOperation): String {
        return when (operation) {
            LifePointOperation.ADD -> when (this) {
                ENGLISH -> "ADD"
                SPANISH -> "SUMAR"
                else -> "ADD"
            }
            LifePointOperation.SUBTRACT -> when (this) {
                ENGLISH -> "SUBTRACT"
                SPANISH -> "RESTAR"
                else -> "SUBTRACT"
            }
            LifePointOperation.SET -> when (this) {
                ENGLISH -> "SET TO"
                SPANISH -> "FIJAR"
                else -> "SET TO"
            }
        }
    }

    companion object {
        val ENGLISH = AppStrings(
            playerOne = "Player 1",
            playerTwo = "Player 2",
            selected = "Selected",
            optionsTitle = "Options",
            keepAwake = "Awake",
            haptics = "Haptics",
            orientation = "Orientation",
            switchToLandscape = "Landscape",
            switchToPortrait = "Portrait",
            language = "Language",
            english = "English",
            spanish = "Spanish",
            on = "on",
            off = "off",
            toolsTitle = "Tools",
            dice = "Dice",
            coin = "Coin",
            rollDie = "Roll six sided die",
            tossCoin = "Toss coin",
            noToolResult = "No tool result yet",
            undo = "Undo",
            redo = "Redo",
            shareLog = "Share Log",
            undoAvailable = "Undo last action",
            undoUnavailable = "Undo unavailable",
            redoAvailable = "Redo last undone action",
            redoUnavailable = "Redo unavailable",
            shareLogDescription = "Share plain text log summary",
            clear = "Clear",
            apply = "Apply",
            equals = "Equals",
            halveLifePoints = "Halve current life points",
            selectAddMode = "Select add mode",
            selectSubtractMode = "Select subtract mode",
            calculatorInput = "Calculator input",
            mode = "Mode",
            error = "Error",
            recentLog = "Recent log",
            recentActionLog = "Recent action log",
            noActionsYet = "No actions yet",
            startNewMatchWith = "Start new match with",
            confirmNewMatchTitle = "Start new match?",
            confirmNewMatchMessage = "This will clear the current duel and start a clean match with %d life points.",
            cancel = "Cancel",
            confirm = "Confirm",
            lifePoints = "life points",
            closeCalculator = "Close Calc",
            closeCalculatorDescription = "Close calculator",
            tapPlayerToOpenCalculator = "Tap a player LP to open calculator",
            tapPlayerToOpenCalculatorDescription = "Tap a player life points panel to open calculator"
        )

        val SPANISH = AppStrings(
            playerOne = "Jugador 1",
            playerTwo = "Jugador 2",
            selected = "Seleccionado",
            optionsTitle = "Opciones",
            keepAwake = "Pantalla activa",
            haptics = "Haptica",
            orientation = "Orientacion",
            switchToLandscape = "Horizontal",
            switchToPortrait = "Vertical",
            language = "Idioma",
            english = "Ingles",
            spanish = "Español",
            on = "si",
            off = "no",
            toolsTitle = "Herramientas",
            dice = "Dado",
            coin = "Moneda",
            rollDie = "Tirar dado de seis caras",
            tossCoin = "Lanzar moneda",
            noToolResult = "Sin resultado todavia",
            undo = "Deshacer",
            redo = "Rehacer",
            shareLog = "Compartir",
            undoAvailable = "Deshacer ultima accion",
            undoUnavailable = "Deshacer no disponible",
            redoAvailable = "Rehacer ultima accion deshecha",
            redoUnavailable = "Rehacer no disponible",
            shareLogDescription = "Compartir resumen de acciones en texto",
            clear = "Limpiar",
            apply = "Aplicar",
            equals = "Igual",
            halveLifePoints = "Reducir puntos de vida a la mitad",
            selectAddMode = "Seleccionar modo sumar",
            selectSubtractMode = "Seleccionar modo restar",
            calculatorInput = "Entrada de calculadora",
            mode = "Modo",
            error = "Error",
            recentLog = "Registro reciente",
            recentActionLog = "Registro de acciones recientes",
            noActionsYet = "Sin acciones todavia",
            startNewMatchWith = "Empezar duelo nuevo con",
            confirmNewMatchTitle = "Empezar duelo nuevo?",
            confirmNewMatchMessage = "Esto borra el duelo actual y empieza una partida limpia con %d puntos de vida.",
            cancel = "Cancelar",
            confirm = "Confirmar",
            lifePoints = "puntos de vida",
            closeCalculator = "Cerrar calc",
            closeCalculatorDescription = "Cerrar calculadora",
            tapPlayerToOpenCalculator = "Toca un jugador para abrir la calculadora",
            tapPlayerToOpenCalculatorDescription = "Toca un panel de puntos de vida para abrir la calculadora"
        )
    }
}

fun AppLanguage.strings(): AppStrings {
    return when (this) {
        AppLanguage.ENGLISH -> AppStrings.ENGLISH
        AppLanguage.SPANISH -> AppStrings.SPANISH
    }
}
