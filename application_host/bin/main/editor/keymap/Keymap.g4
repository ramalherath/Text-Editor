grammar Keymap;

@header {
    package editor.keymap;
}

keymap
    : (line? NEWLINE)* line? EOF
    ;

line
    : keyCombination EQUAL action STRING location
    ;

keyCombination
    : modifier (PLUS modifier)* PLUS LETTER
    ;

modifier
    :ALT
    |CTRL
    |SHIFT
    ;

action
    :INSERT
    |DELETE
    ;

location
    :AT START OF LINE
    |AT CARET
    ;

ALT :   'alt';
CTRL    :   'ctrl';
SHIFT   :   'shift';
INSERT  : 'insert';
DELETE  : 'delete';

AT  :   'at';
START   :   'start';
OF  :   'of';
LINE    :   'line';
CARET   :   'caret';

EQUAL   :   '=';
PLUS    :   '+';

STRING
    :   '"' ~["\r\n]* '"'
    ;

LETTER
    : [a-z]
    ;

NEWLINE
    : '\r'? '\n'
    ;

WS
    :   [ \t]+ -> skip
    ;