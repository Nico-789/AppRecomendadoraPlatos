from pydantic import BaseModel, Field
from typing import List, Optional
from datetime import datetime


# =========================
# REQUESTS
# =========================

class RecomendarRequest(BaseModel):
    ingredientes: List[str] = Field(
        ...,
        example=["pollo", "arroz", "tomate"]
    )


class UsuarioRequest(BaseModel):
    email: str = Field(..., example="usuario@ejemplo.com")
    nombre: str = Field(..., example="Juan Pérez")
    contrasena: str = Field(..., example="contrasena_segura")


class LoginRequest(BaseModel):
    email: str = Field(..., example="usuario@ejemplo.com")
    contrasena: str = Field(..., example="contrasena_segura")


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


class IngredienteReceta(BaseModel):
    nombre: str
    cantidad: str


class RecetaResponse(BaseModel):
    id: str
    nombre: str
    ingredientes: List[IngredienteReceta]
    pasos: List[str]
    tiempo_preparacion: str


class UsuarioResponse(BaseModel):
    id: str
    email: str
    nombre: str
    fecha_creacion: Optional[datetime] = None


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