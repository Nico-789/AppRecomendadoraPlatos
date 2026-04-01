class ListarIngredientesUseCase:

    def __init__(self, repository):
        self.repository = repository


    def ejecutar(self):

        return self.repository.listar_ingredientes()