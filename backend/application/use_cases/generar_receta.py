from infrastructure.services.zen_service import ZenService
from infrastructure.repositories.recomendacion_repository import RecomendacionRepository


class GenerarRecetaUseCase:
    """Caso de uso para generar una receta completa con IA a partir de ingredientes."""

    def __init__(self, zen_service: ZenService, recomendacion_repository: RecomendacionRepository):
        self.zen_service = zen_service
        self.recomendacion_repository = recomendacion_repository

    def ejecutar(self, ingredientes: list) -> dict:
        """
        Genera una receta usando Zen Open Code y la persiste en MongoDB.

        Args:
            ingredientes: Lista de ingredientes disponibles.

        Returns:
            Diccionario con la receta generada e ID de la receta guardada.
        """
        # Generar receta con IA
        receta_data = self.zen_service.generar_receta(ingredientes)

        # Persistir receta en base de datos
        recomendacion = self.recomendacion_repository.guardar({
            "nombre": receta_data["nombre"],
            "ingredientes": receta_data["ingredientes"],
            "pasos": receta_data["pasos"],
            "tiempo_preparacion": receta_data["tiempo_preparacion"],
            "ingredientes_usuario": ingredientes
        })

        return {
            "id": recomendacion.id,
            "nombre": recomendacion.nombre,
            "ingredientes": [
                {"nombre": i.nombre, "cantidad": i.cantidad}
                for i in recomendacion.ingredientes
            ],
            "pasos": recomendacion.pasos,
            "tiempo_preparacion": recomendacion.tiempo_preparacion
        }
