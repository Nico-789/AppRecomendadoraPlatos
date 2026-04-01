from abc import ABC, abstractmethod

class PlatoRepositoryInterface(ABC):

    @abstractmethod
    def obtener_todos(self):
        pass

    @abstractmethod
    def obtener_por_id(self, plato_id):
        pass

    @abstractmethod
    def listar_ingredientes(self):
        pass