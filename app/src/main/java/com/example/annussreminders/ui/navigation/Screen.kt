package com.example.annussreminders.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Hub : Screen("hub")
    data object NotesList : Screen("notes_list")
    data object NoteEditor : Screen("note_editor?noteId={noteId}") {
        fun createRoute(noteId: String? = null): String {
            return if (!noteId.isNullOrEmpty()) {
                "note_editor?noteId=$noteId"
            } else {
                "note_editor"
            }
        }
    }
    data object TodoList : Screen("todo_list")
}
