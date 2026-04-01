from abc import ABC, abstractmethod


class RecomendacionRepositoryInterface(ABC):
    """Interfaz de repositorio para la entidad Recomendacion."""

    @abstractmethod
    def guardar(self, recomendacion_data: dict):
        """Guarda una nueva recomendacion y retorna la entidad guardada."""
        pass

    @abstractmethod
    def obtener_por_id(self, recomendacion_id: str):
        """Obtiene una recomendacion por su ID. Retorna None si no existe."""
        pass
