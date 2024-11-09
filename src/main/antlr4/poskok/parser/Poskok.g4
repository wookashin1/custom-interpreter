lexer grammar Poskok;
//sintaksna pravila

//start: statement* EOF;
//
//statement: declaration ';'
//         | expression ';'
//         | printStatement ';'
//         ;
//
//declaration: INT | CHAR | BOOLEAN | NIZ ID '=' INT_CONST;
//
//expression: ;
//
//printStatement: ;
//leksicka pravila
INT : 'broj';
CHAR : 'karakter';
BOOLEAN : 'bulo';
ARRAY : 'niz';
IF : 'ako';
ELSE : 'inace';
WHILE : 'dok';
FOR : 'za';
FUNCTION : 'fja';
SCANF: 'skeniraj';
PRINTF: 'ispisi';
RETURN: 'vrati';

fragment TRUE: 'DABOME';
fragment FALSE: 'JOK';

ASSIGN : '=';
PLUS: '+';
COMMA: ',';
GREATER_THAN: '>';
GREATER_EQ: '>=';
LESS_THAN: '<';
LESS_EQ: '<=';
IS_EQUAL: '==';
AND : '&';
OR: '|';
NOT: '~';

LEFT_PAR: '(';
RIGHT_PAR: ')';
LEFT_BRACE: '{';
RIGHT_BRACE: '}';
SEMICOLON: ';';
LEFT_SQUARED_BRACKET: '[';
RIGHT_SQUARD_BRACKET: ']';

BLANK_SPACE: [ \u000B\t\r\n\p{White_Space}] -> skip; //preskace razmake

//identifikatori i konstante
ID : [a-zA-Z_][a-zA-Z_0-9]*; // ime_asasd8897 (ne sme da pocne sa brojem)
INT_CONST: [0-9]+; // jedan ili koliko god brojeva
CHAR_CONST : '\'' [a-zA-Z0-9] '\'' ; //'c' ili '0'
