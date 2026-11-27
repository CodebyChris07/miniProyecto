# Mini Proyecto: Higher-Order Functions en Criptografía

**Programación Funcional y Reactiva**.

---

## Tabla de Contenidos
1. [Descripción y Objetivos](#1-descripción-y-objetivos)
2. [Estructura del Proyecto](#2-estructura-del-proyecto)
3. [Diseño Funcional e Implementación](#3-diseño-funcional-e-implementación)
   - [Función de Orden Superior (`procesarMensaje`)](#función-de-orden-superior-procesarmensaje)
   - [Cifrado César](#cifrado-césar)
   - [Cifrado XOR](#cifrado-xor)
4. [Casos de Prueba y Trazas](#4-casos-de-prueba-y-trazas)
5. [Evidencia de Ejecución](#5-evidencia-de-ejecución)
6. [Preguntas para Reflexionar](#6-preguntas-para-reflexionar)
7. [Cómo Ejecutar el Proyecto](#7-cómo-ejecutar-el-proyecto)

---

## 1. Descripción y Objetivos

Este proyecto implementa un motor de cifrado extensible en **Scala** siguiendo el paradigma de programación funcional. En lugar de acoplar el motor a un único algoritmo, la función principal recibe una **función de transformación como parámetro**, aplica la operación sobre cada carácter mediante `map` y gestiona los errores de entrada con `Try`, `Success` y `Failure`.

### Objetivos cumplidos
* Aplicar **Funciones de Orden Superior (Higher-Order Functions)** pasando estrategias de cifrado como argumentos.
* Implementar dos algoritmos de cifrado: **Cifrado César** y **Cifrado XOR**.
* Transformar cadenas inmutables (`String`) mediante la operación `map`.
* Validar datos de entrada (mensajes nulos o vacíos, claves fuera de rango y caracteres no soportados) capturando excepciones de forma controlada.

---

## 2. Estructura del Proyecto

```text
pfr-miniproyecto-criptografia/
├── .gitignore
├── README.md
├── img/
│   └── ejecucion.png
└── src/
    └── main/
        └── scala/
            └── Criptografia.scala
```

---

## 3. Diseño Funcional e Implementación

### Función de Orden Superior (`procesarMensaje`)

Recibe el texto original, la clave numérica y una función con firma `(Char, Int) => Char`. Valida el mensaje y la clave dentro de un bloque `Try` antes de transformar cada carácter con `map`.

```scala
def procesarMensaje(
    mensaje: String,
    clave: Int,
    funcionCifrado: (Char, Int) => Char
): Try[String] = {
  Try {
    if (mensaje == null || mensaje.isEmpty) {
      throw new Exception("El mensaje no puede estar vacío ni ser nulo.")
    }
    if (clave < -1000 || clave > 1000) {
      throw new Exception("Clave inválida: fuera del rango permitido (-1000 a 1000).")
    }

    mensaje.map(c => funcionCifrado(c, clave))
  }
}
```

### Cifrado César

Desplaza cada letra del alfabeto inglés un número fijo de posiciones $k$:

$$E(x, k) = (\text{pos}(x) + k) \bmod 26$$

Para soportar tanto cifrado con claves positivas como descifrado con claves negativas, si el residuo `(pos + k) % 26` resulta menor que cero, se le suma `26`.

```scala
def cifradoCesar(c: Char, k: Int): Char = {
  if (c >= 'A' && c <= 'Z') {
    val pos = c - 'A'
    val desplazamiento = (pos + k) % 26
    val nuevaPos = if (desplazamiento < 0) desplazamiento + 26 else desplazamiento
    ('A' + nuevaPos).toChar
  } else if (c >= 'a' && c <= 'z') {
    val pos = c - 'a'
    val desplazamiento = (pos + k) % 26
    val nuevaPos = if (desplazamiento < 0) desplazamiento + 26 else desplazamiento
    ('a' + nuevaPos).toChar
  } else {
    throw new Exception(s"Carácter no soportado en César: '$c'")
  }
}
```

### Cifrado XOR

Aplica la operación lógica **Exclusive OR (`^`)** a nivel de bits entre el valor ASCII del carácter y la clave $k$:

$$E(x, k) = \text{ASCII}(x) \oplus k$$

```scala
def cifradoXOR(c: Char, k: Int): Char = {
  if (c.toInt > 127) {
    throw new Exception(s"Carácter no soportado en XOR: '$c'")
  }
  if (k < 0 || k > 127) {
    throw new Exception(s"Clave inválida para XOR: $k")
  }
  (c.toInt ^ k).toChar
}
```

Durante las pruebas de cifrado XOR también se pasa la transformación directamente como **función lambda**:

```scala
val xorCifrado = procesarMensaje("scala", 5, (c, k) => (c.toInt ^ k).toChar)
```

---

## 4. Casos de Prueba y Trazas

### Caso 1: Cifrado César (`"FUNCIONAL"`, $k = 3$)

| Carácter | Posición (`pos`) | Cálculo `(pos + 3) mod 26` | Resultado |
| :---: | :---: | :---: | :---: |
| `F` | 5 | 8 | `I` |
| `U` | 20 | 23 | `X` |
| `N` | 13 | 16 | `Q` |
| `C` | 2 | 5 | `F` |
| `I` | 8 | 11 | `L` |
| `O` | 14 | 17 | `R` |
| `N` | 13 | 16 | `Q` |
| `A` | 0 | 3 | `D` |
| `L` | 11 | 14 | `O` |

* **Cifrado ($k = 3$):** `"IXQFLRQDO"`
* **Descifrado ($k = -3$):** `"FUNCIONAL"`

### Caso 2: Cifrado XOR (`"scala"`, $k = 5$)

| Carácter | ASCII | Operación `ASCII ^ 5` | Res. ASCII | Cifrado | Descifrado (`Res ^ 5`) |
| :---: | :---: | :---: | :---: | :---: | :---: |
| `s` | 115 | `115 ^ 5` | 118 | `v` | `s` (115) |
| `c` | 99 | `99 ^ 5` | 102 | `f` | `c` (99) |
| `a` | 97 | `97 ^ 5` | 100 | `d` | `a` (97) |
| `l` | 108 | `108 ^ 5` | 105 | `i` | `l` (108) |
| `a` | 97 | `97 ^ 5` | 100 | `d` | `a` (97) |

* **Cifrado ($k = 5$):** `"vfdid"`
* **Descifrado ($k = 5$):** `"scala"`

### Caso 3: Pruebas de Manejo de Errores

| Caso probado | Entrada | Mensaje capturado (`Failure`) |
| :--- | :--- | :--- |
| Cadena vacía | `""`, `k = 3` | `El mensaje no puede estar vacío ni ser nulo.` |
| Cadena nula | `null`, `k = 3` | `El mensaje no puede estar vacío ni ser nulo.` |
| Clave muy grande | `"FUNCIONAL"`, `k = 9999` | `Clave inválida: fuera del rango permitido (-1000 a 1000).` |
| Caracteres especiales | `"SCALA@2026!"`, `k = 3` | `Carácter no soportado en César: '@'` |
| Clave negativa en XOR | `"scala"`, `k = -5` | `Clave inválida para XOR: -5` |

---

## 5. Evidencia de Ejecución

### Salida en consola

```text
=== 1. Caso Cifrado César ===
Cifrado (k=3): IXQFLRQDO
Descifrado (k=-3): FUNCIONAL

=== 2. Caso Cifrado XOR ===
Cifrado (k=5): vfdid
Descifrado (k=5): scala

=== 3. Pruebas de Manejo de Errores ===
Cadena vacía -> Error capturado: El mensaje no puede estar vacío ni ser nulo.
Cadena nula -> Error capturado: El mensaje no puede estar vacío ni ser nulo.
Clave muy grande -> Error capturado: Clave inválida: fuera del rango permitido (-1000 a 1000).
Caracteres especiales -> Error capturado: Carácter no soportado en César: '@'
Clave negativa en XOR -> Error capturado: Clave inválida para XOR: -5
```

### Captura de ejecución en Visual Studio Code

![Ejecución del proyecto en VS Code](img/ejecucion.png)

---

## 6. Preguntas para Reflexionar

### 1. ¿Por qué el método XOR es su propia función inversa utilizando el mismo operador `^`, mientras que el César requiere invertir el signo de la clave?
La operación XOR es **involutiva** (su propia inversa) debido a sus propiedades lógicas: aplicar XOR de un valor consigo mismo da `0` ($k \oplus k = 0$) y aplicar XOR con `0` deja el valor intacto ($x \oplus 0 = x$). Por eso, al aplicar la misma clave dos veces se recupera el carácter original:
$$(x \oplus k) \oplus k = x \oplus (k \oplus k) = x \oplus 0 = x$$
En cambio, el cifrado César utiliza **suma modular** $(x + k) \bmod 26$. Para deshacer una suma de $k$ posiciones es necesario aplicar su operación inversa, es decir, sumar $-k$ (restar $k$).

### 2. ¿Qué ventajas ofrece el uso de `map` sobre un bucle `for` tradicional en este contexto?
* **Inmutabilidad:** `map` crea y devuelve directamente una nueva cadena transformada sin necesidad de variables mutables (`var`) ni acumuladores externos.
* **Código más limpio y declarativo:** Se enfoca en *qué* transformación aplicar a cada carácter en lugar de controlar índices manualmente, evitando errores de límites en arreglos o cadenas.
* **Composabilidad:** Al devolver directamente un `String`, encaja de forma natural dentro del bloque `Try` sin estructuras de control imperativas.

### 3. ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?
El compilador de Scala verifica antes de ejecutar el programa que cualquier función entregada a `procesarMensaje` cumpla estrictamente con la firma `(Char, Int) => Char`. Si se intenta pasar una función con tipos incompatibles (por ejemplo, que reciba un `String` o devuelva un `Int` en lugar de `Char`), el código no compilará, eliminando fallos de tipo en tiempo de ejecución.

---

## 7. Cómo Ejecutar el Proyecto

1. Abrir la carpeta `pfr-miniproyecto-criptografia` en **Visual Studio Code** con la extensión **Scala (Metals)** instalada.
2. Abrir el archivo `src/main/scala/Criptografia.scala`.
3. Hacer clic en el botón **`run`** ubicado encima de `def main(args: Array[String]): Unit` (o presionar **`Ctrl + F5`**).

---
**Autor:** Christopher Jaramillo  
**Asignatura:** Programación Funcional y Reactiva