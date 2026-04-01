class ObtenerPlatoUseCase:

    def __init__(self, repository, base_url):
        self.repository = repository
        self.base_url = base_url


    def ejecutar(self, plato_id):

        plato = self.repository.obtener_por_id(plato_id)

        if not plato:
            return None

        return {
            "id": plato.id,
            "nombre": plato.nombre,
            "descripcion": plato.descripcion,
            "preparacion": plato.preparacion,
            "precio": plato.precio,
            "ingredientes": plato.ingredientes,
            "imagen": f"{self.base_url}/imagenes/{plato.imagen}"
        }