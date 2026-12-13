import hashlib
import hmac
import re
import secrets

from src.almacenamiento import guardar_json, leer_json, ruta_datos


ITERACIONES_PBKDF2 = 600_000


def derivar_contrasena(contrasena, sal):
    return hashlib.pbkdf2_hmac(
        "sha256", contrasena.encode("utf-8"), sal, ITERACIONES_PBKDF2
    ).hex()

class Usuario:
    def __init__(self, nombre, apellido, usuario, contrasena=None, *, sal=None, contrasena_hash=None):
        self.nombre = nombre
        self.apellido = apellido
        self.usuario = usuario
        self.sal = sal
        self.contrasena_hash = contrasena_hash
        if contrasena is not None and len(contrasena) >= 6:
            sal_nueva = secrets.token_bytes(16)
            self.sal = sal_nueva.hex()
            self.contrasena_hash = derivar_contrasena(contrasena, sal_nueva)

    def validar_nombre(self):
        return bool(self.nombre.strip()) and self.nombre.isalpha()

    def validar_apellido(self):
        return bool(self.apellido.strip()) and self.apellido.isalpha()

    def validar_usuario(self):
        patron = r'^[\w\.-]+$'
        return re.match(patron, self.usuario) is not None

    def validar_contrasena(self):
        return bool(self.sal and self.contrasena_hash)

    def es_valido(self):
        return all((
            self.validar_nombre(), self.validar_apellido(), self.validar_usuario(), self.validar_contrasena()
        ))

class GestorUsuarios:
    def __init__(self, archivo_datos=None):
        self.archivo_datos = archivo_datos or ruta_datos("usuarios.json")
        self.usuarios = self.cargar_datos()

    def agregar_usuario(self, usuario):
        if not usuario.es_valido():
            return False, "Datos inválidos"

        if self.existe_usuario(usuario.usuario):
            return False, "Ya existe un usuario con ese nombre de usuario"

        usuarios = [*self.usuarios, usuario]
        guardar_json(self.archivo_datos, [
            {
                "nombre": registro.nombre,
                "apellido": registro.apellido,
                "usuario": registro.usuario,
                "sal": registro.sal,
                "contrasena_hash": registro.contrasena_hash,
            }
            for registro in usuarios
        ])
        self.usuarios = usuarios
        return True, "Usuario registrado correctamente"

    def existe_usuario(self, nickname):
        return any(u.usuario == nickname for u in self.usuarios)

    def verificar_credenciales(self, usuario, contrasena):
        registro = next((u for u in self.usuarios if u.usuario == usuario), None)
        if registro and registro.validar_contrasena() and hmac.compare_digest(
            registro.contrasena_hash, derivar_contrasena(contrasena, bytes.fromhex(registro.sal))
        ):
            return registro
        return None

    def cargar_datos(self):
        return [Usuario(**registro) for registro in leer_json(self.archivo_datos)]
