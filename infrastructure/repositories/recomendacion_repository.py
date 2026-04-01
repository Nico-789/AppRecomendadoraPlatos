from bson import ObjectId
from datetime import datetime

from database import recetas_collection
from domain.entities.recomendacion import Recomendacion, Ingrediente


class RecomendacionRepository:
    """Implementación MongoDB del repositorio de recomendaciones (recetas generadas)."""

    def guardar(self, recomendacion_data: dict) -> Recomendacion:
        """Guarda una nueva receta generada en MongoDB."""
        recomendacion_data["fecha_creacion"] = datetime.utcnow()
        result = recetas_collection.insert_one(recomendacion_data)
        return self.obtener_por_id(str(result.inserted_id))

    def obtener_por_id(self, recomendacion_id: str):
        """Obtiene una receta por su ID. Retorna None si no existe."""
        doc = recetas_collection.find_one({"_id": ObjectId(recomendacion_id)})
        if not doc:
            return None
        return self._map_to_entity(doc)

    def obtener_por_ingredientes(self, ingredientes: list) -> list:
        """Obtiene recetas cuyos ingredientes_usuario contengan todos los indicados."""
        ingredientes_normalizados = [i.lower().strip() for i in ingredientes]
        docs = recetas_collection.find({
            "ingredientes_usuario": {"$all": ingredientes_normalizados}
        })
        return [self._map_to_entity(doc) for doc in docs]

    def _map_to_entity(self, doc: dict) -> Recomendacion:
        """Convierte un documento MongoDB en una entidad Recomendacion."""
        ingredientes = [
            Ingrediente(nombre=i["nombre"], cantidad=i["cantidad"])
            for i in doc.get("ingredientes", [])
        ]
        return Recomendacion(
            id=str(doc["_id"]),
            nombre=doc["nombre"],
            ingredientes=ingredientes,
            pasos=doc.get("pasos", []),
            tiempo_preparacion=doc.get("tiempo_preparacion", ""),
            ingredientes_usuario=doc.get("ingredientes_usuario", []),
            fecha_creacion=doc.get("fecha_creacion")
        )
