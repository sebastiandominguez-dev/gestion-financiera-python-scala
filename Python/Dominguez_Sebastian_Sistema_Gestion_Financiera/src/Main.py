import sys
from pathlib import Path

if __name__ == "__main__" and not __package__:
    sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from PyQt6.QtCore import QTimer
from PyQt6.QtWidgets import QApplication, QMessageBox
from src.controlador.ControladorUsuario import ControladorUsuario
from src.controlador.ControladorPrincipal import ControladorPrincipal


def main():
    app = QApplication(sys.argv)
    try:
        controlador_usuario = ControladorUsuario()
    except (OSError, ValueError, TypeError) as error:
        QMessageBox.critical(None, "Error", f"No se pudieron abrir los usuarios de demostración.\n{error}")
        return 1

    if not controlador_usuario.mostrar():
        return 0

    ventana_principal = ControladorPrincipal(controlador_usuario.usuario_actual)
    ventana_principal.show()
    QTimer.singleShot(0, ventana_principal.abrir_notificaciones)
    return app.exec()


if __name__ == "__main__":
    sys.exit(main())
