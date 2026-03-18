from pydantic import BaseModel, Field
from typing import List


# =========================
# REQUESTS
# =========================

class RecomendarRequest(BaseModel):
    ingredientes: List[str] = Field(
        ...,
        example=["pollo", "arroz", "tomate"]
    )


# =========================
# RESPONSES
# =========================

class PlatoRecomendado(BaseModel):
    id: str
    nombre: str
    descripcion: str
    precio: float
    coincidencias: int
    ingredientes_faltantes: List[str]

    class Config:
        from_attributes = True


# =========================
# MODELOS
# =========================

class Plato(BaseModel):
    id: str
    nombre: str
    descripcion: str
    preparacion: str
    precio: float
    ingredientes: List[str]

    class Config:
        orm_mode = True


class PlatoSimple(BaseModel):
    id: str
    nombre: str
    descripcion: str
    precio: float
    ingredientes: List[str]

    class Config:
        orm_mode = True