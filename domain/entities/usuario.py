from datetime import datetime


class Usuario:
    """Entidad de dominio que representa un usuario del sistema."""

    def __init__(self, id, email, nombre, contrasena_hash, fecha_creacion=None):
        self.id = id
        self.email = email
        self.nombre = nombre
        self.contrasena_hash = contrasena_hash
        self.fecha_creacion = fecha_creacion or datetime.utcnow()
