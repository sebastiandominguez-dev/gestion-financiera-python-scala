# Gestión Financiera

Proyecto académico que compara dos implementaciones de una aplicación de escritorio de finanzas personales. Ambas resuelven los mismos flujos para observar cómo Python y Scala organizan la interfaz, las reglas de negocio, el almacenamiento local y las pruebas.

| Implementación | Interfaz y gráficos | Persistencia | Pruebas |
| --- | --- | --- | --- |
| [Python](Python/Dominguez_Sebastian_Sistema_Gestion_Financiera/) | Python 3.12, PyQt6 y Qt Charts | JSON local | unittest |
| [Scala](Scala/Dominguez_Sebastian_Sistema_Gestion_Financiera/) | Scala 2.13.15, Java 17, Swing, formularios IntelliJ GUI Designer y JFreeChart | Archivos locales serializados | MUnit con sbt 1.11.3 |

## Funcionalidades

- Registro e inicio de sesión con cuentas locales.
- Registro de ingresos y gastos por categoría.
- Creación y seguimiento de presupuestos y metas de ahorro.
- Consulta de reportes gráficos y notificaciones en la aplicación.

Python admite presupuestos mensuales y anuales. Scala trabaja con presupuestos anuales. Cada implementación administra su propio almacén.

## Ejecución en Windows

La primera instalación necesita acceso a los repositorios de dependencias. Ejecuta cada bloque desde la raíz del repositorio, en PowerShell.

### Python

```powershell
cd Python/Dominguez_Sebastian_Sistema_Gestion_Financiera
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
$env:SGF_DATOS_DIR = Join-Path $env:TEMP ("sgf-demo-" + [guid]::NewGuid())
.\.venv\Scripts\python.exe -m src.Main
```

El ejemplo crea un almacén de demostración independiente. Conserva el valor de `SGF_DATOS_DIR` si quieres volver a abrir esos registros. El directorio predeterminado en Windows es `%LOCALAPPDATA%\SistemaGestionFinanciera\demo`.

### Scala

Instala el JDK 17 y el lanzador de sbt. Configura `JAVA_HOME` y verifica que `java -version` muestre la versión 17.

```powershell
cd Scala/Dominguez_Sebastian_Sistema_Gestion_Financiera
sbt -batch run
```

sbt prepara los formularios Swing durante la compilación. La aplicación crea `datos-demo/` al guardar el primer registro.

### Primer uso y pruebas

Crea una cuenta ficticia desde «Registrarse», inicia sesión y registra un ingreso y un gasto inventados. Puedes agregar un presupuesto y una meta para explorar los reportes. Los almacenes de ambas versiones empiezan vacíos y las pruebas generan sus propios registros.

Desde la carpeta de cada implementación puedes ejecutar `.\.venv\Scripts\python.exe -B -m unittest discover -s tests -v` para Python o `sbt -batch test` para Scala.

## Limitaciones

- El almacenamiento es local, está pensado para una sola instancia y guarda los movimientos sin cifrar. Usa únicamente datos ficticios.
- Los reportes se consultan en la interfaz y los avisos siguen reglas fijas. La precisión de punto flotante limita el uso de los importes a la demostración.
- Las instrucciones y las pruebas de interfaz corresponden a Windows. La prueba de ventanas de Scala requiere una sesión de escritorio.
- Los fondos e iconos originales se omiten porque su permiso de redistribución no está documentado. La interfaz funciona con los controles de PyQt6 y Swing.

## Autoría

Sebastián Domínguez (`sebastiandominguez-dev`). Las bibliotecas y herramientas indicadas se descargan mediante el gestor de dependencias de cada implementación.
