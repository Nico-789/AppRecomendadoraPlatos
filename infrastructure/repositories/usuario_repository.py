from bson import ObjectId
from datetime import datetime

from database import usuarios_collection
from domain.entities.usuario import Usuario


class UsuarioRepository:
    """Implementación MongoDB del repositorio de usuarios."""

    def crear(self, usuario_data: dict) -> Usuario:
        """Crea un nuevo usuario en MongoDB."""
        usuario_data["fecha_creacion"] = datetime.utcnow()
        result = usuarios_collection.insert_one(usuario_data)
        return self.obtener_por_id(str(result.inserted_id))

    def obtener_por_email(self, email: str):
        """Obtiene un usuario por su email. Retorna None si no existe."""
        doc = usuarios_collection.find_one({"email": email})
        if not doc:
            return None
        return self._map_to_entity(doc)

    def obtener_por_id(self, usuario_id: str):
        """Obtiene un usuario por su ID. Retorna None si no existe."""
        doc = usuarios_collection.find_one({"_id": ObjectId(usuario_id)})
        if not doc:
            return None
        return self._map_to_entity(doc)

    def _map_to_entity(self, doc: dict) -> Usuario:
        """Convierte un documento MongoDB en una entidad Usuario."""
        return Usuario(
            id=str(doc["_id"]),
            email=doc["email"],
            nombre=doc["nombre"],
            contrasena_hash=doc["contrasena_hash"],
            fecha_creacion=doc.get("fecha_creacion")
        )
