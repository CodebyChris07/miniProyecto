import scala.util.{Try, Success, Failure}

object Criptografia {

  // 1. Función de Orden Superior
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

  // 2. Cifrado César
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

  // 3. Cifrado XOR
  def cifradoXOR(c: Char, k: Int): Char = {
    if (c.toInt > 127) {
      throw new Exception(s"Carácter no soportado en XOR: '$c'")
    }
    if (k < 0 || k > 127) {
      throw new Exception(s"Clave inválida para XOR: $k")
    }
    (c.toInt ^ k).toChar
  }

  def main(args: Array[String]): Unit = {
    // --- CASO 1: CIFRADO CÉSAR ---
    println("=== 1. Caso Cifrado César ===")
    val cesarCifrado = procesarMensaje("FUNCIONAL", 3, cifradoCesar)

    cesarCifrado match {
      case Success(textoCifrado) =>
        println(s"Cifrado (k=3): $textoCifrado")
        // Desciframos usando la clave inversa (-3)
        procesarMensaje(textoCifrado, -3, cifradoCesar) match {
          case Success(textoOriginal) => println(s"Descifrado (k=-3): $textoOriginal")
          case Failure(error)         => println(s"Error al descifrar: ${error.getMessage}")
        }
      case Failure(error) =>
        println(s"Error al cifrar: ${error.getMessage}")
    }

    // --- CASO 2: CIFRADO XOR ---
    println("\n=== 2. Caso Cifrado XOR ===")
    // Pasando la función lambda directamente con el operador ^
    val xorCifrado = procesarMensaje("scala", 5, (c, k) => (c.toInt ^ k).toChar)

    xorCifrado match {
      case Success(textoCifrado) =>
        println(s"Cifrado (k=5): $textoCifrado")
        // Aplicamos nuevamente con la misma clave (k=5)
        procesarMensaje(textoCifrado, 5, cifradoXOR) match {
          case Success(textoOriginal) => println(s"Descifrado (k=5): $textoOriginal")
          case Failure(error)         => println(s"Error al descifrar: ${error.getMessage}")
        }
      case Failure(error) =>
        println(s"Error al cifrar: ${error.getMessage}")
    }

    // --- CASO 3: MANEJO DE ERRORES ---
    println("\n=== 3. Pruebas de Manejo de Errores ===")
    val pruebasError = List(
      ("Cadena vacía", procesarMensaje("", 3, cifradoCesar)),
      ("Cadena nula", procesarMensaje(null, 3, cifradoCesar)),
      ("Clave muy grande", procesarMensaje("FUNCIONAL", 9999, cifradoCesar)),
      ("Caracteres especiales", procesarMensaje("SCALA@2026!", 3, cifradoCesar)),
      ("Clave negativa en XOR", procesarMensaje("scala", -5, cifradoXOR))
    )

    pruebasError.foreach { case (nombre, resultado) =>
      resultado match {
        case Success(valor) => println(s"$nombre -> OK: $valor")
        case Failure(error) => println(s"$nombre -> Error capturado: ${error.getMessage}")
      }
    }
  }
}
