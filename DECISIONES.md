# Decisiones

## Semana 1 · Día 1

### 1. El constructor compacto protege invariantes
- **Decisión:** el constructor lanza excepción ante datos imposibles de recibir.
- **Alternativa descartada:** permitir objetos inválidos y validarlos después.

### 2. La cotización guarda prima base y lista de recargos
- **Decisión:** `surcharges` es una lista inmutable y la prima total se calcula.
- **Alternativa descartada:** guardar solo la prima total.
- **Porqué:** con esto sabemos el detalle de la poliza, que recargos se pago y finalmente el total.
- **Propuso la IA:** este modelo lo construyo la IA, incluido el record `Surcharge` (recargo), el cual no esta dentro del PDF.

### 3. Dinero con `BigDecimal` a 2 decimales y `HALF_UP`
- **Decisión:** normalizar los valores.
- **Alternativa descartada:** `double`, o `BigDecimal` sin normalizar.
- **Porqué:** `double` pierde precisión, y `equals` distingue `100` de `100.00`.

### 4. Nombres del código en inglés
- **Decisión:** paquetes, clases, records, atributos, métodos y variables en inglés; mensajes en.
- **Alternativa descartada:** nombres en español, como los describe el pdf.
- **Porqué:** Por consistencia con el lenguaje y por estandar de la empresa.
- **Equivalencias con el plan:** Cliente → `Customer`, Vehículo → `Vehicle`, Cotización → `Quote`, recargo → `Surcharge`.

### 5. Test unitarios
- **Decisión:** Se decide utilizar en los test unitaririos  `@ParameterizedTest, @CsvSource y @ValueSource`.
- **Alternativa descartada:** crear un módulo con ese nombre literal.
- **Porqué:** Para simpleficar las pruebas y no repetir tantas veces la misma prueba.
- **Propuso la IA:** lo propuso la IA
- **Se aceptó / se cambió:** se aceptó.

## Supuestos del día 1
En el pdf no se definen ningun tipo de reglas por lo tanto se tienen en cuenta las siguientes:
- La placa tiene 3 letras y 3 números (automóvil colombiano).
- El modelo es 1900 o posterior.
- La prima base y el valor comercial son mayores que cero; un recargo puede ser cero.
