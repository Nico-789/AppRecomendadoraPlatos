from datetime import datetime


class Ingrediente:
    """Ingrediente con nombre y cantidad para una receta."""

    def __init__(self, nombre, cantidad):
        self.nombre = nombre
        self.cantidad = cantidad


class Recomendacion:
    """Entidad de dominio que representa una receta generada por IA."""

    def __init__(self, id, nombre, ingredientes, pasos, tiempo_preparacion,
                 ingredientes_usuario=None, fecha_creacion=None):
        self.id = id
        self.nombre = nombre
        self.ingredientes = ingredientes          # lista de Ingrediente
        self.pasos = pasos                        # lista de strings
        self.tiempo_preparacion = tiempo_preparacion
        self.ingredientes_usuario = ingredientes_usuario or []
        self.fecha_creacion = fecha_creacion or datetime.utcnow()
