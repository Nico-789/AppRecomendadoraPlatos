from infrastructure.repositories.recomendacion_repository import RecomendacionRepository


class ObtenerRecetaUseCase:
    """Caso de uso para obtener recetas por ingredientes."""

    def __init__(self, repository: RecomendacionRepository):
        self.repository = repository

    def ejecutar(self, ingredientes: list):
        """
        Obtiene recetas guardadas que contengan los ingredientes indicados.

        Args:
            ingredientes: Lista de ingredientes a buscar.

        Returns:
            Lista de diccionarios con las recetas encontradas.
        """
        recomendaciones = self.repository.obtener_por_ingredientes(ingredientes)

        return [
            {
                "id": r.id,
                "nombre": r.nombre,
                "ingredientes": [
                    {"nombre": i.nombre, "cantidad": i.cantidad}
                    for i in r.ingredientes
                ],
                "pasos": r.pasos,
                "tiempo_preparacion": r.tiempo_preparacion
            }
            for r in recomendaciones
        ]
