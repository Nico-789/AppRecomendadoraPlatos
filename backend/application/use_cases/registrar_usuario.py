import hashlib
import secrets

from infrastructure.repositories.usuario_repository import UsuarioRepository


def _hash_contrasena(contrasena: str, salt: str) -> str:
    return hashlib.sha256((salt + contrasena).encode()).hexdigest()


class RegistrarUsuarioUseCase:
    """Caso de uso para registrar un nuevo usuario en el sistema."""

    def __init__(self, repository: UsuarioRepository):
        self.repository = repository

    def ejecutar(self, email: str, nombre: str, contrasena: str) -> dict:
        """
        Registra un nuevo usuario verificando que el email no esté en uso.

        Args:
            email: Email único del usuario.
            nombre: Nombre del usuario.
            contrasena: Contraseña en texto plano (se almacena hasheada con salt).

        Returns:
            Diccionario con los datos públicos del usuario creado.

        Raises:
            ValueError: Si el email ya está registrado.
        """
        usuario_existente = self.repository.obtener_por_email(email)
        if usuario_existente:
            raise ValueError("El email ya está registrado")

        salt = secrets.token_hex(16)
        hash_value = _hash_contrasena(contrasena, salt)
        contrasena_hash = f"{salt}${hash_value}"

        usuario = self.repository.crear({
            "email": email,
            "nombre": nombre,
            "contrasena_hash": contrasena_hash
        })

        return {
            "id": usuario.id,
            "email": usuario.email,
            "nombre": usuario.nombre,
            "fecha_creacion": usuario.fecha_creacion
        }
