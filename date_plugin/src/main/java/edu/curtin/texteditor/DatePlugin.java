package edu.curtin.texteditor;

import java.util.Objects;

import editor.TextEditorAPI;
import editor.TextEditorPlugin;

public class DatePlugin implements TextEditorPlugin {
    private TextEditorAPI api;

    @Override 
    public String getName(){
        return "date";
    }

    @Override 
    public void initialise(TextEditorAPI editorAPI){
        api = Objects.requireNonNull(editorAPI);
        api.addButton("Date", this::insertDateTime);
    }

    private void insertDateTime(){
        String dateTime = api.getFormattedCurrentDateTime();
        api.insertAtCaret(dateTime);
    }
}
