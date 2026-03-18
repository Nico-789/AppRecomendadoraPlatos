from bson import ObjectId
from database import platos_collection, ingredientes_collection
from domain.entities.plato import Plato


class PlatoRepository:

    def obtener_todos(self):

        platos_db = platos_collection.find()

        return [
            Plato(
                id=str(p["_id"]),
                nombre=p["nombre"],
                descripcion=p["descripcion"],
                precio=p["precio"],
                ingredientes=p["ingredientes"],
                imagen=p["imagen"],
                preparacion=p.get("preparacion")
            )
            for p in platos_db
        ]


    def obtener_por_id(self, plato_id):

        plato = platos_collection.find_one({"_id": ObjectId(plato_id)})

        if not plato:
            return None

        return Plato(
            id=str(plato["_id"]),
            nombre=plato["nombre"],
            descripcion=plato["descripcion"],
            precio=plato["precio"],
            ingredientes=plato["ingredientes"],
            imagen=plato["imagen"],
            preparacion=plato.get("preparacion")
        )


    def listar_ingredientes(self):

        ingredientes = ingredientes_collection.find({}, {"_id": 0, "nombre": 1})

        return [ing["nombre"] for ing in ingredientes]