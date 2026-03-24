from infrastructure.repositories.recomendacion_repository import RecomendacionRepository


class ObtenerRecetaUseCase:
    """Caso de uso para obtener una receta generada por su ID."""

    def __init__(self, repository: RecomendacionRepository):
        self.repository = repository

    def ejecutar(self, receta_id: str):
        """
        Obtiene una receta guardada por su ID.

        Args:
            receta_id: ID de la receta en MongoDB.

        Returns:
            Diccionario con la receta o None si no existe.
        """
        recomendacion = self.repository.obtener_por_id(receta_id)

        if not recomendacion:
            return None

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
