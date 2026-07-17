package com.dvesari.stackoverflow.presentation.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.dvesari.stackoverflow.domain.model.Question
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.URLEncoder

const val QUESTION_JSON_ARG = "questionJson"

sealed class Screen(val route: String) {
    data object Search : Screen("search")

    data object Detail : Screen("detail/{$QUESTION_JSON_ARG}") {
        val arguments = listOf(navArgument(QUESTION_JSON_ARG) { type = NavType.StringType })

        fun createRoute(question: Question): String {
            val json = Json.encodeToString(question)
            return "detail/${json.toRoutePathSegment()}"
        }
    }
}

fun decodeQuestion(json: String): Question = Json.decodeFromString(json)
private fun String.toRoutePathSegment(): String =
    URLEncoder.encode(this, "UTF-8").replace("+", "%20")
