package com.moonwatch.slendytubbies.dialogue;

import java.util.List;

/** Nodo de dialogo. Texto = clave de idioma "dlg.<id>"; cada opcion = "dlg.choice.<key>". */
public record DialogueNode(String id, String speaker, List<Choice> choices, int chars) {
    /** next: id de nodo, "" para cerrar, "@act" (charla del acto actual) o "@menu" (menu principal). */
    public record Choice(String key, String next, String action) {}
}
