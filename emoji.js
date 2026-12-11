app.addTextChangeListener(function(text) {
    const caret = app.getCaretPosition();
    if(caret < 3 || caret > text.length){
    return;
}
const precedingText = text.substring(caret - 3, caret);
if (precedingText === ":-)") {
    app.selectRange(caret - 3, caret);
    app.replaceSelection("[smiley face emoji]")
}});