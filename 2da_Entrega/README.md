# Compilador – 2ª entrega (Analizador Sintáctico)

**Materia:** Teoría de la Computación I – UNLu – 2026
**Grupo:** 4 – Aimale Valentino, Cavallo Sassi Mariano, Lopez Maria Trinidad, Marino Lautaro, Romero Ana Paula
**Tema especial asignado:** PROMR (más los temas comunes)

## ¿Qué agrega esta entrega?

La 1ª entrega reconocía **tokens** (análisis léxico). Esta entrega agrega el **analizador sintáctico**, generado con **Java CUP**. El parser le pide los tokens al léxico y verifica que respeten la gramática del lenguaje. Por cada regla que reconoce, muestra un texto aclaratorio en la ventana (`Regla: WHILE`, `Regla: PROMR`, …). Las reglas que no realizan ninguna acción no generan salida.

Además, el parser hace los **controles semánticos** que pide el enunciado y completa la columna **TIPO** de la tabla de símbolos.

```
código ──► Lexico (JFlex) ──tokens──► Parser (CUP) ──► reglas / errores en la ventana
                 │                         │
                 └──► Tabla de símbolos ◄──┘ (el parser agrega los tipos)
```

## Cómo ejecutarlo

```
java -jar TPCompilador.jar
```
Requiere Java 11 o superior. En la ventana:
1. **Abrir archivo** carga un archivo (por ejemplo `prueba.txt`) en el área de código, donde también se puede editar o escribir a mano.
2. **Compilar** muestra las reglas reconocidas, los errores y un resumen al final. Además guarda `ts.txt` en la carpeta desde donde se ejecutó.

## Qué hay en esta carpeta

| Archivo | Para qué sirve |
|---|---|
| `Lexico.flex` | Analizador léxico (JFlex), adaptado a CUP: cada token se devuelve como un `Symbol` con línea y columna. |
| `Sintactico.cup` | **Analizador sintáctico (CUP).** Contiene la gramática, las acciones que imprimen las reglas, los controles semánticos y el manejo de errores. |
| `Lexico.java`, `Parser.java`, `sym.java` | Generados automáticamente por JFlex y CUP. No se editan a mano. |
| `Ventana.java` | Interfaz gráfica (Swing), con **Abrir archivo**, el área de edición y **Compilar**. |
| `Salida.java` | Acumula las reglas, los avisos y los errores para mostrarlos en la ventana. |
| `TablaSimbolos.java` | Guarda los identificadores (con su tipo) y las constantes (con su valor), y genera `ts.txt`. |
| `PruebaSintactico.java` | Prueba por consola, sin ventana. |
| `prueba.txt` | Programa completo y **válido**, incluida la prueba de PROMR. No da errores. |
| `prueba_errores.txt` | Errores léxicos, semánticos y sintácticos puestos a propósito. |
| `ts.txt` | Tabla de símbolos generada al compilar `prueba.txt`. |
| `TPCompilador.jar` | Ejecutable. Ya incluye el runtime de CUP. |
| `jflex-full-1.9.1.jar`, `java-cup-11b.jar`, `java-cup-11b-runtime.jar` | Herramientas necesarias para regenerar y compilar el proyecto. |

## Cómo regenerar y compilar

Desde esta carpeta:
```
java -jar jflex-full-1.9.1.jar Lexico.flex
java -cp java-cup-11b.jar java_cup.Main -parser Parser -symbols sym Sintactico.cup
javac -cp java-cup-11b-runtime.jar *.java
java -cp ".:java-cup-11b-runtime.jar" Ventana                          (en Windows usar ";" en lugar de ":")
java -cp ".:java-cup-11b-runtime.jar" PruebaSintactico prueba.txt      (prueba por consola)
```

## Estructura del lenguaje

```
DECLARE.SECTION
    [a1, b1] := [FLOAT, INTEGER]
    [s] := [STRING]
ENDDECLARE.SECTION
PROGRAM.SECTION
    b1 ::= 10
    a1 ::= b1 * 2.5
    s ::= "hola"
    WHILE (b1 < 20)
        b1 ::= b1 + 1
    ENDWHILE
    IF ((a1 >= 1) AND (b1 != 0))
        write a1
    ENDIF
    a1 ::= PROMR(b1; <=; [10, 35, 4, 5])
ENDPROGRAM.SECTION
```

- **Tipos:** `INTEGER` (o `INT`), `FLOAT` y `STRING`.
- **Condiciones:** una comparación simple, o dos comparaciones entre paréntesis unidas por `AND` / `OR`.
- **WRITE:** de una constante string, de una constante numérica o de una variable.
- **PROMR:** `id ::= PROMR(pivot; <=; [lista de constantes])`. La lista puede estar vacía.
- **Comentarios:** `//* ... *//`, con un solo nivel de anidamiento (un tercer nivel da error léxico).
- **Enteros:** 16 bits con signo, de 0 a 32767.

## Controles que realiza

| Tipo de error | Ejemplo | Mensaje |
|---|---|---|
| Léxico | `32768` (máximo 32767), `@`, string de más de 30 caracteres, comentario anidado en más de un nivel | `ERROR LEXICO (linea N): ...` |
| Sintáctico | falta `ENDIF` | `ERROR SINTACTICO (linea N, columna M): token inesperado '...'` |
| Declaración desbalanceada | `[x, y] := [FLOAT]` | `la declaracion tiene 2 variable(s) y 1 tipo(s)` |
| Declaración repetida | `a` declarada en dos líneas | `variable 'a' declarada mas de una vez` |
| Variable no declarada | `z ::= 3` | `variable 'z' no declarada` |
| Tipos incompatibles | `a ::= "texto"` con `a` FLOAT | `tipos incompatibles: no se puede asignar un String a la variable 'a' de tipo Float` |
| String en una operación | `a ::= s + 1` | `no se puede usar un String en la operacion '+'` |
| Pivot de PROMR no numérico | `PROMR(s; <=; [1])` | `el pivot de PROMR debe ser numerico ...` |

**Criterios adoptados:**
- Una variable `FLOAT` puede recibir un valor `INTEGER`. Una variable `INTEGER` **no** puede recibir un `FLOAT`, porque se perderían los decimales.
- `PROMR` devuelve un promedio, así que su resultado es `FLOAT`.
- Con la lista vacía, PROMR emite el aviso *"La lista esta vacia. Se asignara 0"*. El mensaje *"No existen elementos para el cálculo"* depende del valor del pivot durante la ejecución, por lo que no puede determinarse en esta etapa.
- Los errores léxicos y semánticos se informan y el análisis continúa. Un error sintáctico detiene el análisis.

## La tabla de símbolos (`ts.txt`)

A partir de esta entrega, la columna TIPO de cada variable se completa al reducir las declaraciones. Las constantes guardan su valor y las variables no.

| NOMBRE | TOKEN | TIPO | VALOR | LONG |
|---|---|---|---|---|
| `a1` | `ID` | `Float` | `_` | `_` |
| `b1` | `ID` | `Integer` | `_` | `_` |
| `_HOLA MUNDO` | `CTE_STR` | `_` | `HOLA MUNDO` | `10` |
| `_99.999` | `CTE_F` | `_` | `99.999` | `_` |
| `_42` | `CTE_E` | `_` | `42` | `_` |
