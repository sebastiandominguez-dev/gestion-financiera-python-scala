Sistema de Gestión Financiera Personal
Versión Python · Sebastián Domínguez

Aplicación de escritorio para registrar ingresos y gastos, administrar presupuestos
y metas de ahorro y consultar gráficos, reportes y notificaciones.

Instalación en Windows
----------------------

Requisitos
- Windows de 64 bits con Python 3.12 de 64 bits. Verificado en Windows 11 con Python 3.12.4.
- Al instalar Python, habilita la opción «Add python.exe to PATH».
- La primera instalación requiere acceso a PyPI.

Para llevar la aplicación a otra computadora, copia requirements.txt, README.txt
y los archivos Python de src. Para reproducir las pruebas, copia también tests.
Los datos locales y los recursos gráficos originales quedan fuera del repositorio.

Abre PowerShell en la carpeta del proyecto y ejecuta:

    python -m venv .venv
    .\.venv\Scripts\python.exe -m pip install -r requirements.txt
    .\.venv\Scripts\python.exe -m src.Main

También puedes iniciar con .\.venv\Scripts\python.exe src\Main.py desde la raíz.
En un IDE, selecciona .venv\Scripts\python.exe y abre src\Main.py.

Primer uso
----------

1. Pulsa «Registrarse» y crea una cuenta con nombre, apellido y contraseña
   ficticios. La contraseña debe tener al menos seis caracteres.
2. Inicia sesión con la cuenta nueva. Desde el menú principal puedes abrir
   presupuestos, metas, transacciones, reportes y notificaciones.
3. Para probar un flujo, crea un presupuesto mensual, una meta con fecha límite
   de al menos siete días y un ingreso ficticio. Registra luego un gasto y
   selecciónale una meta. Revisa el saldo, el progreso y los gráficos en Reportes.

Datos de demostración
---------------------

En Windows, la aplicación guarda los registros nuevos en archivos JSON en
%LOCALAPPDATA%\SistemaGestionFinanciera\demo. Empieza con una cuenta nueva.
Puedes usar otra carpeta para una demostración independiente. En PowerShell:

    $env:SGF_DATOS_DIR = Join-Path $env:TEMP ("sgf-demo-" + [guid]::NewGuid())
    .\.venv\Scripts\python.exe -m src.Main

La variable se aplica a esa sesión de PowerShell. Usa el mismo directorio al
volver a abrir la demostración si quieres recuperar sus registros.

Cada contraseña se guarda como un hash PBKDF2-HMAC-SHA256 de 600 000 iteraciones
con una sal aleatoria de 16 bytes por cuenta. Los archivos .dat pertenecen a la
versión universitaria. El flujo de demostración empieza con archivos JSON nuevos.

Pruebas
-------

    .\.venv\Scripts\python.exe -B -m unittest discover -s tests -v

Las pruebas generan sus propios datos ficticios en carpetas temporales. Cubren
registro e inicio de sesión, sal y hash por cuenta, persistencia y escritura
fallida, presupuestos, metas, transacciones, gráficos y reportes.

Limitaciones
------------

- El almacenamiento está pensado para una instancia local. Los registros financieros
  de demostración se guardan en JSON sin cifrar. No hay sincronización ni recuperación
  de contraseñas.
- Se admite un presupuesto mensual y uno anual por usuario. El reporte compara
  montos planificados, puede mezclar periodicidades y muestra 100 % en cada rubro
  con una asignación positiva. No cruza esos montos con los movimientos reales.
- Los reportes se consultan en la interfaz y carecen de exportación a PDF o CSV.
- Las recomendaciones siguen reglas fijas. Los montos se calculan con números
  de punto flotante y pueden presentar diferencias de redondeo.
