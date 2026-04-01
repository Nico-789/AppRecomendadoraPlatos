from abc import ABC, abstractmethod


class UsuarioRepositoryInterface(ABC):
    """Interfaz de repositorio para la entidad Usuario."""

    @abstractmethod
    def crear(self, usuario_data: dict):
        """Crea un nuevo usuario y retorna la entidad creada."""
        pass

    @abstractmethod
    def obtener_por_email(self, email: str):
        """Obtiene un usuario por su email. Retorna None si no existe."""
        pass

    @abstractmethod
    def obtener_por_id(self, usuario_id: str):
        """Obtiene un usuario por su ID. Retorna None si no existe."""
        pass
