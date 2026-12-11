package demo;

public class ExternalTestPlugin implements TextEditorPlugin{
    private TextEditorAPI api;

    @Override
    public String getName(){
        return "External jar test";
    }

    @Override
    public void initialise(TextEditorAPI api){
        api = Objects.requireNonNull(editorAPI);

        api.addButton("jar test", () -> api.insertAtCaret("[jar plugin works]"));
    }

}
