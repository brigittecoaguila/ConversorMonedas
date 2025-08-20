# Conversor de Monedas 💱

Aplicación de consola en Java que consume la **ExchangeRate API** para convertir entre monedas.

## 🚀 Funcionalidades
- Menú con 6 conversiones (USD⇄ARS, USD⇄BRL, USD⇄PEN).
- Loop hasta que el usuario decida salir.
- Consumo de API con HttpClient (Java 11+).
- Formato de salida amigable según la moneda.

## ⚙️ Requisitos
- Java 11 o superior.
- Una API Key gratuita de [ExchangeRate API](https://www.exchangerate-api.com/).

## ▶️ Ejecución
```bash
# Compilar
javac src/Main.java

# Ejecutar
java -cp src Main
