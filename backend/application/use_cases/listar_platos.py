class ListarPlatosUseCase:

    def __init__(self, repository, base_url):
        self.repository = repository
        self.base_url = base_url


    def ejecutar(self):

        platos = self.repository.obtener_todos()

        return [
            {
                "id": p.id,
                "nombre": p.nombre,
                "descripcion": p.descripcion,
                "precio": p.precio,
                "ingredientes": p.ingredientes,
                "imagen": f"{self.base_url}/imagenes/{p.imagen}"
            }
            for p in platos
        ]