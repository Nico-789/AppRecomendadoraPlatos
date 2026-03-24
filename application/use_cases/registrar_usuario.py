from passlib.context import CryptContext

from infrastructure.repositories.usuario_repository import UsuarioRepository

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")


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
            contrasena: Contraseña en texto plano (se almacena hasheada).

        Returns:
            Diccionario con los datos públicos del usuario creado.

        Raises:
            ValueError: Si el email ya está registrado.
        """
        # Verificar que el email no esté en uso
        usuario_existente = self.repository.obtener_por_email(email)
        if usuario_existente:
            raise ValueError("El email ya está registrado")

        # Hashear la contraseña antes de guardar
        contrasena_hash = pwd_context.hash(contrasena)

        # Crear el usuario en la base de datos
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
