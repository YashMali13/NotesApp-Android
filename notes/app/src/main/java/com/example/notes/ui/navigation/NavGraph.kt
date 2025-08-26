package com.example.notes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notes.data.repository.NotesRepository
import com.example.notes.ui.edit.EditNoteScreen
import com.example.notes.ui.edit.EditNoteViewModel
import com.example.notes.ui.edit.EditNoteViewModelFactory
import com.example.notes.ui.list.NotesViewModel
import com.example.notes.ui.list.NotesViewModelFactory
import com.example.notes.ui.list.NotesScreen   // ✅ Added import

object Routes {
    const val NOTES_LIST = "notes_list"
    const val EDIT_NOTE = "edit_note"
}

@Composable
fun NotesNavGraph(
    repository: NotesRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.NOTES_LIST,
        modifier = modifier
    ) {
        composable(Routes.NOTES_LIST) {
            val vm: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(repository)
            )
            NotesScreen(
                viewModel = vm,
                onAddNote = { navController.navigate("${Routes.EDIT_NOTE}/-1") },
                onEditNote = { noteId -> navController.navigate("${Routes.EDIT_NOTE}/$noteId") }
            )
        }

        composable(
            route = "${Routes.EDIT_NOTE}/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val raw = backStackEntry.arguments?.getLong("noteId") ?: -1L
            val idToPass: Long? = if (raw == -1L) null else raw

            val vm: EditNoteViewModel = viewModel(
                factory = EditNoteViewModelFactory(repository, idToPass)
            )
            EditNoteScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}