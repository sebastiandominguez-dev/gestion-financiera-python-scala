Sistema de Gestión Financiera · Scala
Desarrollado por Sebastián Domínguez G.

Aplicación académica de escritorio con registro e inicio de sesión, presupuestos
anuales, metas, transacciones de ingresos y gastos con categorías, reportes
gráficos y notificaciones.

Instalación en Windows
---------------------

1. Instala un JDK 17 para Windows, por ejemplo Eclipse Temurin 17.
   https://adoptium.net/temurin/releases/?version=17
2. Instala el lanzador de sbt para Windows con el instalador oficial.
   https://www.scala-sbt.org/1.x/docs/Installing-sbt-on-Windows.html
3. Abre PowerShell en la carpeta donde está build.sbt. Si tienes varios
   JDK, ajusta la ruta de ejemplo a
   tu instalación. Luego comprueba las versiones y ejecuta estos comandos.

   $env:JAVA_HOME = 'C:\ruta\al\jdk-17'
   $env:Path = "$env:JAVA_HOME\bin;$env:Path"
   java -version
   javac -version
   sbt -batch test
   sbt -batch run

El proyecto fija sbt 1.11.3 en project/build.properties y Scala 2.13.15 en
build.sbt. Swing forma parte del JDK (módulo java.desktop). sbt descarga
JFreeChart 1.5.4, las herramientas de formularios de JetBrains 242.23339.11,
Ant 1.10.18 y las dependencias de prueba. La primera ejecución requiere
acceso a Maven Central y a los repositorios de JetBrains. La compilación
genera bytecode compatible con Java 17.

Cuando aparezca «Inicio de Sesión», usa «Registrarse» y crea una cuenta con
nombre, usuario y contraseña ficticios. El directorio datos-demo/ se crea
al guardar la primera cuenta. Para ver los reportes, registra primero
alguna transacción ficticia. El presupuesto se crea para el año actual.

Formularios y datos de demostración
----------------------------------

Los .form de IntelliJ GUI Designer describen los componentes de Swing.
Las clases Java solo declaran los campos enlazados. Al producir las clases
para ejecución, pruebas o empaquetado, sbt usa el compilador de JetBrains
para insertar el código que inicializa esos campos. Así se corrige la
NullPointerException al agregar los eventos de la pantalla de inicio.
Las clases de entrada y las instrumentadas se guardan en directorios
distintos, también para las compilaciones incrementales.
https://support.jetbrains.com/hc/en-us/articles/40253687792402-How-to-configure-GUI-forms-compilation-when-using-Gradle-or-Maven

El arranque usa datos-demo/ para todos los registros. Las contraseñas
de las cuentas nuevas se almacenan con PBKDF2-HMAC-SHA256, 600 000
iteraciones y una sal aleatoria por cuenta. El almacén universitario
datos/ queda fuera del arranque y de las pruebas. Para esta demostración
se parte de cuentas nuevas y registros ficticios, sin migración de
credenciales ni registros anteriores.
https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

Verificación y limitaciones
--------------------------

Verificado en Windows con Microsoft OpenJDK 17.0.17. La compilación desde
cero y la incremental superaron las ocho pruebas. También se generó el JAR.

- sbt -batch test verifica registro e inicio de sesión, persistencia y
  aislamiento entre cuentas, presupuestos, metas, transacciones, categorías,
  los doce formularios y los tres reportes con JFreeChart. Cada prueba con
  persistencia genera su propio directorio ficticio bajo target/.
- En una sesión con escritorio, la suite ejecuta Main, abre y cierra Swing,
  prueba el registro y el inicio de sesión desde sus ventanas y abre las
  pantallas de presupuesto, metas, transacciones, reportes y notificaciones.
  En modo sin pantalla pasaron siete pruebas, incluidas las de componentes
  Swing y renderizado de gráficos. La prueba de ventanas se omitió.
- Ejecuta la aplicación desde la carpeta de esta versión. Los iconos y el
  fondo originales se omiten del repositorio. sbt -batch package genera un
  JAR de clases para usar con sus dependencias. El comando de arranque es
  sbt -batch run.
- El almacenamiento local utiliza archivos serializados y está pensado
  para una sola instancia de la aplicación con datos ficticios.
- Los selectores originales de metas y transacciones permiten fechas
  imposibles, como 31 de febrero. Confirmarlas puede provocar un error
  de fecha en el controlador.
- Los reportes todavía generan avisos de compilación por el uso de
  mapValues deprecado en Scala y de tipos genéricos sin parametrizar en Java.
