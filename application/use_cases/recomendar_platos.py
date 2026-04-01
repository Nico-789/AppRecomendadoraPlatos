class RecomendarPlatosUseCase:

    def __init__(self, repository, base_url):
        self.repository = repository
        self.base_url = base_url

    def ejecutar(self, ingredientes_usuario):

        platos = self.repository.obtener_todos()

        print("Cantidad de platos:", len(platos))  # DEBUG

        recomendaciones = []

        for plato in platos:

            coincidencias = plato.coincidencias(ingredientes_usuario)

            if coincidencias > 0:

                recomendaciones.append({
                    "id": plato.id,
                    "nombre": plato.nombre,
                    "descripcion": plato.descripcion,
                    "precio": plato.precio,
                    "imagen": f"{self.base_url}/imagenes/{plato.imagen}",
                    "coincidencias": coincidencias,
                    "ingredientes_faltantes": plato.ingredientes_faltantes(ingredientes_usuario)
                })

        recomendaciones.sort(key=lambda x: x["coincidencias"], reverse=True)

        return recomendaciones