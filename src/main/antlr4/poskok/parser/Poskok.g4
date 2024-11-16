grammar Poskok;
//sintaksna pravila

start: statement* EOF;

statement: declaration SEMICOLON
         | printStatement SEMICOLON
         | scanStatement SEMICOLON
         | expression SEMICOLON
         | forStatement
         | whileStatement
         | ifStatement
         | functionStatement
         ;

declaration: (INT | CHAR | BOOLEAN | ARRAY | STRING) ID (ASSIGN expression)?;

printStatement: PRINTF LEFT_PAR expression* RIGHT_PAR;

scanStatement: SCANF LEFT_PAR ID RIGHT_PAR;

ifStatement: IF '(' expression ')' '{' statement* '}' (ELSE '{' statement* '}')?;

whileStatement: WHILE '(' expression ')' '{' statement* '}';

forStatement: FOR '(' (declaration | assignment_expr)? ';' logical_expr? ';' expression? ')' '{' statement* '}';

functionStatement: (INT | CHAR | BOOLEAN | ARRAY) ID '(' paramList ')' '{' statement*  (RETURN expression ';')? '}';

paramList: ((INT | CHAR | BOOLEAN | ARRAY)  ID (',' (INT | CHAR | BOOLEAN | ARRAY)  ID)*)?;



expression:  assignment_expr
           | logical_expr;

assignment_expr: ID '=' expression;

logical_expr: and_expr (OR and_expr)*;

and_expr: not_expr (AND not_expr)*;

not_expr: NOT? relation_expr;

relation_expr: addition_expr ((GREATER_THAN | LESS_THAN | LESS_EQ | GREATER_EQ | IS_EQUAL | NOT_EQUAL_TO) addition_expr)*;

addition_expr: atom ((PLUS | MINUS) addition_expr)?;

atom: INT_CONST
    | ID
    | CHAR_CONST
    | BOOL_CONST
    | STRING_CONST
    | array_access
    | array_literal
    | '(' expression ')'
    ;

array_access : ID '[' expression ']';

array_literal: '[' (INT_CONST (',' INT_CONST)*)? ']';


//leksicka pravila
INT : 'broj';
CHAR : 'karakter';
BOOLEAN : 'bulo';
ARRAY : 'niz';
STRING : 'niska' ;
IF : 'ako';
ELSE : 'inace';
WHILE : 'dok';
FOR : 'za';
SCANF: 'skeniraj';
PRINTF: 'ispisi';
RETURN: 'vrati';

fragment TRUE: 'DABOME';
fragment FALSE: 'JOK';

ASSIGN : '=';
PLUS: '+';
MINUS: '-';
COMMA: ',';
GREATER_THAN: '>';
GREATER_EQ: '>=';
LESS_THAN: '<';
LESS_EQ: '<=';
IS_EQUAL: '==';
NOT_EQUAL_TO: '~=';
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
BOOL_CONST: TRUE | FALSE;
ID : [a-zA-Z_][a-zA-Z_0-9]*; // ime_asasd8897 (ne sme da pocne sa brojem)
INT_CONST: [0-9]+; // jedan ili koliko god brojeva
CHAR_CONST : '\'' [a-zA-Z0-9] '\'' ; //'c' ili '0'
STRING_CONST : '"' ( ~["\r\n] | '\\' . )* '"'; //string literal (sve osim novog reda i omogucava \" za specijalne karaktere)
