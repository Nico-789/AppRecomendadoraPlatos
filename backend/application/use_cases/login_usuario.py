import hashlib

from infrastructure.repositories.usuario_repository import UsuarioRepository


def _hash_contrasena(contrasena: str, salt: str) -> str:
    return hashlib.sha256((salt + contrasena).encode()).hexdigest()


class LoginUsuarioUseCase:
    """Caso de uso para autenticar un usuario con email y contraseña."""

    def __init__(self, repository: UsuarioRepository):
        self.repository = repository

    def ejecutar(self, email: str, contrasena: str) -> dict:
        """
        Autentica un usuario verificando email y contraseña.

        Args:
            email: Email del usuario.
            contrasena: Contraseña en texto plano.

        Returns:
            Diccionario con los datos públicos del usuario autenticado.

        Raises:
            ValueError: Si el email no existe o la contraseña es incorrecta.
        """
        usuario = self.repository.obtener_por_email(email)
        if not usuario:
            raise ValueError("Credenciales inválidas")

        try:
            salt, hash_guardado = usuario.contrasena_hash.split("$", 1)
        except ValueError:
            raise ValueError("Credenciales inválidas")

        hash_calculado = _hash_contrasena(contrasena, salt)
        if hash_calculado != hash_guardado:
            raise ValueError("Credenciales inválidas")

        return {
            "id": usuario.id,
            "email": usuario.email,
            "nombre": usuario.nombre,
            "fecha_creacion": usuario.fecha_creacion,
        }
