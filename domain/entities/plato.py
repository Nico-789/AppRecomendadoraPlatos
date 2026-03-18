class Plato:

    def __init__(self, id, nombre, descripcion, precio, ingredientes, imagen, preparacion=None):
        self.id = id
        self.nombre = nombre
        self.descripcion = descripcion
        self.precio = precio
        self.ingredientes = ingredientes
        self.imagen = imagen
        self.preparacion = preparacion


    def coincidencias(self, ingredientes_usuario):

        ingredientes_plato = {i.lower() for i in self.ingredientes}

        return len(ingredientes_plato.intersection(set(ingredientes_usuario)))


    def ingredientes_faltantes(self, ingredientes_usuario):

        ingredientes_plato = {i.lower() for i in self.ingredientes}

        return list(ingredientes_plato - set(ingredientes_usuario))